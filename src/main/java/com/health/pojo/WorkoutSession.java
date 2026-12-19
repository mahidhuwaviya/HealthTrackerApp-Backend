package com.health.pojo;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

@Entity
// One row per user per day (see db/README.md).
@Table(uniqueConstraints = @UniqueConstraint(name = "uk_workout_session_profile_day", columnNames = {"profile_id", "log_date"}))
public class WorkoutSession {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @Column(nullable = false)
    private LocalDate logDate; 
//    private LocalDate startTime;
    private Double totalCaloriesBurned; // You can manually enter this or calculate it
    private Double totalHrsWorkoutToday;
    private Double totalMinsWorkoutToday;
    @ManyToOne
    @JoinColumn(name = "profile_id")
    private UserProfileData userProfile;

    @OneToMany(mappedBy = "workoutSession", cascade = CascadeType.ALL, fetch = FetchType.EAGER,orphanRemoval = true)
    @JsonIgnore
    private List<ExerciseEntry> exercises = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        // Keep the requested day; only fall back to the server date if none was set.
        if (this.logDate == null) {
            this.logDate = LocalDate.now();
        }
    }
    
    

    
	public WorkoutSession() {
		super();
	}





	public WorkoutSession(LocalDate startTime, UserProfileData userProfile) {
		super();
		this.logDate = startTime;
		this.userProfile = userProfile;
	}




	public WorkoutSession(LocalDate startTime, Double totalCaloriesBurned, Double totalHrsWorkoutToday,
			Double totalMinsWorkoutToday, UserProfileData userProfile, List<ExerciseEntry> exercises) {
		super();
		this.logDate = startTime;
		this.totalCaloriesBurned = totalCaloriesBurned;
		this.totalHrsWorkoutToday = totalHrsWorkoutToday;
		this.totalMinsWorkoutToday = totalMinsWorkoutToday;
		this.userProfile = userProfile;
		this.exercises = exercises;
	}




	public Double getTotalMinsWorkoutToday() {
		return totalMinsWorkoutToday;
	}




	public void setTotalMinsWorkoutToday(Double totalMinsWorkoutToday) {
		this.totalMinsWorkoutToday = totalMinsWorkoutToday;
	}


	public void calculateTotalBurnedAndHrsWorkoutToday() {
	    // 1. Calculate Total Calories Burned
	    this.totalCaloriesBurned = this.exercises.stream()
	        .filter(ex -> ex.getCaloriesBurned() != null)
	        .mapToDouble(ExerciseEntry::getCaloriesBurned)
	        .sum();

	    // 2. Sum up total minutes from all exercises
	    double totalMinutes = this.exercises.stream()
	        .filter(ex -> ex.getDurationMinutes() != null)
	        .mapToDouble(ExerciseEntry::getDurationMinutes)
	        .sum();

	    // 3. Set Total Mins (The raw sum, e.g., 90.0)
	    this.totalMinsWorkoutToday = totalMinutes;

	    // 4. Calculate Hours (e.g., 90.0 mins -> 1.5 hours)
	    // Using 60.0 ensures double division
	    this.totalHrsWorkoutToday = totalMinutes / 60.0;
	    
	    // Optional: If you want 'totalHrs' to be a whole number (1) 
	    // and 'totalMins' to be the remainder (30), let me know!
	}

	
	public Double getTotalHrsWorkoutToday() {
		return totalHrsWorkoutToday;
	}




	public void setTotalHrsWorkoutToday(Double totalHrsWorkoutToday) {
		this.totalHrsWorkoutToday = totalHrsWorkoutToday;
	}




	public LocalDate getLogDate() {
		return logDate;
	}




	public void addExercise(ExerciseEntry entry) {
	    this.exercises.add(entry);
	    entry.setWorkoutSession(this); // Very important for JPA to save the foreign key!
	}


	public Long getId() {
		return id;
	}



	



	public Double getTotalCaloriesBurned() {
		return totalCaloriesBurned;
	}



	public void setTotalCaloriesBurned(Double totalCaloriesBurned) {
		this.totalCaloriesBurned = totalCaloriesBurned;
	}



	public UserProfileData getUserProfile() {
		return userProfile;
	}



	public void setUserProfile(UserProfileData userProfile) {
		this.userProfile = userProfile;
	}



	public List<ExerciseEntry> getExercises() {
		return exercises;
	}



	public void setExercises(List<ExerciseEntry> exercises) {
		this.exercises = exercises;
	}



	@Override
	public String toString() {
		return "WorkoutSession [id=" + id + ", logDate=" + logDate + ", totalCaloriesBurned=" + totalCaloriesBurned
				+ ", userProfile=" + "user" + ", exercises=" + exercises + "]";
	}
    
    
    
}
