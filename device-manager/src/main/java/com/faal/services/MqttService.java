package com.faal.services;

import org.springframework.messaging.Message;

public interface MqttService {

    void readMessage(Message<Object> message);

    boolean addTopic(String name);
}
