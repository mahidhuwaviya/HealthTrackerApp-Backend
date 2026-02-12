package com.health.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;


public enum ExerciseType {
    PILATES, GYM, HOME, HOME_GYM, OUTDOOR;

    @JsonCreator
    public static ExerciseType fromValue(String value) {
        return ExerciseType.valueOf(value.toUpperCase().replace("-", "_"));
    }
}