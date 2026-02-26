package com.health.dao;

import com.health.dto.DashboardDTO;
import com.health.dto.ParticularTimeResponseDTO;
import com.health.dto.ParticularTimeRequestDTO;

public interface DataSummaryDao {

	public DashboardDTO getTodaysSummary(String email) throws Exception ;
	public ParticularTimeResponseDTO getParticularTimeSummary(String email, ParticularTimeRequestDTO req) throws Exception ;

}
