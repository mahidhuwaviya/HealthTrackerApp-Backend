package com.health.daoImpl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.health.dao.WorkoutSessionDao;
import com.health.dto.ExerciseEntryRequestDTO;
import com.health.dto.WorkoutRequestDTO;
import com.health.pojo.ExerciseEntry;
import com.health.pojo.UserProfileData;
import com.health.pojo.WorkoutCategory;
import com.health.pojo.WorkoutSession;
import com.health.pojo.enums.WorkoutType;
import com.health.repo.ExerciseEntryRepo;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WorkoutCategoryRepo;
import com.health.repo.WorkoutSessionRepo;
import com.health.util.UserClock;

import jakarta.transaction.Transactional;

@Service
public class WorkoutSessionDaoImpl implements WorkoutSessionDao {
	
	@Autowired
	private UserProfileDataRepo userProfileDataRepo;
	
	@Autowired
	private WorkoutSessionRepo workoutSessionRepo;
	
	@Autowired
	private WorkoutCategoryRepo workoutCategoryRepo;
	
	@Autowired
	private ExerciseEntryRepo entryRepo;

	public Double getMetValue(WorkoutType type) {
		if (type == null) {
			return 0.0;
		}
        // An admin-edited lookup row wins; otherwise use the value built into the enum.
        // (The table is never seeded, so without the fallback every workout burned 0 kcal.)
        return workoutCategoryRepo.findByType(type)
            .map(WorkoutCategory::getMetValue)
            .orElse(type.getMetValue());
    }
	@Override
	@Transactional
	public Boolean addWorkout(String email, WorkoutRequestDTO sessionRequest) throws Exception {
		LocalDate startTime= UserClock.loggableDate(sessionRequest.getDate());

	        UserProfileData profile = userProfileDataRepo.findByUser_UserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Profile not found"));

	        WorkoutSession workoutSession= workoutSessionRepo.findFirstByUserProfile_User_UserEmailAndLogDateOrderByIdAsc(email,startTime)
	        		.orElseGet(() -> new WorkoutSession(startTime,profile));
	        
	        

	        Double metValue = getMetValue(sessionRequest.getType());
	        double weight = profile.getCurrentWeightKg() == null ? 0.0 : profile.getCurrentWeightKg();

	        if (sessionRequest.getExercises() != null) {
	            for ( ExerciseEntryRequestDTO exercise : sessionRequest.getExercises()) {
	            	Integer mins = exercise.getDurationMinutes();
	            	if (mins != null && (mins < 0 || mins > 24 * 60)) {
	            		throw new IllegalArgumentException("Duration must be between 0 and 1440 minutes");
	            	}
	            	if ((exercise.getSets() != null && exercise.getSets() < 0)
	            			|| (exercise.getReps() != null && exercise.getReps() < 0)
	            			|| (exercise.getWeightKg() != null && exercise.getWeightKg() < 0)) {
	            		throw new IllegalArgumentException("Sets, reps and weight cannot be negative");
	            	}
	                ExerciseEntry exerciseEntry= new ExerciseEntry();
	                exerciseEntry.setExerciseName(exercise.getExerciseName());
	                exerciseEntry.setReps(exercise.getReps());
	                exerciseEntry.setSets(exercise.getSets());
	                exerciseEntry.setWeightKg(exercise.getWeightKg());
	                exerciseEntry.setDurationMinutes(exercise.getDurationMinutes());
	                exerciseEntry.setGifUrl(exercise.getGifUrl());
	                exerciseEntry.setWorkoutType(exercise.getType());
	                // Sets/reps-only entries have no duration: count them as 0 minutes.
	                double calories = metValue * weight * ((mins == null ? 0 : mins) / 60.0);
	                calories = Math.round(calories * 100.0) / 100.0;
	                exerciseEntry.setCaloriesBurned(calories)	 ;
	                workoutSession.addExercise(exerciseEntry);
	            }
	            
	        }
	        workoutSession.calculateTotalBurnedAndHrsWorkoutToday();
	        workoutSessionRepo.saveAndFlush(workoutSession);
	        return true;

	        // 3. Save the session (CascadeType.ALL handles the exercises)
//	        WorkoutSession saved = workoutSessionRepo.save(workoutSession);
//	        return true;
	   
	}
	@Override
	@Transactional
	public Boolean deleteWorkout(String email, ExerciseEntry sessionRequest) throws Exception {
		Long entryId = sessionRequest.getId();
		ExerciseEntry entry = entryRepo.findById(entryId)
	            .orElseThrow(() -> new RuntimeException("Exercise not found"));
		WorkoutSession session = entry.getWorkoutSession();
		if (!session.getUserProfile().getUser().getUserEmail().equals(email)) {
            throw new SecurityException("You are not authorized to delete this workout");
        }
		session.getExercises().remove(entry);
		entry.setWorkoutSession(null);
		
		entryRepo.delete(entry);
		session.calculateTotalBurnedAndHrsWorkoutToday();
		workoutSessionRepo.save(session);
		return true;
	}
	


}
