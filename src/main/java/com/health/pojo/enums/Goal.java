package com.health.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;


public enum Goal {
    WEIGHT_LOSS, MUSCLE_GAIN, MAINTENANCE, ATHLETIC_PERFORMANCE;

    @JsonCreator
    public static Goal fromValue(String value) {
        return Goal.valueOf(value.toUpperCase().replace("-", "_"));
    }
}