package com.health.pojo;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.health.pojo.enums.Gender;
import com.health.pojo.enums.ActivityLevel;
import com.health.pojo.enums.DietaryPreference;
import com.health.pojo.enums.ExerciseType;
import com.health.pojo.enums.Goal;
import com.health.pojo.enums.HealthCondition;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.OrderColumn;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;










@Entity
public class UserProfileData {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long userProfileDataId;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true, nullable = false)
    private UserInfo user;

    // IMPORTANT: Frontend must send 'age' or this will fail (nullable = false)
    @Column(nullable = false)
    private Integer age;

    @JsonProperty("height")
    @Column(nullable = false)
    private Double currentHeightCm;

    @JsonProperty("heightUnit")
    private String heightUnit;

    @JsonProperty("weight")
    @Column(nullable = false)
    private Double currentWeightKg;

    @JsonProperty("weightUnit")
    private String weightUnit;

    @Column(nullable = false)
    private Double bmi;

  
    
    @Enumerated(EnumType.STRING)
    private Gender Gender;
    

	@JsonProperty("dailyCalorieTarget")
	@Column(nullable = false)
	private Double targetDailyCalorie;
	
	@Column(nullable = false)
	private Double dailyWaterGoalMl = 2000.0;
	
	@Column(nullable = false)
	private Double targetWeightKg;
	
	@Column(nullable = false)
	private Double dailyGoalWorkoutTarget;
	
	@Column(nullable = false)
	private Integer targetDailyWalk;
    
	private Integer heartRate;
    
    @JsonProperty("mainGoal")
    @Enumerated(EnumType.STRING)
    private Goal goal;

    @Enumerated(EnumType.STRING)
    private ActivityLevel activityLevel;

    @JsonIgnore
    @JsonProperty("workoutEnv")
    @ElementCollection(targetClass = ExerciseType.class,fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @OrderColumn(name = "list_index")
    private List<ExerciseType> exerciseTypes;
    
    @JsonIgnore
    @JsonProperty("dietary")
    @ElementCollection(targetClass = DietaryPreference.class,fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @OrderColumn(name = "list_index")
    private List<DietaryPreference> dietaryPreferences;

    
 
    @JsonIgnore
    @JsonProperty("conditions")
    @ElementCollection(targetClass = HealthCondition.class,fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @OrderColumn(name = "list_index")
    private List<HealthCondition> healthConditions;

    @Column(nullable = false)
    private Boolean isOnboardingComplete = false;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<DailyMealLogs> mealLogs;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WorkoutSession> workoutSessions;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WalkingLog> walkingLogs;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WaterLogs> waterLogs;

    @OneToMany(mappedBy = "userProfile", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<WeightEntry> weightEntries;
    
    // Unified Lifecycle Hook
    @PrePersist
    @PreUpdate
    public void processHealthData() {
        // 1. Normalize Weight to KG
        if ("lbs".equalsIgnoreCase(this.weightUnit) && currentWeightKg != null) {
            this.currentWeightKg = this.currentWeightKg * 0.453592;
            this.weightUnit = "kg"; 
        }

        // 2. Normalize Height to CM
        if ("in".equalsIgnoreCase(this.heightUnit) && currentHeightCm != null) {
            this.currentHeightCm = this.currentHeightCm * 2.54;
            this.heightUnit = "cm";
        }

        // 3. Calculate BMI
        if (currentHeightCm != null && currentHeightCm > 0 && currentWeightKg != null) {
            double heightInMeters = currentHeightCm / 100.0;
            this.bmi = currentWeightKg / (heightInMeters * heightInMeters);
        } else {
            this.bmi = 0.0;
        }
    }
    
    

	public UserProfileData() {
		super();
		// TODO Auto-generated constructor stub
	}



	







	

   

public UserProfileData(UserInfo user, Integer age, Double currentHeightCm, String heightUnit,
			Double currentWeightKg, String weightUnit, Double bmi, Gender gender,
			Double targetDailyCalorie, Double dailyWaterGoalMl, Double targetWeightKg, Double dailyGoalWorkoutTarget,
			Integer targetDailyWalk, Integer heartRate, Goal goal, ActivityLevel activityLevel,
			List<ExerciseType> exerciseTypes, List<DietaryPreference> dietaryPreferences,
			List<HealthCondition> healthConditions, Boolean isOnboardingComplete) {
		super();
		this.user = user;
		this.age = age;
		this.currentHeightCm = currentHeightCm;
		this.heightUnit = heightUnit;
		this.currentWeightKg = currentWeightKg;
		this.weightUnit = weightUnit;
		this.bmi = bmi;
		Gender = gender;
		this.targetDailyCalorie = targetDailyCalorie;
		this.dailyWaterGoalMl = dailyWaterGoalMl;
		this.targetWeightKg = targetWeightKg;
		this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
		this.targetDailyWalk = targetDailyWalk;
		this.heartRate = heartRate;
		this.goal = goal;
		this.activityLevel = activityLevel;
		this.exerciseTypes = exerciseTypes;
		this.dietaryPreferences = dietaryPreferences;
		this.healthConditions = healthConditions;
		this.isOnboardingComplete = isOnboardingComplete;
	}



//
//	public UserProfileData(UserInfo user, Integer age, Double currentHeightCm, String heightUnit,
//			Double currentWeightKg, String weightUnit, Double bmi, com.health.pojo.enums.Gender gender,
//			Double targetDailyCalorie, Double dailyWaterGoalMl, Double targetWeightKg, Double dailyGoalWorkoutTarget,
//			Integer heartRate, Goal goal, ActivityLevel activityLevel, List<ExerciseType> exerciseTypes,
//			List<DietaryPreference> dietaryPreferences, List<HealthCondition> healthConditions,
//			Boolean isOnboardingComplete) {
//		super();
//		this.user = user;
//		this.age = age;
//		this.currentHeightCm = currentHeightCm;
//		this.heightUnit = heightUnit;
//		this.currentWeightKg = currentWeightKg;
//		this.weightUnit = weightUnit;
//		this.bmi = bmi;
//		Gender = gender;
//		this.targetDailyCalorie = targetDailyCalorie;
//		this.dailyWaterGoalMl = dailyWaterGoalMl;
//		this.targetWeightKg = targetWeightKg;
//		this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
//		this.heartRate = heartRate;
//		this.goal = goal;
//		this.activityLevel = activityLevel;
//		this.exerciseTypes = exerciseTypes;
//		this.dietaryPreferences = dietaryPreferences;
//		this.healthConditions = healthConditions;
//		this.isOnboardingComplete = isOnboardingComplete;
//	}



        

	public Double getDailyGoalWorkoutTarget() {
		return dailyGoalWorkoutTarget;
	}



	public Integer getTargetDailyWalk() {
		return targetDailyWalk;
	}



	public void setTargetDailyWalk(Integer targetDailyWalk) {
		this.targetDailyWalk = targetDailyWalk;
	}



	public void setDailyGoalWorkoutTarget(Double dailyGoalWorkoutTarget) {
		this.dailyGoalWorkoutTarget = dailyGoalWorkoutTarget;
	}



	public Double getTargetDailyCalorie() {
		return targetDailyCalorie;
	}



	public void setTargetDailyCalorie(Double targetDailyCalorie) {
		this.targetDailyCalorie = targetDailyCalorie;
	}
	
	
	
	public Gender getGender() {
		return Gender;
	}
	
	
	
	public void setGender(Gender gender) {
		Gender = gender;
	}
	
	public Long getUserProfileDataId() {
		return userProfileDataId;
	}


	public UserInfo getUser() {
		return user;
	}

	public void setUser(UserInfo user) {
		this.user = user;
	}

	public Integer getAge() {
		return age;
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

	public Double getTargetWeightKg() {
		return targetWeightKg;
	}

	public void setTargetWeightKg(Double targetWeightKg) {
		this.targetWeightKg = targetWeightKg;
	}

	public Double getDailyWaterGoalMl() {
		return dailyWaterGoalMl;
	}

	public void setDailyWaterGoalMl(Double dailyWaterGoalMl) {
		this.dailyWaterGoalMl = dailyWaterGoalMl;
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

	public Integer getHeartRate() {
		return heartRate;
	}

	public void setHeartRate(Integer heartRate) {
		this.heartRate = heartRate;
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
		return "UserProfileData [userProfileDataId=" + userProfileDataId + ", user=" + user + ", age=" + age
				+ ", currentHeightCm=" + currentHeightCm + ", heightUnit=" + heightUnit + ", currentWeightKg="
				+ currentWeightKg + ", weightUnit=" + weightUnit + ", bmi=" + bmi + ", Gender=" + Gender
				+ ", targetDailyCalorie=" + targetDailyCalorie + ", dailyWaterGoalMl=" + dailyWaterGoalMl
				+ ", targetWeightKg=" + targetWeightKg + ", dailyGoalWorkoutTarget=" + dailyGoalWorkoutTarget
				+ ", heartRate=" + heartRate + ", goal=" + goal + ", activityLevel=" + activityLevel
				+ ", exerciseTypes=" + exerciseTypes + ", dietaryPreferences=" + dietaryPreferences
				+ ", healthConditions=" + healthConditions + ", isOnboardingComplete=" + isOnboardingComplete + "]";
	}






    

  }