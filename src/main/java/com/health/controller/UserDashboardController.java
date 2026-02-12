package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.DataSummaryDaoImpl;
import com.health.dto.DashboardDTO;

@RestController
@RequestMapping("/api/dashboard")
public class UserDashboardController {
	
	@Autowired
	private DataSummaryDaoImpl dataSummaryDaoImpl;
	
	@Transactional(readOnly = true)
	@GetMapping("/summary/today")
	public ResponseEntity<?> getTodaysSummary(Principal principal)  {
		try {
			DashboardDTO data=dataSummaryDaoImpl.getTodaysSummary(principal.getName());
		    System.out.println(data+"here is the dahboard data");
			return ResponseEntity.ok(data);
		} catch (Exception e) {
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}
	

}
