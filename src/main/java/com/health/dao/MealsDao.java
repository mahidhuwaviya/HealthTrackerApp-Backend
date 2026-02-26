package com.health.dao;

import java.util.Map;

import com.health.dto.MealRequestDTO;


public interface MealsDao {

	public Boolean MealLogging(String userEmail, MealRequestDTO request) throws Exception;
	public Boolean MealLoggingDelete(String userEmail, MealRequestDTO request) throws Exception;

//	public Map<String, Object> getMealHistory(String email,String period, String startDate, String endDate) throws Exception;
}
