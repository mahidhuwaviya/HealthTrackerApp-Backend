package com.health.daoImpl;

import java.time.LocalDate;
import java.util.List;
//
//import java.util.HashMap;
//import java.util.Map;
//import java.time.DayOfWeek;
//import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;

import com.health.dao.MealsDao;
import com.health.dto.MealRequestDTO;
import com.health.dto.usda.FoodItem;
import com.health.dto.usda.FoodNutrient;
import com.health.dto.usda.FoodSearchResponse;
import com.health.pojo.DailyMealLogs;
import com.health.pojo.ExerciseEntry;
import com.health.pojo.MealEntry;
import com.health.pojo.UserProfileData;
import com.health.pojo.WorkoutSession;
import com.health.repo.DailyMealRepo;
import com.health.repo.MealEntryRepo;
import com.health.repo.UserProfileDataRepo;
import com.health.services.FoodApiService;

import jakarta.transaction.Transactional;

@Service
public class MealsDaoImpl implements MealsDao {
	
	@Autowired
	private UserProfileDataRepo profileDataRepo;
	
	@Autowired
	private DailyMealRepo dailyMealRepo;
	
	@Autowired
	private FoodApiService foodApiService;
	
	@Autowired
	private MealEntryRepo entryRepo;

	@Transactional
	@Override
	public Boolean MealLogging(String userEmail, MealRequestDTO request) throws Exception{
		LocalDate logDate= LocalDate.parse(request.getDate());
		
		DailyMealLogs dailyMealLogs= dailyMealRepo.findByUserProfile_User_UserEmailAndLogDate(userEmail, logDate)
				.orElseGet(()-> {
					UserProfileData profile= profileDataRepo.findByUser_UserEmail(userEmail)
					.orElseThrow(()-> new RuntimeException("User Profile not Found"));
					return new DailyMealLogs(logDate,profile);
				});
		
		FoodSearchResponse response= foodApiService.searchFoodData(request.getFoodName());
		
		if(response.getFoods()==null || response.getFoods().isEmpty()) {
			throw new RuntimeException("Food not found in USDA database");
		}
		FoodItem firstfood=response.getFoods().get(0);
		System.out.println(firstfood);
		
		List<FoodNutrient> foodObj = firstfood.getFoodNutrients();
		System.out.println(foodObj);

		MealEntry entry= new MealEntry();
		entry.setFoodName(firstfood.getDescription());
		entry.setType(request.getType());
		entry.setCalories(getNutrientValue(foodObj,"Energy")*request.getQuantity());
		entry.setProtein(getNutrientValue(foodObj,"Protein")*request.getQuantity());
		entry.setCarbs(getNutrientValue(foodObj,"Carbohydrate, by difference")*request.getQuantity());
		entry.setFats(getNutrientValue(foodObj,"Total lipid (fat)")*request.getQuantity());
		entry.setQuantity(request.getQuantity());
		dailyMealLogs.addMealEntry(entry);
		double newTotalCal = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(MealEntry::getCalories)
			    .sum();
		dailyMealLogs.setTotalDailyCalories(newTotalCal);
		double newTotalPro = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(MealEntry::getProtein)
			    .sum();
		dailyMealLogs.setTotalDailyProtein(newTotalPro);
		double newTotalCarbs = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(MealEntry::getCarbs)
			    .sum();
		dailyMealLogs.setTotalDailyCarbs(newTotalCarbs);
		double newTotalFats = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(MealEntry::getFats)
			    .sum();
		dailyMealLogs.setTotalDailyFats(newTotalFats);
		
		System.out.print(entry+"enteredetainls");
		
		DailyMealLogs isMealLogged= dailyMealRepo.save(dailyMealLogs);
		return true;

	}
	
	@Override
	@Transactional
	public Boolean MealLoggingDelete(String userEmail, MealEntry request) throws Exception {
		Long entryId = request.getMealEntryId();
		MealEntry entry = entryRepo.findById(entryId)
	            .orElseThrow(() -> new RuntimeException("Meal not found"));
		DailyMealLogs session = entry.getDailyLog();
		if (!session.getUserProfile().getUser().getUserEmail().equals(userEmail)) {
            throw new SecurityException("You are not authorized to delete this workout");
        }
		session.getMealEntries().remove(entry);
		entry.setDailyLog(null);
		
		entryRepo.delete(entry);
		double newTotalCal = session.getMealEntries().stream()
			    .mapToDouble(MealEntry::getCalories)
			    .sum();
		session.setTotalDailyCalories(newTotalCal);
		double newTotalPro = session.getMealEntries().stream()
			    .mapToDouble(MealEntry::getProtein)
			    .sum();
		session.setTotalDailyProtein(newTotalPro);
		double newTotalCarbs = session.getMealEntries().stream()
			    .mapToDouble(MealEntry::getCarbs)
			    .sum();
		session.setTotalDailyCarbs(newTotalCarbs);
		double newTotalFats = session.getMealEntries().stream()
			    .mapToDouble(MealEntry::getFats)
			    .sum();
		session.setTotalDailyFats(newTotalFats);
		
		dailyMealRepo.save(session);
		return true;
	}


//	@Override
//	public Map<String, Object> getMealHistory(String email,String period, String startDateStr, String endDateStr) throws Exception {
//		try {
//	        UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
//	            .orElseThrow(() -> new RuntimeException("Profile not found"));
//
//	        // Calculate the date range
//	        LocalDate today =LocalDate.now();
//	        LocalDate endDate = today;
//	        LocalDate startDate=today;// = endDate.minusDays(daysBack);
//
//	        switch(period.toUpperCase()) {
//	        	
//		        case "TODAY":
//		        	startDate = today;
//		        	break;
//		        
//			 	case "WEEK":
//		        	startDate = today.with(DayOfWeek.MONDAY);
//		        	break;
//		        
//				case "MONTH":
//		        	startDate = today.withDayOfMonth(1);
//		        	break;
//		         case "CUSTOM":
//		        	startDate = LocalDate.parse(startDateStr);
//		        	endDate=LocalDate.parse(endDateStr);
//		        	if(ChronoUnit.MONTHS.between(startDate, endDate) > 2) {
//		        		 throw new IllegalAccessError("Date Range Cannot exceed 2 months.");
//		        	}
//		        	break;
//		         default:
//		        	 startDate=today;
//	        
//	        }
//	        
//	        // Fetch the list of daily logs
//	        List<DailyMealLogs> history = dailyMealRepo
//	            .findByUserProfileAndLogDateBetweenOrderByLogDateAsc(profile, startDate, endDate);
//
//	        // We return a Map so the frontend knows the "Target" to draw the goal line on the chart
//	        Map<String, Object> response = new HashMap<>();
//	        response.put("history", history);
//	        response.put("dailyTargetCalories", profile.getTargetWeightKg()); // Or your calorie target field
//	        response.put("period", period);
//         
//	        return response;
//
//	    } catch (Exception e) {
//	        e.printStackTrace();
//	        throw new Exception("exception occured"+ e.getMessage());
//	    }
//	}
	
	
	


	private Double getNutrientValue(List<FoodNutrient> nutrients, String nutrientName) {
		return nutrients.stream()
				.filter(n->{
					String name=n.getNutrientName().toLowerCase();
					if(nutrientName.equalsIgnoreCase("Energy")) {
						return name.contains("energy")|| name.contains("calories");
					}
					return name.equalsIgnoreCase(nutrientName);
							
				
				})
				.findFirst()
				.map(FoodNutrient:: getValue)
				.orElse(0.0);
	    
	}

}
