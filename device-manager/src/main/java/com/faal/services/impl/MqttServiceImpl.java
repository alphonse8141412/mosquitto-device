package com.faal.services.impl;

import com.faal.enumerate.Status;
import com.faal.enumerate.TopicMessageCustomHeaders;
import com.faal.exceptions.BadRequestException;
import com.faal.model.MemoryAddressDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.model.TopicMessage;
import com.faal.scheduler.Constants;
import com.faal.services.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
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
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.context.support.GenericWebApplicationContext;

import javax.ws.rs.NotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class MqttServiceImpl implements MqttService {

    private static final String MQTT_PORT = ":1883";
    private static final String PROTOCOL = "tcp://";
    @Autowired
    private TopicService topicService;
    @Autowired
    private MemoryValueService memoryValueService;

    @Autowired
    private MemoryAddressService memoryAddressService;
    @Autowired
    private GenericWebApplicationContext applicationContext;
    @Autowired
    private ObjectMapper objectMapper;
    @Autowired
    SchedulerService schedulerService;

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



            if (memoryAddressDto.isAutoSave() && isItMomentToSave(memoryAddressDto.getCode())){
                schedulerService.updateSavingStatus(Constants.DEVICE_VALUE_SAVING.getValue(), memoryAddressDto.getCode(), false);

                memoryValue = memoryValueService.save(memoryValue);
                log.info("saved memory from topic {}", topic.get().getName());
            }

            TopicDto topicOut = memoryAddressDto.getDevice().getTopicOut();
            rePublishMessage(topicOut, memoryValue, topicName);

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
                //log.info("republish to topic {} with value {}", topicOut, value);
            }
        } catch (MqttException | NoSuchBeanDefinitionException e) {
            log.error("client {} not found", inputTopic);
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


    @Override
    public void initClient(TopicDto topic, String brokerAddress) {
        log.info("start init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);

        if (brokerAddress == null){
            log.info("broker address {} is null or empty", brokerAddress);

            return;
        }

        try {
            if(applicationContext.containsBean(topic.getName())){
                try {
                    IMqttClient iMqttClient = (IMqttClient) applicationContext.getBean(topic.getName());

                    if (iMqttClient.isConnected()){
                        iMqttClient.disconnect();
                    }
                    log.info("destroying bean {}", topic.getName());
                    applicationContext.removeBeanDefinition(topic.getName());
                } catch (NoSuchBeanDefinitionException e) {
                    log.info("bean {} not exist", topic.getName());
                }
            }

            if (topic.getStatus() == Status.ACTIVATED){

                IMqttClient iMqttClientNew = new MqttClient(PROTOCOL.concat(brokerAddress).concat(MQTT_PORT), topic.getName());

                applicationContext.registerBean(iMqttClientNew.getClientId(), IMqttClient.class, () -> iMqttClientNew );
                MqttConnectionOptions options = new MqttConnectionOptions();
                options.setAutomaticReconnect(true);
                options.setCleanStart(false);
                options.setConnectionTimeout(10);

                iMqttClientNew.connect(options);

                log.info("end init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);
            }
        } catch (MqttException e) {
            log.error("connection failed for client {}", topic.getName());
        }
    }
}
