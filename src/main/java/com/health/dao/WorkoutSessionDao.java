package com.health.dao;

import com.health.dto.WorkoutRequestDTO;
import com.health.pojo.WorkoutSession;



public interface WorkoutSessionDao {
	public WorkoutSession addWorkout(String email, WorkoutRequestDTO sessionRequest) throws Exception;

}
