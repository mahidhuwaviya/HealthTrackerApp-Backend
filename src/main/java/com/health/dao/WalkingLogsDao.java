package com.health.dao;


import com.health.dto.WalkingEntryRequestDTO;

public interface WalkingLogsDao {
	public Boolean syncSteps(String email, WalkingEntryRequestDTO request) throws Exception;
}
