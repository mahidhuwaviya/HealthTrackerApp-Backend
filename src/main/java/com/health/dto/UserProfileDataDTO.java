package com.health.dto;

import java.util.List;

import com.health.pojo.UserProfileData;
import com.health.pojo.enums.ActivityLevel;
import com.health.pojo.enums.DietaryPreference;
import com.health.pojo.enums.ExerciseType;
import com.health.pojo.enums.Gender;
import com.health.pojo.enums.Goal;
import com.health.pojo.enums.HealthCondition;


public class UserProfileDataDTO {
	private Integer age;
	private Double currentHeightCm;
	private String heightUnit;
	private Double currentWeightKg;
	private String weightUnit;
	private Double bmi;
	private Double targetDailyCalorie;
	private Integer targetDailyWalk ;
	private Double dailyWaterGoalMl;
	private Double targetWeightKg;
	private Double dailyGoalWorkoutTarget;
	private Integer heartRate;
	private Gender Gender;
	private Goal goal;
	private ActivityLevel activityLevel;
	private List<ExerciseType> exerciseTypes;
	private List<DietaryPreference> dietaryPreferences;
	private List<HealthCondition> healthConditions;
    private Boolean isOnboardingComplete = false;
    
    
    public UserProfileDataDTO() {
		super();
		// TODO Auto-generated constructor stub
	}


	public static UserProfileDataDTO fromEntity(UserProfileData entity) {
        if (entity == null) {
            return null;
        }

        UserProfileDataDTO dto = new UserProfileDataDTO();

        // Mapping Simple Fields
        dto.setTargetDailyCalorie(entity.getTargetDailyCalorie());
        dto.setTargetDailyWalk(entity.getTargetDailyWalk());
        dto.setAge(entity.getAge());
        dto.setCurrentHeightCm(entity.getCurrentHeightCm());
        dto.setHeightUnit(entity.getHeightUnit());
        dto.setCurrentWeightKg(entity.getCurrentWeightKg());
        dto.setWeightUnit(entity.getWeightUnit());
        dto.setBmi(entity.getBmi());
        dto.setTargetDailyCalorie(entity.getTargetDailyCalorie());
        dto.setdailyWaterGoalMl(entity.getDailyWaterGoalMl());
        dto.setTargetWeightKg(entity.getTargetWeightKg());
        
        // Note: Ensure your Entity variable name matches (Weakly vs Weekly)
        dto.setDailyGoalWorkoutTarget(entity.getDailyGoalWorkoutTarget());
        
        dto.setHeartRate(entity.getHeartRate());
        dto.setIsOnboardingComplete(entity.getIsOnboardingComplete());

        // Mapping Enums
        dto.setGender(entity.getGender());
        dto.setGoal(entity.getGoal());
        dto.setActivityLevel(entity.getActivityLevel());

        // Mapping Lists (JPA Collections to DTO Lists)
        // We create new lists to avoid reference issues
        if (entity.getExerciseTypes() != null) {
            dto.setExerciseTypes(new java.util.ArrayList<>(entity.getExerciseTypes()));
        }
        
        if (entity.getDietaryPreferences() != null) {
            dto.setDietaryPreferences(new java.util.ArrayList<>(entity.getDietaryPreferences()));
        }
        
        if (entity.getHealthConditions() != null) {
            dto.setHealthConditions(new java.util.ArrayList<>(entity.getHealthConditions()));
        }

        return dto;
    }
    
    
	
//	public UserProfileDataDTO(Integer age, Double currentHeightCm, String heightUnit, Double currentWeightKg,
//			String weightUnit, Double bmi, Double targetDailyCalorie, Double dailyWaterGoalMl, Double targetWeightKg,
//			Double dailyGoalWorkoutTarget, Integer heartRate, com.health.pojo.enums.Gender gender, Goal goal,
//			ActivityLevel activityLevel, List<ExerciseType> exerciseTypes, List<DietaryPreference> dietaryPreferences,
//			List<HealthCondition> healthConditions, Boolean isOnboardingComplete) {
//		super();
//		this.age = age;
//		this.currentHeightCm = currentHeightCm;
//		this.heightUnit = heightUnit;
//		this.currentWeightKg = currentWeightKg;
//		this.weightUnit = weightUnit;
//		this.bmi = bmi;
//		this.targetDailyCalorie = targetDailyCalorie;
//		this.dailyWaterGoalMl = dailyWaterGoalMl;
//		this.targetWeightKg = targetWeightKg;
//		this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
//		this.heartRate = heartRate;
//		this.Gender = gender;
//		this.goal = goal;
//		this.activityLevel = activityLevel;
//		this.exerciseTypes = exerciseTypes;
//		this.dietaryPreferences = dietaryPreferences;
//		this.healthConditions = healthConditions;
//		this.isOnboardingComplete = isOnboardingComplete;
//	}


	public Integer getAge() {
		return age;
	}
	public UserProfileDataDTO(Integer age, Double currentHeightCm, String heightUnit, Double currentWeightKg,
		String weightUnit, Double bmi, Double targetDailyCalorie, Integer targetDailyWalk, Double dailyWaterGoalMl,
		Double targetWeightKg, Double dailyGoalWorkoutTarget, Integer heartRate, Gender gender,
		Goal goal, ActivityLevel activityLevel, List<ExerciseType> exerciseTypes,
		List<DietaryPreference> dietaryPreferences, List<HealthCondition> healthConditions,
		Boolean isOnboardingComplete) {
	super();
	this.age = age;
	this.currentHeightCm = currentHeightCm;
	this.heightUnit = heightUnit;
	this.currentWeightKg = currentWeightKg;
	this.weightUnit = weightUnit;
	this.bmi = bmi;
	this.targetDailyCalorie = targetDailyCalorie;
	this.targetDailyWalk = targetDailyWalk;
	this.dailyWaterGoalMl = dailyWaterGoalMl;
	this.targetWeightKg = targetWeightKg;
	this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
	this.heartRate = heartRate;
	this.Gender = gender;
	this.goal = goal;
	this.activityLevel = activityLevel;
	this.exerciseTypes = exerciseTypes;
	this.dietaryPreferences = dietaryPreferences;
	this.healthConditions = healthConditions;
	this.isOnboardingComplete = isOnboardingComplete;
}
	


	public Integer getTargetDailyWalk() {
		return targetDailyWalk;
	}


	public void setTargetDailyWalk(Integer targetDailyWalk) {
		this.targetDailyWalk = targetDailyWalk;
	}




	public void setAge(Integer age) {
		this.age = age;
	}
	public Double getCurrentHeightCm() {
		return currentHeightCm;
	}
	public void setCurrentHeightCm(Double currentHeightCm) {
		this.currentHeightCm = currentHeightCm;
	}
	public String getHeightUnit() {
		return heightUnit;
	}
	public void setHeightUnit(String heightUnit) {
		this.heightUnit = heightUnit;
	}
	public Double getCurrentWeightKg() {
		return currentWeightKg;
	}
	public void setCurrentWeightKg(Double currentWeightKg) {
		this.currentWeightKg = currentWeightKg;
	}
	public String getWeightUnit() {
		return weightUnit;
	}
	public void setWeightUnit(String weightUnit) {
		this.weightUnit = weightUnit;
	}
	public Double getBmi() {
		return bmi;
	}
	public void setBmi(Double bmi) {
		this.bmi = bmi;
	}
	public Double getTargetDailyCalorie() {
		return targetDailyCalorie;
	}
	public void setTargetDailyCalorie(Double targetDailyCalorie) {
		this.targetDailyCalorie = targetDailyCalorie;
	}
	public Double getdailyWaterGoalMl() {
		return dailyWaterGoalMl;
	}
	public void setdailyWaterGoalMl(Double dailyWaterGoalMl) {
		this.dailyWaterGoalMl = dailyWaterGoalMl;
	}
	public Double getTargetWeightKg() {
		return targetWeightKg;
	}
	public void setTargetWeightKg(Double targetWeightKg) {
		this.targetWeightKg = targetWeightKg;
	}
	
	
	
	public Double getDailyGoalWorkoutTarget() {
		return dailyGoalWorkoutTarget;
	}


	public void setDailyGoalWorkoutTarget(Double dailyGoalWorkoutTarget) {
		this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
	}


	public Integer getHeartRate() {
		return heartRate;
	}
	public void setHeartRate(Integer heartRate) {
		this.heartRate = heartRate;
	}
	public Gender getGender() {
		return Gender;
	}
	public void setGender(Gender gender) {
		Gender = gender;
	}
	public Goal getGoal() {
		return goal;
	}
	public void setGoal(Goal goal) {
		this.goal = goal;
	}
	public ActivityLevel getActivityLevel() {
		return activityLevel;
	}
	public void setActivityLevel(ActivityLevel activityLevel) {
		this.activityLevel = activityLevel;
	}
	public List<ExerciseType> getExerciseTypes() {
		return exerciseTypes;
	}
	public void setExerciseTypes(List<ExerciseType> exerciseTypes) {
		this.exerciseTypes = exerciseTypes;
	}
	public List<DietaryPreference> getDietaryPreferences() {
		return dietaryPreferences;
	}
	public void setDietaryPreferences(List<DietaryPreference> dietaryPreferences) {
		this.dietaryPreferences = dietaryPreferences;
	}
	public List<HealthCondition> getHealthConditions() {
		return healthConditions;
	}
	public void setHealthConditions(List<HealthCondition> healthConditions) {
		this.healthConditions = healthConditions;
	}
	public Boolean getIsOnboardingComplete() {
		return isOnboardingComplete;
	}
	public void setIsOnboardingComplete(Boolean isOnboardingComplete) {
		this.isOnboardingComplete = isOnboardingComplete;
	}


	@Override
	public String toString() {
		return "UserProfileDataDTO [age=" + age + ", currentHeightCm=" + currentHeightCm + ", heightUnit=" + heightUnit
				+ ", currentWeightKg=" + currentWeightKg + ", weightUnit=" + weightUnit + ", bmi=" + bmi
				+ ", targetDailyCalorie=" + targetDailyCalorie + ", targetDailyWalk=" + targetDailyWalk
				+ ", dailyWaterGoalMl=" + dailyWaterGoalMl + ", targetWeightKg=" + targetWeightKg
				+ ", dailyGoalWorkoutTarget=" + dailyGoalWorkoutTarget + ", heartRate=" + heartRate + ", Gender="
				+ Gender + ", goal=" + goal + ", activityLevel=" + activityLevel + ", exerciseTypes=" + exerciseTypes
				+ ", dietaryPreferences=" + dietaryPreferences + ", healthConditions=" + healthConditions
				+ ", isOnboardingComplete=" + isOnboardingComplete + "]";
	}


	


}
