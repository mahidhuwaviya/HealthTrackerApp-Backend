package com.health.dto;

import java.util.List;

import com.health.pojo.ExerciseEntry;

public class WorkoutResponseDTO {
	private Double CaloriesBurned;
	private Double totalMinsWorkoutToday;
	private Double totalHrsWorkoutToday;
	List<ExerciseEntry> exercises;
	
	
	public WorkoutResponseDTO() {
		super();
	}
	
	




	public WorkoutResponseDTO(Double caloriesBurned, Double totalMinsWorkoutToday, Double totalHrsWorkoutToday,
			List<ExerciseEntry> exercises) {
		super();
		this.CaloriesBurned = caloriesBurned;
		this.totalMinsWorkoutToday = totalMinsWorkoutToday;
		this.totalHrsWorkoutToday = totalHrsWorkoutToday;
		this.exercises = exercises;
	}






	public Double getTotalHrsWorkoutToday() {
		return totalHrsWorkoutToday;
	}






	public void setTotalHrsWorkoutToday(Double totalHrsWorkoutToday) {
		this.totalHrsWorkoutToday = totalHrsWorkoutToday;
	}






	public List<ExerciseEntry> getExercises() {
		return exercises;
	}






	public void setExercises(List<ExerciseEntry> exercises) {
		this.exercises = exercises;
	}






	public Double getTotalMinsWorkoutToday() {
		return totalMinsWorkoutToday;
	}



	public void setTotalMinsWorkoutToday(Double totalMinsWorkoutToday) {
		this.totalMinsWorkoutToday = totalMinsWorkoutToday;
	}



	public Double getCaloriesBurned() {
		return CaloriesBurned;
	}
	public void setCaloriesBurned(Double caloriesBurned) {
		CaloriesBurned = caloriesBurned;
	}
	public List<ExerciseEntry> getExercices() {
		return exercises;
	}
	public void setExercices(List<ExerciseEntry> exercices) {
		this.exercises = exercices;
	}

	@Override
	public String toString() {
		return "WorkoutResponseDTO [CaloriesBurned=" + CaloriesBurned + ", exercises=" + exercises + "]";
	}
	
	
}
