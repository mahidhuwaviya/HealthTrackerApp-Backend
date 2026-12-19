package com.health.pojo;

import java.time.LocalDate;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
// One row per user per day (see db/README.md).
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_walking_log_profile_day", columnNames = {"profile_id", "log_date"}))
public class WalkingLog {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private LocalDate logDate;
    private Integer steps = 0;
    private Double distanceKm = 0.0;
    private Double caloriesBurned = 0.0;
//    private Integer dailyStepGoal=10000;

    @ManyToOne
    @JoinColumn(name = "profile_id", nullable = false)
    @JsonIgnore
    private UserProfileData user;

    // Helper method to auto-calculate distance and calories based on steps
    public void updateSteps(Integer newSteps) {
        if (newSteps == null || newSteps < 0) {
            throw new IllegalArgumentException("Steps must be zero or more");
        }
        if (newSteps > 200_000) {
            throw new IllegalArgumentException("Steps must be at most 200000 per day");
        }
        this.steps = newSteps;
        // Average stride length: 0.762 meters
        this.distanceKm = (newSteps * 0.762) / 1000;
        // Average burn: 0.04 calories per step
        this.caloriesBurned = newSteps * 0.04;
    }

	public WalkingLog() {
		super();
	}

	

	

	public WalkingLog(LocalDate logDate, Integer steps, Double distanceKm, Double caloriesBurned,
			UserProfileData userProfile) {
		super();
		this.logDate = logDate;
		this.steps = steps;
		this.distanceKm = distanceKm;
		this.caloriesBurned = caloriesBurned;
//		this.dailyStepGoal = dailyStepGoal;
		this.user = userProfile;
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

	// The field is ignored, but Jackson also sees this getter as a "userProfile" property;
	// without this it serialised the whole profile, user and password hash.
	@JsonIgnore
	public UserProfileData getUserProfile() {
		return user;
	}

	public void setUserProfile(UserProfileData userProfile) {
		this.user = userProfile;
	}

	@Override
	public String toString() {
		return "WalkingLog [id=" + id + ", logDate=" + logDate + ", steps=" + steps + ", distanceKm=" + distanceKm
				+ ", caloriesBurned=" + caloriesBurned + ", userProfile=" + "user" + "]";
	}
    
    
}
