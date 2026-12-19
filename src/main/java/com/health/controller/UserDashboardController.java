package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.DataSummaryDaoImpl;
import com.health.dto.DashboardDTO;
import com.health.dto.ParticularTimeRequestDTO;
import com.health.dto.ParticularTimeResponseDTO;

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
			return ResponseEntity.ok(data);
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}
	
	@PostMapping("/summary/getParticularSummary")
	public ResponseEntity<?> getParticularSummary(Principal principal,@RequestBody ParticularTimeRequestDTO req)  {
		try {
			
			ParticularTimeResponseDTO data=dataSummaryDaoImpl.getParticularTimeSummary(principal.getName(), req);
			return ResponseEntity.ok(data);
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(e.getMessage());
		}
	}

}
