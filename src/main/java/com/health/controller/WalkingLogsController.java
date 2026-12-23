package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.util.DayRowRetry;
import com.health.daoImpl.WalkingLogsDaoImpl;
import com.health.dto.WalkingEntryRequestDTO;

@RestController
@RequestMapping("/api/walking")
public class WalkingLogsController {
	
	
	@Autowired
    private WalkingLogsDaoImpl walkingLogsDaoImpl;

    @PostMapping("/sync")
    public ResponseEntity<?> syncWalkingData(@RequestBody WalkingEntryRequestDTO steps,Principal principal) {
    	try {
			Boolean isWaterLogged=DayRowRetry.retryOnceIfDayCreatedConcurrently(
					() -> walkingLogsDaoImpl.syncSteps(principal.getName(), steps));
			if(isWaterLogged) {
				return ResponseEntity.ok("logged data");
			}
			return ResponseEntity.badRequest().body("nope");

			
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			e.printStackTrace();
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());		}
	}

}
