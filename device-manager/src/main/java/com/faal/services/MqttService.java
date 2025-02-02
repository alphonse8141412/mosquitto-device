package com.faal.services;

import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import com.fasterxml.jackson.core.JsonProcessingException;
import org.apache.commons.collections4.queue.CircularFifoQueue;
import org.springframework.messaging.Message;

import java.util.List;
import java.util.Map;

public interface MqttService {

    void readMessage(Message<Object> message) throws JsonProcessingException;

    void initClient(TopicDto topic, String brokerAddress);
    void initIntegrationFlowContext(TopicDto topic, String brokerAddress);
    void updateInAndOutGoingClient(TopicDto topic, String brokerAddress);
    void rePublishMessage(TopicDto topicOut, String value);
}
