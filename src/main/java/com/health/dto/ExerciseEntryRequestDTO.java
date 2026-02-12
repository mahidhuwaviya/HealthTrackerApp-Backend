package com.health.dto;

public class ExerciseEntryRequestDTO {
	private String type;
	private String exerciseName;
    private Integer sets;
    private Integer reps;
    private Double weightKg;
    private Integer durationMinutes;
    private String gifUrl;
    private Double ExerciseTime;



	public ExerciseEntryRequestDTO(String type, String exerciseName, Integer sets, Integer reps, Double weightKg,
			Integer durationMinutes, String gifUrl, Double exerciseTime) {
		super();
		this.type = type;
		this.exerciseName = exerciseName;
		this.sets = sets;
		this.reps = reps;
		this.weightKg = weightKg;
		this.durationMinutes = durationMinutes;
		this.gifUrl = gifUrl;
		this.ExerciseTime = exerciseTime;
	}

	public Double getExerciseTime() {
		return ExerciseTime;
	}

	public void setExerciseTime(Double exerciseTime) {
		ExerciseTime = exerciseTime;
	}

	public String getType() {
		return type;
	}

	public void setType(String type) {
		this.type = type;
	}

	public String getGifUrl() {
		return gifUrl;
	}

	public void setGifUrl(String gifUrl) {
		this.gifUrl = gifUrl;
	}

	
	public String getExerciseName() {
		return exerciseName;
	}

	public void setExerciseName(String exerciseName) {
		this.exerciseName = exerciseName;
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
	
}
