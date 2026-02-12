package com.health.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum ActivityLevel {
    SEDENTARY, LIGHTLY_ACTIVE, MODERATELY_ACTIVE, VERY_ACTIVE;

    @JsonCreator
    public static ActivityLevel fromValue(String value) {
        return ActivityLevel.valueOf(value.toUpperCase().replace("-", "_"));
    }
}

