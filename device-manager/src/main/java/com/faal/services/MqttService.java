package com.faal.services;

import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import org.eclipse.paho.mqttv5.client.IMqttClient;
import org.springframework.messaging.Message;

public interface MqttService {

    void readMessage(Message<Object> message);

    boolean addTopic(String name);

    IMqttClient initClient(TopicDto topic, String brokerAddress);

    void rePublishMessage(TopicDto topicOut, MemoryValueDto value, String inputTopic);
}
