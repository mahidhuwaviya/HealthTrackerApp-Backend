package com.health.pojo.enums;

import com.fasterxml.jackson.annotation.JsonCreator;

public enum DietaryPreference {
    VEGAN, KETO, PALEO, VEGETARIAN, GLUTEN_FREE, NO_PREFERENCE;

    @JsonCreator
    public static DietaryPreference fromValue(String value) {
        return DietaryPreference.valueOf(value.toUpperCase().replace("-", "_"));
    }
}