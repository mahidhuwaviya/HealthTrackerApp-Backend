package com.health.pojo;

import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;

@Entity
// Postgres doesn't index foreign keys by itself; session totals look up by this.
@Table(indexes = @Index(name = "idx_exercise_entry_session", columnList = "session_id"))
public class ExerciseEntry {
    @Id
    @GeneratedValue
    (strategy = GenerationType.IDENTITY)
    private Long id;
    private String workoutType;
    
    private LocalDateTime logTime;


    private String exerciseName;
    private String gifUrl;// e.g., Squats
    private Integer sets;
    private Integer reps;
    private Double weightKg;
 // New Fields
    private Integer durationMinutes; // e.g., 10 minutes of Bench Press
    private Double caloriesBurned;
    @ManyToOne
    @JoinColumn(name = "session_id")
    @JsonIgnore
    private WorkoutSession workoutSession;
    
    
    public void calculateAndSetCalories(Double metValue, Double userWeightKg) {
        if (this.durationMinutes != null && metValue != null && userWeightKg != null) {
            // Formula: MET * weight * (minutes / 60)
            this.caloriesBurned = metValue * userWeightKg * (this.durationMinutes / 60.0);
            
            // Optional: Round to 2 decimal places
            this.caloriesBurned = Math.round(this.caloriesBurned * 100.0) / 100.0;
        }
    }
	public ExerciseEntry() {
		super();
	}



    public LocalDateTime getLogTime() {
		return logTime;
	}
	@PrePersist
    protected void onCreate() {
        this.logTime = LocalDateTime.now();
    }


	
	
	
	
	public ExerciseEntry(String workoutType, String exerciseName, String gifUrl, Integer sets,
			Integer reps, Double weightKg, Integer durationMinutes, Double caloriesBurned,
			WorkoutSession workoutSession) {
		super();
		this.workoutType = workoutType;
		this.exerciseName = exerciseName;
		this.gifUrl = gifUrl;
		this.sets = sets;
		this.reps = reps;
		this.weightKg = weightKg;
		this.durationMinutes = durationMinutes;
		this.caloriesBurned = caloriesBurned;
		this.workoutSession = workoutSession;
	}
	
	
	

	public String getWorkoutType() {
		return workoutType;
	}
	public void setWorkoutType(String workoutType) {
		this.workoutType = workoutType;
	}
	public String getGifUrl() {
		return gifUrl;
	}
	public void setGifUrl(String gifUrl) {
		this.gifUrl = gifUrl;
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
	public Long getId() {
		return id;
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




	public WorkoutSession getWorkoutSession() {
		return workoutSession;
	}




	public void setWorkoutSession(WorkoutSession workoutSession) {
		this.workoutSession = workoutSession;
	}




	@Override
	public String toString() {
		return "ExerciseEntry [id=" + id + ", exerciseName=" + exerciseName + ", sets=" + sets + ", reps=" + reps
				+ ", weightKg=" + weightKg + ", workoutSession=" + "hehe" + "]";
	}
    
    
    
}
