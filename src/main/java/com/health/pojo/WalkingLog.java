package com.health.pojo;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;

@Entity
public class WalkingLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate logDate;

    private Integer steps = 0;
    private Double distanceKm = 0.0;
    private Double caloriesBurned = 0.0;
    private Integer dailyStepGoal=1000;

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private UserProfileData userProfile;

    // Helper method to auto-calculate distance and calories based on steps
    public void updateSteps(Integer newSteps) {
        this.steps = newSteps;
        // Average stride length: 0.762 meters
        this.distanceKm = (newSteps * 0.762) / 1000;
        // Average burn: 0.04 calories per step
        this.caloriesBurned = newSteps * 0.04;
    }

	public WalkingLog() {
		super();
		// TODO Auto-generated constructor stub
	}

	

	public Integer getDailyStepGoal() {
		return dailyStepGoal;
	}

	public void setDailyStepGoal(Integer dailyStepGoal) {
		this.dailyStepGoal = dailyStepGoal;
	}

	public WalkingLog(LocalDate logDate, Integer steps, Double distanceKm, Double caloriesBurned, Integer dailyStepGoal,
			UserProfileData userProfile) {
		super();
		this.logDate = logDate;
		this.steps = steps;
		this.distanceKm = distanceKm;
		this.caloriesBurned = caloriesBurned;
		this.dailyStepGoal = dailyStepGoal;
		this.userProfile = userProfile;
	}

	public Long getId() {
		return id;
	}


	public LocalDate getLogDate() {
		return logDate;
	}

	public void setLogDate(LocalDate logDate) {
		this.logDate = logDate;
	}

	public Integer getSteps() {
		return steps;
	}

	public void setSteps(Integer steps) {
		this.steps = steps;
	}

	public Double getDistanceKm() {
		return distanceKm;
	}

	public void setDistanceKm(Double distanceKm) {
		this.distanceKm = distanceKm;
	}

	public Double getCaloriesBurned() {
		return caloriesBurned;
	}

	public void setCaloriesBurned(Double caloriesBurned) {
		this.caloriesBurned = caloriesBurned;
	}

	public UserProfileData getUserProfile() {
		return userProfile;
	}

	public void setUserProfile(UserProfileData userProfile) {
		this.userProfile = userProfile;
	}

	@Override
	public String toString() {
		return "WalkingLog [id=" + id + ", logDate=" + logDate + ", steps=" + steps + ", distanceKm=" + distanceKm
				+ ", caloriesBurned=" + caloriesBurned + ", userProfile=" + "user" + "]";
	}
    
    
}
