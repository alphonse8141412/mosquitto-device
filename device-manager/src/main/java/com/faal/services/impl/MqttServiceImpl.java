package com.faal.services.impl;

import com.faal.enumerate.DeviceStatus;
import com.faal.enumerate.Status;
import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.enumerate.TopicType;
import com.faal.exceptions.BadRequestException;
import com.faal.model.*;
import com.faal.scheduler.Constants;
import com.faal.services.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.apache.commons.lang3.StringUtils;
import org.eclipse.paho.mqttv5.client.IMqttClient;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.eclipse.paho.mqttv5.common.MqttMessage;
import org.eclipse.paho.mqttv5.common.packet.MqttProperties;
import org.eclipse.paho.mqttv5.common.packet.UserProperty;
import org.quartz.SchedulerException;
import org.springframework.beans.factory.NoSuchBeanDefinitionException;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Lazy;
import org.springframework.data.domain.Pageable;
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
import java.time.LocalDateTime;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;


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

    public MqttServiceImpl(TopicService topicService, MemoryValueService memoryValueService, MemoryAddressService memoryAddressService, GenericWebApplicationContext applicationContext, ObjectMapper objectMapper, SchedulerService schedulerService, IntegrationFlowContext flowContext, DeviceService deviceService, @Qualifier("realtimeMemoryValueFromTopics") @Lazy Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics) {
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
    public void readMessage(Message<Object> message) {

        MessageHeaders headers = message.getHeaders();
        String topicName = (String) headers.get(TopicMessageCustomHeaders.TOPIC_NAME.getValue());
        String memoryCode = (String) headers.get(TopicMessageCustomHeaders.MEMORY_CODE.getValue());

        log.info("received message {} from topic {}", message, topicName);

        if(!isValid(topicName, memoryCode)){
            return;
        }

        Optional<TopicDto> topic = topicService.findByName(topicName);

        if (topic.isEmpty()){
            log.error("value {} from not existing topic {}", message.getPayload(), topicName);
            throw new  NotFoundException("no existing topic " + topicName);
        }else{

            TopicMessage topicMessage = getPayload(message, topicName);

            Optional<MemoryAddressDto> optionalMemoryAddress = memoryAddressService.findByCode(memoryCode);

            if (optionalMemoryAddress.isEmpty()){
                log.error("no memory address found for memory code {} from topic {}", memoryCode, topic);
                throw new  NotFoundException("no memory address found for memory code " + memoryCode);
            }

            MemoryAddressDto memoryAddressDto = optionalMemoryAddress.get();

            MemoryValueDto memoryValue = MemoryValueDto.builder()
                .memoryAddress(memoryAddressDto)
                .creationDate(LocalDateTime.now())
                .lastUpdate(LocalDateTime.now())
                .value(topicMessage.getValue())
                .build();

            updateRetainedMemoryValues(memoryAddressDto, memoryValue);

            if (memoryAddressDto.isAutoSave() && isItMomentToSave(memoryAddressDto.getCode())){
                schedulerService.updateSavingStatus(Constants.DEVICE_VALUE_SAVING.getValue(), memoryAddressDto.getCode(), false);

                memoryValue = memoryValueService.save(memoryValue);
                log.info("saved memory from topic {}", topic.get().getName());
            }

            TopicDto topicOut = memoryAddressDto.getDevice().getTopicOut();
            rePublishMessage(topicOut, memoryValue, topicName);
        }
    }

    private void updateRetainedMemoryValues(MemoryAddressDto memoryAddress, MemoryValueDto memoryValue) {
        CircularFifoQueue<MemoryValueDto> values = realtimeMemoryValueFromTopics.get(memoryAddress.getCode());

        if (values != null){
            values.add(memoryValue);
        }else {
            if (memoryAddress.getRealtimeValuesToMaintain() == null)
                memoryAddress.setRealtimeValuesToMaintain(60);

            if (memoryAddress.getSamplingRate() == null)
                memoryAddress.setSamplingRate(1);

            //convert RealtimeValuesToMaintain in milli sec: getRealtimeValuesToMaintain * 60000
            int numberOfSamplingToKeepInMemory = memoryAddress.getRealtimeValuesToMaintain() * 60000  * memoryAddress.getSamplingRate();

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
                return new ObjectMapper().readValue(new String((byte[]) message.getPayload(), StandardCharsets.UTF_8), TopicMessage.class);
            } else if (payload instanceof String) {
                return new ObjectMapper().readValue(message.getPayload().toString(), TopicMessage.class);
            }else {
                log.error(" payload {} not correct from topic {}", payload, topic);
                throw new  BadRequestException("error converting payload from topic " +topic);
            }

        }catch(IOException e){
            log.error("error converting payload {} from topic {}", payload, topic);
            throw new  BadRequestException("error converting payload from topic " +topic);
        }
    }

    private boolean isValid(String topicName, String memoryCode) {
        boolean isValid = true;

        if (StringUtils.isEmpty(topicName)){
            isValid = false;
            log.error("no topic name in message header");
        }

        if (memoryCode == null){
            isValid = false;
            log.error("no memory code in message header for existing topic {}", topicName);
        }

        return isValid;
    }

    @Override
    public void rePublishMessage(TopicDto topicOut, MemoryValueDto value, String inputTopic) {
        if(topicOut == null || StringUtils.isEmpty(inputTopic)){
            return;
        }

        try {

            IMqttClient client = (IMqttClient) applicationContext.getBean(topicOut.getName());

            if (!client.isConnected()){
                client.connect();
            }

            if (client.isConnected()){
                client.publish(topicOut.getName(), getMessage(value, topicOut.getName()));
                log.info("republished to broker {} topic {}, address {} with value {}",topicOut.getBroker().getName(),  topicOut.getName(), value.getMemoryAddress().getName(), value.getValue());
            }
        } catch (NoSuchBeanDefinitionException e) {
            log.error("client {} not found", inputTopic);
        } catch (MqttException e) {
            log.error("error republishing to broker {} topic {}, address {} with value {}",topicOut.getBroker().getName(),  topicOut.getName(), value.getMemoryAddress().getName(), value.getValue());
        }
    }

    private MqttMessage getMessage(MemoryValueDto value, String topiName) {
        MqttMessage message = new MqttMessage();

        MqttProperties properties = new MqttProperties();
        List<UserProperty> userProperty = List.of(new UserProperty(TopicMessageCustomHeaders.TOPIC_NAME.getValue(), topiName));
        properties.setUserProperties(userProperty);
        message.setProperties(properties);

        try {
            message.setPayload(objectMapper.writeValueAsString(value).getBytes());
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
        if (topic.getType() == TopicType.IN){
            initClient(deviceService.findByTopicName(topic.getName()).getTopicOut(), brokerAddress);
            initIntegrationFlowContext(topic, brokerAddress);
        }else {
            initClient(topic, brokerAddress);
            initIntegrationFlowContext(deviceService.findByTopicName(topic.getName()).getTopicIn(), brokerAddress);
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
            IMqttClient iMqttClient = (IMqttClient) applicationContext.getBean(topic.getName());

            if (iMqttClient.isConnected()){
                iMqttClient.disconnect();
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

        IMqttClient iMqttClientNew = new MqttClient(PROTOCOL.concat(brokerAddress).concat(MQTT_PORT), topic.getName());

        applicationContext.registerBean(iMqttClientNew.getClientId(), IMqttClient.class, () -> iMqttClientNew );

        iMqttClientNew.connect(getMqttConnectionOptions(brokerAddress));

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
                .handle(m -> readMessage((Message<Object>) m))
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
