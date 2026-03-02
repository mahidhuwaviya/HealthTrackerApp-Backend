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
        // Fetch from the lookup table we created
        return workoutCategoryRepo.findByType(type)
            .map(WorkoutCategory::getMetValue)
            .orElse(0.0); // Fallback to a default if not found
    }
	@Override
	@Transactional
	public Boolean addWorkout(String email, WorkoutRequestDTO sessionRequest) throws Exception {
		LocalDate startTime= LocalDate.parse(sessionRequest.getDate());

	        UserProfileData profile = userProfileDataRepo.findByUser_UserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Profile not found"));

	        WorkoutSession workoutSession= workoutSessionRepo.findByUserProfile_User_UserEmailAndLogDate(email,startTime)
	        		.orElseGet(()->{
	        			UserProfileData userProfile = userProfileDataRepo.findByUser_UserEmail(email)
	        		            .orElseThrow(() -> new RuntimeException("Profile not found"));
	        			return new WorkoutSession(startTime,profile);
	        		});
	        
	        

	        Double metValue = getMetValue(sessionRequest.getType());
	        Double weight = profile.getCurrentWeightKg();
	        
	        if (sessionRequest.getExercises() != null) {
	            for ( ExerciseEntryRequestDTO exercise : sessionRequest.getExercises()) {
	                ExerciseEntry exerciseEntry= new ExerciseEntry();
	                exerciseEntry.setExerciseName(exercise.getExerciseName());
	                exerciseEntry.setReps(exercise.getReps());
	                exerciseEntry.setSets(exercise.getSets());
	                exerciseEntry.setWeightKg(exercise.getWeightKg());
	                exerciseEntry.setDurationMinutes(exercise.getDurationMinutes());
	                exerciseEntry.setGifUrl(exercise.getGifUrl());
	                exerciseEntry.setWorkoutType(exercise.getType());
	                Double calories = metValue * weight * (exercise.getDurationMinutes() / 60.0);
	                exerciseEntry.setCaloriesBurned(calories)	 ;
	                workoutSession.addExercise(exerciseEntry);
	            }
	            
	        }
	        workoutSession.calculateTotalBurnedAndHrsWorkoutToday();
	        workoutSessionRepo.save(workoutSession);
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
