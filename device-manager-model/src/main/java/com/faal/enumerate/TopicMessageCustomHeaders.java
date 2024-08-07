package com.faal.enumerate;

import lombok.Getter;

@Getter
public enum TopicMessageCustomHeaders {
    MEMORY_CODE("custom_memory_code"), TOPIC_NAME("mqtt_receivedTopic"), DEVICE_CODE("device_code");

    private final String value;

    TopicMessageCustomHeaders(String value) {
        this.value = value;
    }
}
