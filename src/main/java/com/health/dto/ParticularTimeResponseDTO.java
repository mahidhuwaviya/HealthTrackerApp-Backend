package com.health.dto;

import com.health.pojo.WalkingLog;

public class ParticularTimeResponseDTO {
	
	private MealResponseDTO foodData;
    private WaterResponseDTO waterData;
    private WalkingResponseDTO stepData;
    private WorkoutResponseDTO exerciseData;
    private UserProfileDataDTO userData;
    
    
    public ParticularTimeResponseDTO() {
		super();
	}
	public ParticularTimeResponseDTO(MealResponseDTO foodData, WaterResponseDTO waterData, WalkingResponseDTO stepData,
			WorkoutResponseDTO exerciseData, UserProfileDataDTO userData) {
		super();
		this.foodData = foodData;
		this.waterData = waterData;
		this.stepData = stepData;
		this.exerciseData = exerciseData;
		this.userData = userData;
	}
	// Getters and Setters
	public MealResponseDTO getFoodData() {
		return foodData;
	}
	public void setFoodData(MealResponseDTO foodData) {
		this.foodData = foodData;
	}
	public WaterResponseDTO getWaterData() {
		return waterData;
	}
	public void setWaterData(WaterResponseDTO waterData) {
		this.waterData = waterData;
	}
	public WalkingResponseDTO getStepData() {
		return stepData;
	}
	public void setStepData(WalkingResponseDTO stepData) {
		this.stepData = stepData;
	}
	public WorkoutResponseDTO getExerciseData() {
		return exerciseData;
	}
	public void setExerciseData(WorkoutResponseDTO exerciseData) {
		this.exerciseData = exerciseData;
	}
	public UserProfileDataDTO getUserData() {
		return userData;
	}
	public void setUserData(UserProfileDataDTO userData) {
		this.userData = userData;
	}
	@Override
	public String toString() {
		return "ParticularTimeResponseDTO [foodData=" + foodData + ", waterData=" + waterData + ", stepData=" + stepData
				+ ", exerciseData=" + exerciseData + ", userData=" + userData + "]";
	}
	
}
