package com.health.dao;

import com.health.dto.WaterLogRequestDTO;

public interface WaterLogsDao {
	public Boolean addWater(String email, WaterLogRequestDTO requestData) throws Exception;
	public Boolean deleteWater(String email, WaterLogRequestDTO requestDTO) throws Exception; 
}
