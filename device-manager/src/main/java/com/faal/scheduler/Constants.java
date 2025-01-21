package com.faal.scheduler;

import lombok.Getter;
import lombok.Setter;

public enum Constants {
    DATE("DATE"),
    STATUS_CANCELLED("CANCELLED"),
    SAVE("SAVE"),
    DEVICE_VALUE_SAVING("DEVICE_VALUE_SAVING");

    @Getter
    String value;

    Constants(String value) {
        this.value = value;
    }
}
