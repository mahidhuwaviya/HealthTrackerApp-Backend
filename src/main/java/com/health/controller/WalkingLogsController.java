package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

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
			System.out.println("-----------------");
			Boolean isWaterLogged=walkingLogsDaoImpl.syncSteps(principal.getName(), steps);
			if(isWaterLogged) {
				return ResponseEntity.ok("logged data");
			}
			return ResponseEntity.badRequest().body("nope");

			
		} catch (Exception e) {
			e.printStackTrace();
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());		}
	}

}
