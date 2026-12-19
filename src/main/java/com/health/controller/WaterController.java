package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.WaterLogsDaoImpl;
import com.health.dto.WaterLogRequestDTO;

@RestController
@RequestMapping("/api/water")
public class WaterController {
	@Autowired
	private WaterLogsDaoImpl daoImpl;

	@PostMapping("/waterLog")
	public ResponseEntity<?> waterLog(@RequestBody WaterLogRequestDTO waterLogRequestDTO,Principal principal){
		try {
			Boolean isWaterLogged= daoImpl.addWater(principal.getName(), waterLogRequestDTO);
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
	
	@DeleteMapping("/deleteParticularEntry")
	public ResponseEntity<?> waterLogDelete(@RequestBody WaterLogRequestDTO waterLogRequestDTO,Principal principal){
		try {
			Boolean isWaterLogged= daoImpl.deleteWater(principal.getName(), waterLogRequestDTO);
			if(isWaterLogged) {
				return ResponseEntity.ok("deleted data");
			}
			return ResponseEntity.badRequest().body("nope");

			
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			e.printStackTrace();
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());		}
	}
}
