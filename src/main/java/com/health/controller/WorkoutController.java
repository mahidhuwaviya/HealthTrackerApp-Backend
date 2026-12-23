package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.util.DayRowRetry;
import com.health.daoImpl.WorkoutSessionDaoImpl;
import com.health.dto.WorkoutRequestDTO;
import com.health.pojo.ExerciseEntry;
import com.health.services.ExerciseApiServices;


@RestController
@RequestMapping("/api/workouts")
public class WorkoutController {
	
	@Autowired
    private WorkoutSessionDaoImpl workoutSessionDaoImpl ;
	
	@Autowired
	private ExerciseApiServices exerciseApiServices;
	
	@GetMapping("/search")
	public ResponseEntity<?> searchExercise(@RequestParam String name){
		try {
			return ResponseEntity.ok(exerciseApiServices.searchExercises(name));
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			return ResponseEntity.status(500).body("Error fetching exercises: " + e.getMessage());	
			}
	}
	
	
	@PostMapping("/logExercise")
    public ResponseEntity<?> logWorkout(@RequestBody WorkoutRequestDTO session,Principal principal) throws Exception {

		try {
			Boolean workoutSession = DayRowRetry.retryOnceIfDayCreatedConcurrently(
					() -> workoutSessionDaoImpl.addWorkout(principal.getName(),session));
	        return ResponseEntity.ok(workoutSession);
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			e.printStackTrace();
		   return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Exception Occured");

		}
    }
	@DeleteMapping("/deleteParticularEntry")
    public ResponseEntity<?> deleteWorkout(@RequestBody  ExerciseEntry session,Principal principal) throws Exception {
		try {
			workoutSessionDaoImpl.deleteWorkout(principal.getName(),session);
	        return ResponseEntity.ok("deleted");
		} catch (Exception e) {
			if (e instanceof IllegalArgumentException || e instanceof SecurityException) { throw (RuntimeException) e; } // handled by GlobalExceptionHandler (400/403)
			e.printStackTrace();
		   return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Exception Occured");

		}
    }


}
