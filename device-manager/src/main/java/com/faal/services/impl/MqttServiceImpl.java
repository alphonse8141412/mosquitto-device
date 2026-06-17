package com.faal.services.impl;

import com.faal.enumerate.Status;
import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.enumerate.TopicType;
import com.faal.exceptions.BadRequestException;

import com.faal.model.DeviceDto;
import com.faal.model.MemoryAddressDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.model.TopicMessage;
import com.faal.scheduler.Constants;

import com.faal.services.DeviceService;
import com.faal.services.MemoryAddressService;
import com.faal.services.MemoryValueService;
import com.faal.services.MqttService;
import com.faal.services.SchedulerService;
import com.faal.services.TopicService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.mqttv5.client.MqttAsyncClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
import org.eclipse.paho.mqttv5.common.packet.UserProperty;
import org.quartz.SchedulerException;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Qualifier;

import org.springframework.context.annotation.Lazy;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.context.IntegrationFlowContext;
import org.springframework.integration.mqtt.inbound.Mqttv5PahoMessageDrivenChannelAdapter;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.context.support.GenericWebApplicationContext;

import javax.ws.rs.NotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.atomic.AtomicReference;
import java.util.stream.Collectors;


@Service
@Slf4j
public class MqttServiceImpl implements MqttService {

    private static final String MQTT_PORT = ":1883";
    private static final String PROTOCOL = "tcp://";
    // suffix for client bean names to avoid collision with IntegrationFlow ids (which use topic name)
    private static final String CLIENT_BEAN_SUFFIX = "_client";

    private final TopicService topicService;

    private final MemoryValueService memoryValueService;

    private final MemoryAddressService memoryAddressService;

    private final GenericWebApplicationContext applicationContext;

    private final ObjectMapper objectMapper;

    private final SchedulerService schedulerService;

    private final IntegrationFlowContext flowContext;

    private final DeviceService deviceService;

    private final Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics;

    public MqttServiceImpl(TopicService topicService, MemoryValueService memoryValueService, MemoryAddressService memoryAddressService, GenericWebApplicationContext applicationContext, ObjectMapper objectMapper, SchedulerService schedulerService, IntegrationFlowContext flowContext, @Lazy DeviceService deviceService, @Qualifier("realtimeMemoryValueFromTopics") @Lazy Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics) {
        this.topicService = topicService;
        this.memoryValueService = memoryValueService;
        this.memoryAddressService = memoryAddressService;
        this.applicationContext = applicationContext;
        this.objectMapper = objectMapper;
        this.schedulerService = schedulerService;
        this.flowContext = flowContext;
        this.deviceService = deviceService;
        this.realtimeMemoryValueFromTopics = realtimeMemoryValueFromTopics;
    }

    // Optional global MQTT credentials (can be set in application.properties)
    @Value("${mqtt.username:}")
    private String mqttUsername;

    @Value("${mqtt.password:}")
    private String mqttPassword;


    @Override
    public void readMessage(Message<Object> message) throws JsonProcessingException {
        LocalDateTime start = LocalDateTime.now();
        MessageHeaders headers = message.getHeaders();
        String topicName = (String) headers.get(TopicMessageCustomHeaders.TOPIC_NAME.getValue());

        log.info("received message from topic {} headers={} payloadType={}", topicName, headers, message.getPayload() != null ? message.getPayload().getClass().getSimpleName() : "null");

        if(!isValid(topicName)){
            return;
        }

        TopicMessage topicMessage;
        try {
            topicMessage = getPayload(message, topicName);
        } catch (BadRequestException bre) {
            // Payload not JSON. Try a fallback: if this topic belongs to a device that has exactly
            // one MemoryAddress, interpret the raw payload as that memory's value.
            log.debug("Payload not JSON for topic {}: {}. Attempting fallback...", topicName, bre.getMessage());

            String rawPayload = null;
            Object payloadObj = message.getPayload();
            if (payloadObj instanceof byte[]) {
                rawPayload = new String((byte[]) payloadObj, StandardCharsets.UTF_8).trim();
            } else if (payloadObj != null) {
                rawPayload = payloadObj.toString().trim();
            }

            try {
                DeviceDto deviceDto = deviceService.findByTopicName(topicName);
                if (rawPayload != null && deviceDto != null && deviceDto.getMemoryAddress() != null && deviceDto.getMemoryAddress().size() >= 1) {
                    // If multiple memory addresses exist, use the first one but warn since this is ambiguous.
                    if (deviceDto.getMemoryAddress().size() > 1) {
                        log.warn("Topic {} maps to device {} with multiple memory addresses; using the first one as fallback", topicName, deviceDto.getName());
                    }
                    String code = deviceDto.getMemoryAddress().get(0).getCode();
                    Map<String, String> single = new HashMap<>();
                    single.put(code, rawPayload);
                    topicMessage = TopicMessage.builder().value(objectMapper.writeValueAsString(single)).build();
                    log.info("Interpreted plain payload for topic {} as {{}} -> {}", topicName, code, rawPayload);
                } else {
                    // More detailed diagnostics: log whether a device or topic exists and include raw payload
                    if (deviceDto == null) {
                        Optional<TopicDto> topicDtoOptional = Optional.empty();
                        try {
                            topicDtoOptional = topicService.findByName(topicName);
                        } catch (Exception ignored) {
                        }
                        if (topicDtoOptional != null && topicDtoOptional.isPresent()) {
                            TopicDto topicDto = topicDtoOptional.get();
                            log.warn("Skipping message from topic {}: payload not JSON='{}'. Topic exists but is not linked to any device (topic.device=null). Exception: {}", topicName, rawPayload, bre.getMessage());
                        } else {
                            log.warn("Skipping message from topic {}: payload not JSON='{}'. Topic not found in DB. Exception: {}", topicName, rawPayload, bre.getMessage());
                        }
                    } else if (deviceDto.getMemoryAddress() == null || deviceDto.getMemoryAddress().isEmpty()) {
                        log.warn("Skipping message from topic {}: payload not JSON='{}'. Device {} found but it has no memory addresses. Exception: {}", topicName, rawPayload, deviceDto.getName(), bre.getMessage());
                    } else {
                        log.warn("Skipping message from topic {} because payload could not be parsed and no suitable fallback available: {}", topicName, bre.getMessage());
                    }

                    return;
                }
            } catch (Exception ex) {
                log.warn("Skipping message from topic {} because fallback parsing failed: {}", topicName, ex.getMessage());
                return;
            }
        }

        if (topicMessage == null || topicMessage.getValue() == null){
            log.info("topic {} value not correct or empty", topicName);
            return;
        }

        AtomicReference<TopicDto> topicOut = new AtomicReference<>();

        objectMapper.readValue(topicMessage.getValue(), new TypeReference<HashMap<String, String>>() {})
            .entrySet()
            .stream()
            .parallel()
            .filter(entry -> entry.getKey() != null && entry.getValue() != null)
            .forEach(entry -> {
                String memoryCode = entry.getKey();
                String value = entry.getValue();

                Optional<MemoryAddressDto> optionalMemoryAddress = memoryAddressService.findByCode(entry.getKey());

                if (optionalMemoryAddress.isEmpty()){
                    log.error("no memory address found for memory code {} from topic {}", memoryCode, topicName);
                    throw new  NotFoundException("no memory address found for memory code " + memoryCode);
                }

                MemoryAddressDto memoryAddressDto = optionalMemoryAddress.get();

                MemoryValueDto memoryValue = MemoryValueDto.builder()
                    .memoryAddress(memoryAddressDto)
                    .creationDate(LocalDateTime.now())
                    .lastUpdate(LocalDateTime.now())
                    .value(value)
                    .build();

                MemoryValueDto memoryValueToSaveInMemory = new MemoryValueDto();
                BeanUtils.copyProperties(memoryValue, memoryValueToSaveInMemory);

                updateRetainedMemoryValues(memoryAddressDto, memoryValueToSaveInMemory);

                memoryValue.setMemoryAddress(memoryAddressDto);

                // === CHANGED: always save incoming values immediately ===
                try {
                    // If memory address uses autoSave, notify scheduler (preserve existing behavior)
                    if (memoryAddressDto.isAutoSave()){
                        try {
                            schedulerService.updateSavingStatus(Constants.DEVICE_VALUE_SAVING.getValue(), memoryAddressDto.getCode(), false);
                        } catch (Exception e) {
                            log.warn("unable to update scheduler saving status for {}: {}", memoryAddressDto.getCode(), e.getMessage());
                        }
                    }

                    // Save the memory value immediately (ensure incoming MQTT data is persisted)
                    memoryValueService.save(memoryValue);
                    log.info("saved memory from topic {}", topicName);
                } catch (Exception ex) {
                    log.error("error saving memory value for memoryAddress {} from topic {}: {}", memoryAddressDto.getCode(), topicName, ex.getMessage());
                }

                topicOut.set(memoryAddressDto.getDevice().getTopicOut());
            });


        if (topicOut.get() != null)
            rePublishMessage(topicOut.get(), topicMessage.getValue());

        log.info("topic management duration {}", Duration.between(LocalDateTime.now(), start));
    }

    private void updateRetainedMemoryValues(MemoryAddressDto memoryAddress, MemoryValueDto memoryValue) {
        CircularFifoQueue<MemoryValueDto> values = realtimeMemoryValueFromTopics.get(memoryAddress.getCode());

        if (values != null){
            if (memoryValue.getValue() != null && memoryValue.getCreationDate() != null){
                values.add(memoryValue);

                Set<MemoryValueDto> sorted = values.stream()
                        .sorted(Comparator.comparing(MemoryValueDto::getCreationDate)).collect(Collectors.toCollection(LinkedHashSet::new));

                values.clear();
                values.addAll(sorted);

                realtimeMemoryValueFromTopics.put(memoryAddress.getCode(), values);
            }
        }else {
            if (memoryAddress.getRealtimeValuesToMaintain() == null)
                memoryAddress.setRealtimeValuesToMaintain(5);

            if (memoryAddress.getSamplingRate() == null)
                memoryAddress.setSamplingRate(100);

            //convert RealtimeValuesToMaintain in milli sec: getRealtimeValuesToMaintain * 60000
            int numberOfSamplingToKeepInMemory = memoryAddress.getRealtimeValuesToMaintain() * 60000  / memoryAddress.getSamplingRate();

            realtimeMemoryValueFromTopics.put(memoryAddress.getCode(), new CircularFifoQueue<>(numberOfSamplingToKeepInMemory));
        }
    }

    private boolean isItMomentToSave(String code) {

        try {
            Boolean isMoment = (Boolean) schedulerService.getJobMapValue(Constants.DEVICE_VALUE_SAVING, code, Constants.SAVE);
            return isMoment != null && isMoment;
        } catch (SchedulerException e) {
            log.error("error getting value saving for memory address {}", code);
            return false;
        }
    }

    private TopicMessage getPayload(Message<Object> message, String topic) {

        Object payload =  message.getPayload();

        try{
            String jsonString;

            if (payload instanceof byte[]) {
                jsonString = new String((byte[]) payload, StandardCharsets.UTF_8);
            } else if (payload instanceof String) {
                jsonString = payload.toString();
            } else {
                // try to convert unknown payloads to string
                jsonString = objectMapper.writeValueAsString(payload);
            }

            // First, try to parse as TopicMessage { "value": "{...}" }
            try {
                TopicMessage tm = objectMapper.readValue(jsonString, TopicMessage.class);
                if (tm != null && tm.getValue() != null) {
                    String inner = tm.getValue();
                    // If inner looks like a JSON object string (possibly escaped), normalize it
                    inner = normalizeInnerValue(inner);
                    tm.setValue(inner);
                    return tm;
                }
            } catch (IOException ignored) {
                // not a TopicMessage, try next
            }

            // Second, try parsing directly as a map CODE->value and then wrap into TopicMessage
            try {
                // validate it's a JSON object
                objectMapper.readTree(jsonString);
                // if it's an object (not an array), wrap it
                TopicMessage wrapped = TopicMessage.builder().value(jsonString).build();
                return wrapped;
            } catch (IOException e) {
                log.error("payload {} not correct from topic {}", jsonString, topic);
                throw new BadRequestException("error converting payload from topic " + topic);
            }

        } catch (IOException e){
            log.error("error converting payload from topic {}: {}", topic, e.getMessage());
            throw new BadRequestException("error converting payload from topic " + topic);
        }
    }

    /**
     * If inner is an escaped JSON string (for example "{\"TEMP\":\"22.5\"}"), unescape it.
     * If already a JSON object string, return as-is.
     */
    private String normalizeInnerValue(String inner) {
        if (inner == null) return null;

        String trimmed = inner.trim();
        // if starts with a quote and contains backslash escapes, try to unescape
        if ((trimmed.startsWith("\"") && trimmed.endsWith("\"")) || trimmed.contains("\\\"")){
            // attempt to read as JSON string and return its content
            try {
                String unescaped = objectMapper.readValue(trimmed, String.class);
                return unescaped;
            } catch (IOException ignored) {
                // fall through
            }
        }

        return inner;
    }

    private boolean isValid(String topicName) {
        boolean isValid = true;

        if (StringUtils.isEmpty(topicName)){
            isValid = false;
            log.error("no topic name in message header");
        }

        if (!topicService.existsByName(topicName)) {
            log.error("no topic {} name in", topicName);
            isValid = false;
        }

        return isValid;
    }

    public void rePublishMessage(TopicDto topicOut, String value) {
        if(topicOut == null || StringUtils.isEmpty(topicOut.getName()) || StringUtils.isEmpty(value) || topicOut.getName().contains("UNITE_BOUILLON/C1/TEMP")){
            return;
        }

        String clientBeanName = topicOut.getName() + CLIENT_BEAN_SUFFIX;

        try {
            MqttAsyncClient client = (MqttAsyncClient) applicationContext.getBean(clientBeanName);

            if (!client.isConnected()){
                client.connect();
            }

            if (client.isConnected()){
                client.publish(topicOut.getName(), getMessage(value, topicOut.getName()));
                log.info("republished to broker {} topic {}, with value {}",topicOut.getBroker().getName(),  topicOut.getName(), value);
            }
        } catch (NoSuchBeanDefinitionException e) {
            log.warn("client bean '{}' not found, attempting to initialize client for topic {}", clientBeanName, topicOut.getName());
            // Try to initialize the client on-demand and retry publish once
            try {
                String brokerAddress = topicOut.getBroker() != null ? topicOut.getBroker().getAddress() : null;
                initClient(topicOut, brokerAddress);

                // small retry: try to get the bean and publish
                MqttAsyncClient clientRetry = (MqttAsyncClient) applicationContext.getBean(clientBeanName);
                if (!clientRetry.isConnected()){
                    clientRetry.connect();
                }
                if (clientRetry.isConnected()){
                    clientRetry.publish(topicOut.getName(), getMessage(value, topicOut.getName()));
                    log.info("republished (after init) to broker {} topic {}, with value {}", topicOut.getBroker() != null ? topicOut.getBroker().getName() : "<unknown>", topicOut.getName(), value);
                } else {
                    log.error("client {} still not connected after init", clientBeanName);
                }
            } catch (Exception ex) {
                log.error("client {} not found and initialization failed for topic {}", clientBeanName, topicOut.getName(), ex);
            }
        } catch (MqttException e) {
            log.error("error republishing to broker {} topic {}, with value {}",topicOut.getBroker()!=null?topicOut.getBroker().getName():"<unknown>",  topicOut.getName(), value, e);
        }
    }

    private MqttMessage getMessage(String value, String topiName) {
        MqttMessage message = new MqttMessage();

        try {
            message.setPayload(objectMapper.writeValueAsString(TopicMessage.builder()
                .value(value)
                .build()
            ).getBytes());
        } catch (JsonProcessingException e) {
            log.error("error converting message {}, for topic Name {}", value, topiName);
            throw new RuntimeException(e);
        }

        return message;
    }

    /**
     * @param topic         TopicDto
     * @param brokerAddress String
     */
    @Override
    public void initClient(TopicDto topic, String brokerAddress) {
        log.info("start init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);

        if (topic == null || topic.getType() == TopicType.IN){
            log.info("topic {} can not be null or ingoing", topic);
            return;
        }

        if (StringUtils.isEmpty(brokerAddress)){
            log.info("broker address {} is null or empty", brokerAddress);
            return;
        }

        try {
            String clientBeanName = topic.getName() + CLIENT_BEAN_SUFFIX;
            // remove any existing client bean registered either under the new clientBeanName or under the legacy topic name
            if(applicationContext.containsBean(clientBeanName) || applicationContext.containsBean(topic.getName())){
                removeBeanFromContext(topic);
            }

            if (topic.getStatus() == Status.ACTIVATED){

                createMqttOutClient(topic, brokerAddress);
            }
        } catch (MqttException e) {
            log.error("connection failed for client {}, error {}", topic.getName(), e.getMessage());
            throw new RuntimeException(e);
        }
    }

    @Override
    public void initIntegrationFlowContext(TopicDto topic, String brokerAddress) {


        if (topic == null || topic.getType() == TopicType.OUT){
            log.info("topic {} cannot be null or outgoing", topic);
            return;
        }

        if (StringUtils.isEmpty(brokerAddress)){
            log.info("broker address {} is null or empty", brokerAddress);
            return;
        }

        log.info("start init client ingoing for topic {} on broker address {}", topic.getName(), brokerAddress);

        removeBeanFromIntegrationFlowContext(topic);

        if (topic.getStatus() == Status.ACTIVATED){
            createMqttInFlow(topic, brokerAddress);
        }
    }

    @Override
    public void updateInAndOutGoingClient(TopicDto topic, String brokerAddress) {
        if (topic == null || StringUtils.isEmpty(brokerAddress)){
            log.warn("impossible to update mqtt client topic or addresse are null");
            return;
        }

        DeviceDto deviceDto = deviceService.findByTopicName(topic.getName());
        if (topic.getType() == TopicType.IN){

            if (deviceDto != null){
                initClient(deviceDto.getTopicOut(), brokerAddress);
                initIntegrationFlowContext(topic, brokerAddress);
            }

        }else {
            if (deviceDto != null){
                initClient(topic, brokerAddress);
                initIntegrationFlowContext(deviceDto.getTopicIn(), brokerAddress);
            }
        }
    }

    /**
     * remove previously created topic listener
     * @param topic TopicDto
     */
    private void removeBeanFromIntegrationFlowContext(TopicDto topic){
        if (topic == null){
            log.error("it's not possible to remove integrationFlow from context, topicDto is null");
            return;
        }

        String flowId = topic.getName() + "_flow";
        IntegrationFlowContext.IntegrationFlowRegistration registration = flowContext.getRegistrationById(flowId);

        if (registration != null){
            registration.destroy();
        }

        // Also, if an applicationContext bean exists with the legacy topic name, remove it to avoid bean name collisions
        try {
            if (applicationContext.containsBean(topic.getName())){
                log.info("Removing legacy bean named {} before creating flow", topic.getName());
                applicationContext.removeBeanDefinition(topic.getName());
            }
        } catch (Exception e){
            log.debug("No legacy bean to remove for {} or error removing it: {}", topic.getName(), e.getMessage());
        }
    }

    /**
     * remove a previously created client from the application context
     * @param topic TopicDto
     */
    private void removeBeanFromContext(TopicDto topic) {

        if (topic == null){
            log.error("it's not possible to remove client from context, topicDto is null");
            return;
        }

        // try to remove both legacy bean name (topic.getName()) and new client bean name (topic.getName()+CLIENT_BEAN_SUFFIX)
        String legacyBeanName = topic.getName();
        String clientBeanName = topic.getName() + CLIENT_BEAN_SUFFIX;

        // remove legacy bean if exists
        try {
            MqttAsyncClient legacyClient = (MqttAsyncClient) applicationContext.getBean(legacyBeanName);
            if (legacyClient != null) {
                if (legacyClient.isConnected()){
                    legacyClient.disconnect();
                }
                log.info("destroying legacy bean {}", legacyBeanName);
                applicationContext.removeBeanDefinition(legacyBeanName);
            }
        } catch (NoSuchBeanDefinitionException | MqttException ignored) {
            // ignore if legacy not present
        }

        // remove new client bean if exists
        try {
            MqttAsyncClient mqttClient = (MqttAsyncClient) applicationContext.getBean(clientBeanName);

            if (mqttClient.isConnected()){
                mqttClient.disconnect();
            }
            log.info("destroying bean {}", clientBeanName);
            applicationContext.removeBeanDefinition(clientBeanName);
        } catch (NoSuchBeanDefinitionException | MqttException e) {
            log.info("client bean for topic {} not exist", topic.getName());
        }
    }

    /**
     * create a client for sending message for a topic
     * @param topic TopicDto
     * @param brokerAddress String
     * @throws MqttException
     */
    private void createMqttOutClient(TopicDto topic, String brokerAddress) throws MqttException {

        String serverUri = normalizeBrokerUri(brokerAddress);
        MqttAsyncClient mqttClient = new MqttAsyncClient(serverUri, topic.getName());

        // register the mqtt client bean with a deterministic name to avoid collisions with IntegrationFlow ids
        String clientBeanName = topic.getName() + CLIENT_BEAN_SUFFIX;
        applicationContext.registerBean(clientBeanName, MqttAsyncClient.class, () -> mqttClient );

        mqttClient.connect(getMqttConnectionOptions(brokerAddress));

        log.info("end init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);
    }

    /**
     * create client for incoming message for one topic from broker
     * @param topic TopicDto
     * @param brokerAddress String
     */
    public void createMqttInFlow(TopicDto topic, String brokerAddress){
        log.info("start init client ongoing for topic {} on broker address {}", topic.getName(), brokerAddress);
        Mqttv5PahoMessageDrivenChannelAdapter messageProducer =
                new Mqttv5PahoMessageDrivenChannelAdapter(getMqttConnectionOptions(brokerAddress, topic), String.valueOf(topic.hashCode()), topic.getName());
        messageProducer.setPayloadType(String.class);
        messageProducer.setQos(topic.getQos());

        IntegrationFlow integrationFlow = IntegrationFlow.from(messageProducer)
                .handle(m -> {
                    try {
                        readMessage((Message<Object>) m);
                    } catch (JsonProcessingException e) {
                        log.error("error getting message {}", m);
                        throw new RuntimeException(e);
                    }
                })
                .get();

        // register flow with a distinct id to avoid name collision with mqtt client bean
        String flowId = topic.getName() + "_flow";
        flowContext.registration(integrationFlow).autoStartup(true).id(flowId).register();

        log.info("end init client ingoing for topic {} on broker address {}", topic.getName(), brokerAddress);

    }

    public MqttConnectionOptions getMqttConnectionOptions(String brokerAddress) {
        // deprecated single-arg method kept for compatibility; delegate to new method with null topic
        return getMqttConnectionOptions(brokerAddress, null);
    }

    /**
     * Build connection options and prefer per-broker credentials when available. Falls back to global credentials.
     */
    public MqttConnectionOptions getMqttConnectionOptions(String brokerAddress, TopicDto topic) {
        MqttConnectionOptions connectionOptions = new MqttConnectionOptions();
        // accept brokerAddress either with or without port. Normalize to full URI tcp://host:port
        String serverUri = normalizeBrokerUri(brokerAddress);
        connectionOptions.setServerURIs(new String[]{ serverUri });
        connectionOptions.setConnectionTimeout(30000);
        connectionOptions.setMaxReconnectDelay(1000);
        connectionOptions.setAutomaticReconnect(true);
        connectionOptions.setCleanStart(false);
        // If per-broker credentials exist, use them, otherwise fall back to global credentials
        String user = null;
        String pass = null;
        if (topic != null && topic.getBroker() != null) {
            user = topic.getBroker().getUsername();
            pass = topic.getBroker().getPassword();
        }

        try {
            if (user == null || user.trim().isEmpty()) {
                user = mqttUsername;
                pass = mqttPassword;
            }

            if (user != null && !user.trim().isEmpty()) {
                if (pass == null) pass = "";
                connectionOptions.setUserName(user);
                connectionOptions.setPassword(pass.getBytes());
                log.debug("Setting MQTT credentials user='{}' for broker {}", user, serverUri);
            } else {
                log.debug("No MQTT credentials set for broker {} (using anonymous)", serverUri);
            }
        } catch (NoSuchMethodError ignored) {
            log.debug("MqttConnectionOptions does not support setting username/password on this Paho library version");
        }

        return connectionOptions;
    }

    /**
     * Normalize broker address to a full TCP URI acceptable by Paho (tcp://host:port).
     * If brokerAddress already contains a port (e.g. 192.168.1.119:1883) it will be preserved.
     * If brokerAddress contains the protocol already, it will be returned as-is.
     */
    private String normalizeBrokerUri(String brokerAddress){
        if (StringUtils.isEmpty(brokerAddress)) return brokerAddress;
        String addr = brokerAddress.trim();
        if (addr.startsWith("tcp://")) return addr;
        if (addr.contains(":")) {
            // assume host:port already provided
            return PROTOCOL + addr;
        }
        return PROTOCOL + addr + MQTT_PORT;
    }
}
