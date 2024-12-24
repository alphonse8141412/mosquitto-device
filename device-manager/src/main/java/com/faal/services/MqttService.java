package com.faal.services;

import com.faal.model.MemoryValueDto;
import com.faal.model.TopicDto;
import org.quartz.SchedulerException;
import org.springframework.messaging.Message;

public interface MqttService {

    void readMessage(Message<Object> message);

    void initClient(TopicDto topic, String brokerAddress);

    void rePublishMessage(TopicDto topicOut, MemoryValueDto value, String inputTopic);
}
