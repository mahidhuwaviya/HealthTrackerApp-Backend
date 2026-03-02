package com.health.dao;

import java.util.Map;

import com.health.dto.MealRequestDTO;
import com.health.pojo.MealEntry;


public interface MealsDao {

	public Boolean MealLogging(String userEmail, MealRequestDTO request) throws Exception;
	public Boolean MealLoggingDelete(String userEmail, MealEntry request) throws Exception;

//	public Map<String, Object> getMealHistory(String email,String period, String startDate, String endDate) throws Exception;
}
