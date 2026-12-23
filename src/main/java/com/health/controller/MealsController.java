package com.health.controller;


import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.health.util.DayRowRetry;
import com.health.daoImpl.MealsDaoImpl;
import com.health.dto.MealRequestDTO;
import com.health.pojo.MealEntry;
import com.health.services.FoodApiService;



@RestController
@RequestMapping("/api/meal")
public class MealsController {

	@Autowired
	private FoodApiService foodApiService;
	
	@Autowired
	private MealsDaoImpl mealsDaoImpl;

    
    @GetMapping("/search")
    public ResponseEntity<?> getSuggestions(@RequestParam String query){
		try {
			return ResponseEntity.ok(foodApiService.searchFood(query));
		} catch (Exception e) {
			return ResponseEntity.status(500).body("Error fetching exercises: " + e.getMessage());
		}
	}
    

	@PostMapping("/logMeal")
	public ResponseEntity<?> logMeal(@RequestBody MealRequestDTO entryMeal, Principal principal) throws Exception{

		Boolean isUpdateLog= DayRowRetry.retryOnceIfDayCreatedConcurrently(
				() -> mealsDaoImpl.MealLogging(principal.getName(), entryMeal));
//		System.out.println(updateLog+"last");
		if(isUpdateLog) {
			return ResponseEntity.ok("done");
		}else {
			return ResponseEntity.internalServerError().body("no idea what happened here");
		}
	}
	
	
//    @GetMapping("/mealLogSummary")
//    public ResponseEntity<?> getMealHistory (
//            Principal principal,
//            @RequestParam(value = "period", defaultValue = "TODAY") String period,
//            @RequestParam(value = "startDate", required = false) String startDate,
//            @RequestParam(value = "endDate", required = false) String endDate) throws Exception {
//    	try {
//			Map<String, Object> historyData=mealsDaoImpl.getMealHistory(principal.getName(), period, startDate, endDate);
//			return ResponseEntity.ok(historyData);
//		} catch (Exception e) {
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body("Error fetching data"+ e.getMessage());
//		}
//    }
//    
	
	@DeleteMapping("/deleteParticularEntry")
	public ResponseEntity<?> logMealDelete(@RequestBody MealEntry entryMeal, Principal principal) throws Exception{

		Boolean isUpdateLog= mealsDaoImpl.MealLoggingDelete(principal.getName(), entryMeal);
//		System.out.println(updateLog+"last");
		if(isUpdateLog) {
			return ResponseEntity.ok("deleted");
		}else {
			return ResponseEntity.internalServerError().body("no idea what happened here");
		}
	}
    


}
