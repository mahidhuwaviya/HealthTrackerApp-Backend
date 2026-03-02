package com.health.dto;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.health.pojo.WorkoutSession;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

public class ExerciseResponseDTO {


   
    private Long id;
    private String workoutType;
    private LocalDateTime logTime;
    private String exerciseName;
    private String gifUrl;// e.g., Squats
    private Integer sets;
    private Integer reps;
    private Double weightKg;
    private Integer durationMinutes; // e.g., 10 minutes of Bench Press
    private Double caloriesBurned;
    
    
   


	public ExerciseResponseDTO(Long id, String workoutType, LocalDateTime logTime, String exerciseName, String gifUrl,
			Integer sets, Integer reps, Double weightKg, Integer durationMinutes, Double caloriesBurned) {
		super();
		this.id = id;
		this.workoutType = workoutType;
		this.logTime = logTime;
		this.exerciseName = exerciseName;
		this.gifUrl = gifUrl;
		this.sets = sets;
		this.reps = reps;
		this.weightKg = weightKg;
		this.durationMinutes = durationMinutes;
		this.caloriesBurned = caloriesBurned;
	}





	public Long getId() {
		return id;
	}





	public void setId(Long id) {
		this.id = id;
	}





	public String getWorkoutType() {
		return workoutType;
	}





	public void setWorkoutType(String workoutType) {
		this.workoutType = workoutType;
	}





	public LocalDateTime getLogTime() {
		return logTime;
	}





	public void setLogTime(LocalDateTime logTime) {
		this.logTime = logTime;
	}





	public String getExerciseName() {
		return exerciseName;
	}





	public void setExerciseName(String exerciseName) {
		this.exerciseName = exerciseName;
	}





	public String getGifUrl() {
		return gifUrl;
	}





	public void setGifUrl(String gifUrl) {
		this.gifUrl = gifUrl;
	}





	public Integer getSets() {
		return sets;
	}





	public void setSets(Integer sets) {
		this.sets = sets;
	}





	public Integer getReps() {
		return reps;
	}





	public void setReps(Integer reps) {
		this.reps = reps;
	}





	public Double getWeightKg() {
		return weightKg;
	}





	public void setWeightKg(Double weightKg) {
		this.weightKg = weightKg;
	}





	public Integer getDurationMinutes() {
		return durationMinutes;
	}





	public void setDurationMinutes(Integer durationMinutes) {
		this.durationMinutes = durationMinutes;
	}





	public Double getCaloriesBurned() {
		return caloriesBurned;
	}





	public void setCaloriesBurned(Double caloriesBurned) {
		this.caloriesBurned = caloriesBurned;
	}





	@Override
	public String toString() {
		return "ExerciseEntry [id=" + id + ", exerciseName=" + exerciseName + ", sets=" + sets + ", reps=" + reps
				+ ", weightKg=" + weightKg + ", workoutSession=" + "hehe" + "]";
	}
    
    
    
}

