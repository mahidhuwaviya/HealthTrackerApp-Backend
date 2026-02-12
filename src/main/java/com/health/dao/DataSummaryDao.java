package com.health.dao;

import com.health.dto.DashboardDTO;

public interface DataSummaryDao {

	public DashboardDTO getTodaysSummary(String email) throws Exception ;
	
}
