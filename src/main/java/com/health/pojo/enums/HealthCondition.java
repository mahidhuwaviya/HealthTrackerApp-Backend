package com.health.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum HealthCondition {
    NONE, DIABETES, HYPERTENSION, ASTHMA, HEART_DISEASE, 
    KIDNEY_DISEASE, ARTHRITIS, PREGNANCY, OTHER;

    @JsonCreator
    public static HealthCondition fromValue(String value) {
        return HealthCondition.valueOf(value.toUpperCase().replace("-", "_"));
    }
}