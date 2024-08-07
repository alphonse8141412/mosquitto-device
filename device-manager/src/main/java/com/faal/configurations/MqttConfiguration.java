package com.faal.configurations;

import com.faal.enumerate.Status;
import com.faal.enumerate.TopicType;
import com.faal.model.BrokerDto;
import com.faal.model.TopicDto;
import com.faal.services.BrokerService;
import com.faal.services.MqttService;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.eclipse.paho.mqttv5.client.IMqttClient;
import org.eclipse.paho.mqttv5.client.MqttClient;
import org.eclipse.paho.mqttv5.client.MqttConnectionOptions;
import org.eclipse.paho.mqttv5.common.MqttException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.integration.dsl.IntegrationFlow;
import org.springframework.integration.dsl.context.IntegrationFlowContext;
import org.springframework.integration.mqtt.inbound.Mqttv5PahoMessageDrivenChannelAdapter;
import org.springframework.messaging.Message;
import org.springframework.web.context.support.GenericWebApplicationContext;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.concurrent.atomic.AtomicReference;

@Configuration
@Slf4j
public class MqttConfiguration {

    @Autowired
    private BrokerService brokerService;
    @Autowired
    MqttService mqttService;

    @Autowired
    private IntegrationFlowContext flowContext;
    @Autowired
    private GenericWebApplicationContext applicationContext;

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
            .map(topicDto -> mqttInFlow(topicDto, address.get()))
            .forEach(integrationFlow -> flowContext.registration(integrationFlow).autoStartup(true).id(integrationFlow.toString()).register());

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
            .peek(topicDto -> log.info("init topic {}", topicDto.getName()))
            .map(topicDto -> initClient(topicDto, address.get()))
            .filter(Objects::nonNull)
            .forEach(iMqttClient -> applicationContext.registerBean(iMqttClient.getClientId(), IMqttClient.class, () -> iMqttClient ));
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

    IntegrationFlow mqttInFlow(TopicDto topic, String brokerAddress){
        log.info("init topic {} on broker address {}", topic.getName(), brokerAddress);

        Mqttv5PahoMessageDrivenChannelAdapter messageProducer =
            new Mqttv5PahoMessageDrivenChannelAdapter(getMqttConnectionOptions(brokerAddress), String.valueOf(topic.hashCode()), topic.getName());
        messageProducer.setPayloadType(String.class);
        messageProducer.setQos(topic.getQos());

        return IntegrationFlow.from(messageProducer)
            .handle(m -> mqttService.readMessage((Message<Object>) m))
            .get();
    }
    IMqttClient initClient(TopicDto topic, String brokerAddress){
        log.info("start init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);
        MqttConnectionOptions options = new MqttConnectionOptions();
        options.setAutomaticReconnect(true);
        options.setCleanStart(false);
        options.setConnectionTimeout(10);

        IMqttClient publisher;
        try {
            publisher = new MqttClient("tcp://".concat(brokerAddress).concat(":1883"), topic.getName());
            publisher.connect(options);
            log.info("end init client outgoing for topic {} on broker address {}", topic.getName(), brokerAddress);
            return publisher;
        } catch (MqttException e) {
            log.error("connection failed for client {}", topic.getName());
        }

        return null;
    }
}
