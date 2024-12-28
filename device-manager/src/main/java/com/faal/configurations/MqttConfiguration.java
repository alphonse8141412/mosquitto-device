package com.faal.configurations;

import com.faal.enumerate.DeviceStatus;
import com.faal.enumerate.Status;
import com.faal.enumerate.TopicType;
import com.faal.model.BrokerDto;
import com.faal.model.DeviceDto;
import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.faal.services.BrokerService;
import com.faal.services.DeviceService;
import com.faal.services.MqttService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.eclipse.paho.mqttv5.client.IMqttClient;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.Pageable;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.context.IntegrationFlowContext;
import org.springframework.integration.mqtt.inbound.Mqttv5PahoMessageDrivenChannelAdapter;
import org.springframework.messaging.Message;
import org.springframework.web.context.support.GenericWebApplicationContext;

import java.util.*;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
@Slf4j
public class MqttConfiguration {

    @Autowired
    private BrokerService brokerService;
    @Autowired
    MqttService mqttService;

    @PostConstruct
    public void mqttInit() {

        AtomicReference<String> address = new AtomicReference<>("");
        List<BrokerDto> brokers = brokerService.getAll();


        brokers.stream()
            .filter(brokerDto -> brokerDto.getStatus() == Status.ACTIVATED)
            .map(brokerDto -> {
                log.info("inbound, init client for broker {} on address {}", brokerDto.getName(), brokerDto.getAddress());
                address.set(brokerDto.getAddress());
                return brokerDto.getTopics();
            }).flatMap(Collection::stream)
            .filter(topicDto -> topicDto.getStatus() == Status.ACTIVATED)
            .filter(topicDto -> topicDto.getType() == TopicType.IN)
            .peek(topicDto -> log.info("init topic {}", topicDto.getName()))
            .forEach(topicDto -> mqttService.initIntegrationFlowContext(topicDto, address.get()));

        //init outbound

        brokers.stream()
            .filter(brokerDto -> brokerDto.getStatus() == Status.ACTIVATED)
            .map(brokerDto -> {
                log.info("inbound, init client for broker {} on address {}", brokerDto.getName(), brokerDto.getAddress());
                address.set(brokerDto.getAddress());
                return brokerDto.getTopics();
            }).flatMap(Collection::stream)
            .filter(topicDto -> topicDto.getStatus() == Status.ACTIVATED)
            .filter(topicDto -> topicDto.getType() == TopicType.OUT)
            .forEach(topicDto -> mqttService.initClient(topicDto, address.get()));
    }

    @Bean(name = "realtimeMemoryValueFromTopics")
    public Map<String, CircularFifoQueue<MemoryValueDto>> realtimeMemoryValueFromTopics(){
        log.info("start init initRealtimeMemoryValueDtoMap");

        return new HashMap<>();
    }
}
