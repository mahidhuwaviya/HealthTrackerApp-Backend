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
import com.health.pojo.MealEntry;
import com.health.pojo.UserProfileData;
import com.health.repo.DailyMealRepo;
import com.health.repo.MealEntryRepo;
import com.health.repo.UserProfileDataRepo;
import com.health.services.FoodApiService;
import com.health.util.UserClock;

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
		if (request.getFoodName() == null || request.getFoodName().isBlank()) {
			throw new IllegalArgumentException("Food name is required");
		}
		Double quantity = request.getQuantity();
		if (quantity == null || !(quantity > 0) || quantity > 100) {
			throw new IllegalArgumentException("Quantity must be more than 0 and at most 100");
		}
		LocalDate logDate= UserClock.loggableDate(request.getDate());

		DailyMealLogs dailyMealLogs= dailyMealRepo.findFirstByUserProfile_User_UserEmailAndLogDateOrderByDailyLogIdAsc(userEmail, logDate)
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
		
		List<FoodNutrient> foodObj = firstfood.getFoodNutrients();

		MealEntry entry= new MealEntry();
		entry.setFoodName(firstfood.getDescription());
		entry.setType(request.getType());
		entry.setCalories(getNutrientValue(foodObj,"Energy")*quantity);
		entry.setProtein(getNutrientValue(foodObj,"Protein")*quantity);
		entry.setCarbs(getNutrientValue(foodObj,"Carbohydrate, by difference")*quantity);
		entry.setFats(getNutrientValue(foodObj,"Total lipid (fat)")*quantity);
		entry.setQuantity(quantity);
		dailyMealLogs.addMealEntry(entry);
		double newTotalCal = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(m -> m.getCalories() == null ? 0.0 : m.getCalories())
			    .sum();
		dailyMealLogs.setTotalDailyCalories(newTotalCal);
		double newTotalPro = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(m -> m.getProtein() == null ? 0.0 : m.getProtein())
			    .sum();
		dailyMealLogs.setTotalDailyProtein(newTotalPro);
		double newTotalCarbs = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(m -> m.getCarbs() == null ? 0.0 : m.getCarbs())
			    .sum();
		dailyMealLogs.setTotalDailyCarbs(newTotalCarbs);
		double newTotalFats = dailyMealLogs.getMealEntries().stream()
			    .mapToDouble(m -> m.getFats() == null ? 0.0 : m.getFats())
			    .sum();
		dailyMealLogs.setTotalDailyFats(newTotalFats);
		
		
		dailyMealRepo.saveAndFlush(dailyMealLogs);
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
			    .mapToDouble(m -> m.getCalories() == null ? 0.0 : m.getCalories())
			    .sum();
		session.setTotalDailyCalories(newTotalCal);
		double newTotalPro = session.getMealEntries().stream()
			    .mapToDouble(m -> m.getProtein() == null ? 0.0 : m.getProtein())
			    .sum();
		session.setTotalDailyProtein(newTotalPro);
		double newTotalCarbs = session.getMealEntries().stream()
			    .mapToDouble(m -> m.getCarbs() == null ? 0.0 : m.getCarbs())
			    .sum();
		session.setTotalDailyCarbs(newTotalCarbs);
		double newTotalFats = session.getMealEntries().stream()
			    .mapToDouble(m -> m.getFats() == null ? 0.0 : m.getFats())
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
	
	
	


	static Double getNutrientValue(List<FoodNutrient> nutrients, String nutrientName) {
		if (nutrients == null) {
			return 0.0;
		}
		return nutrients.stream()
				.filter(n -> n.getNutrientName() != null)
				.filter(n->{
					String name=n.getNutrientName().toLowerCase();
					if(nutrientName.equalsIgnoreCase("Energy")) {
						// USDA lists energy in both kcal and kJ; only kcal is calories.
						boolean isEnergy = name.contains("energy") || name.contains("calories");
						return isEnergy && (n.getUnitName() == null || "KCAL".equalsIgnoreCase(n.getUnitName()));
					}
					return name.equalsIgnoreCase(nutrientName);
				})
				.findFirst()
				.map(FoodNutrient:: getValue)
				.orElse(0.0);
	}

}
