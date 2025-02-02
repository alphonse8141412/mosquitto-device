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


    @Override
    public void readMessage(Message<Object> message) throws JsonProcessingException {
        LocalDateTime start = LocalDateTime.now();
        MessageHeaders headers = message.getHeaders();
        String topicName = (String) headers.get(TopicMessageCustomHeaders.TOPIC_NAME.getValue());

        log.info("received message {} from topic {}", message, topicName);

        if(!isValid(topicName)){
            return;
        }

        TopicMessage topicMessage = getPayload(message, topicName);

        if (topicMessage.getValue() == null){
            log.info("topic {} value not correct", topicName);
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

                if (memoryAddressDto.isAutoSave() && isItMomentToSave(memoryAddressDto.getCode())){
                    schedulerService.updateSavingStatus(Constants.DEVICE_VALUE_SAVING.getValue(), memoryAddressDto.getCode(), false);

                    memoryValueService.save(memoryValue);
                    log.info("saved memory from topic {}", topicName);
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
            if (payload instanceof byte[]){
                return objectMapper.readValue(new String((byte[]) message.getPayload(), StandardCharsets.UTF_8), TopicMessage.class);
            } else if (payload instanceof String) {
                return objectMapper.readValue(message.getPayload().toString(), TopicMessage.class);
            }else {
                log.error(" payload {} not correct from topic {}", payload, topic);
                throw new  BadRequestException("error converting payload from topic " +topic);
            }

        }catch(IOException e){
            log.error("error converting payload {} from topic {}", payload, topic);
            throw new  BadRequestException("error converting payload from topic " +topic);
        }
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

        try {

            MqttAsyncClient client = (MqttAsyncClient) applicationContext.getBean(topicOut.getName());

            if (!client.isConnected()){
                client.connect();
            }

            if (client.isConnected()){
                client.publish(topicOut.getName(), getMessage(value, topicOut.getName()));
                log.info("republished to broker {} topic {}, with value {}",topicOut.getBroker().getName(),  topicOut.getName(), value);
            }
        } catch (NoSuchBeanDefinitionException e) {
            log.error("client {} not found", topicOut.getName());
        } catch (MqttException e) {
            log.error("error republishing to broker {} topic {}, with value {}",topicOut.getBroker().getName(),  topicOut.getName(), value);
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
            if(applicationContext.containsBean(topic.getName())){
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

        IntegrationFlowContext.IntegrationFlowRegistration registration = flowContext.getRegistrationById(topic.getName());

        if (registration != null){
            registration.destroy();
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

        try {
            MqttAsyncClient mqttClient = (MqttAsyncClient) applicationContext.getBean(topic.getName());

            if (mqttClient.isConnected()){
                mqttClient.disconnect();
            }
            log.info("destroying bean {}", topic.getName());
            applicationContext.removeBeanDefinition(topic.getName());
        } catch (NoSuchBeanDefinitionException | MqttException e) {
            log.info("bean {} not exist", topic.getName());
        }
    }

    /**
     * create a client for sending message for a topic
     * @param topic TopicDto
     * @param brokerAddress String
     * @throws MqttException
     */
    private void createMqttOutClient(TopicDto topic, String brokerAddress) throws MqttException {

        MqttAsyncClient mqttClient = new MqttAsyncClient(PROTOCOL.concat(brokerAddress).concat(MQTT_PORT), topic.getName());

        applicationContext.registerBean(mqttClient.getClientId(), MqttAsyncClient.class, () -> mqttClient );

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
                new Mqttv5PahoMessageDrivenChannelAdapter(getMqttConnectionOptions(brokerAddress), String.valueOf(topic.hashCode()), topic.getName());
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

        flowContext.registration(integrationFlow).autoStartup(true).id(topic.getName()).register();

        log.info("end init client ingoing for topic {} on broker address {}", topic.getName(), brokerAddress);

    }

    public MqttConnectionOptions getMqttConnectionOptions(String brokerAddress) {
        MqttConnectionOptions connectionOptions = new MqttConnectionOptions();
        connectionOptions.setServerURIs(new String[]{ "tcp://"+brokerAddress+":1883" });
        connectionOptions.setConnectionTimeout(30000);
        connectionOptions.setMaxReconnectDelay(1000);
        connectionOptions.setAutomaticReconnect(true);
        connectionOptions.setCleanStart(false);

        return connectionOptions;
    }
}
