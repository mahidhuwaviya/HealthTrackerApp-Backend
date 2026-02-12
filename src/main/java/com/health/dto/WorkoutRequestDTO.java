package com.health.dto;

import java.util.List;

import com.health.pojo.enums.WorkoutType;

public class WorkoutRequestDTO {
	private WorkoutType type; // The Enum (STRENGTH, CARDIO, etc.)
    private List<ExerciseEntryRequestDTO> exercises;
    private String date; // LocalDate format
	public WorkoutType getType() {
		return type;
	}
	public void setType(WorkoutType type) {
		this.type = type;
	}
	public List<ExerciseEntryRequestDTO> getExercises() {
		return exercises;
	}
	public void setExercises(List<ExerciseEntryRequestDTO> exercises) {
		this.exercises = exercises;
	}
	public String getDate() {
		return date;
	}
	public void setDate(String date) {
		this.date = date;
	}

    
    

}
