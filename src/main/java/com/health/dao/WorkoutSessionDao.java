package com.health.dao;

import com.health.dto.WorkoutRequestDTO;
import com.health.pojo.ExerciseEntry;
import com.health.pojo.WorkoutSession;



public interface WorkoutSessionDao {
	public Boolean addWorkout(String email, WorkoutRequestDTO sessionRequest) throws Exception;
	public Boolean deleteWorkout(String email, ExerciseEntry sessionRequest) throws Exception;

}
