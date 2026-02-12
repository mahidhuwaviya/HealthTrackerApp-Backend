package com.health.pojo.enums;

public enum WorkoutType {
	STRENGTH_TRAINING(5.0),
    CARDIO_VIGOROUS(8.0),
    CARDIO_LIGHT(3.5),
    YOGA(2.5),
    HIIT(10.0),
    WALKING(3.0);

    private final double metValue;

    WorkoutType(double metValue) {
        this.metValue = metValue;
    }

    public double getMetValue() {
        return metValue;
    }
}
