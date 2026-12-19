package com.health.daoImpl;

import java.time.DayOfWeek;
import java.time.LocalDate;
//import java.time.LocalDateTime;
import java.util.List;
//import java.util.Optional;


import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
//import org.springframework.web.cors.CorsConfigurationSource;
import com.health.dao.DataSummaryDao;
import com.health.dto.DashboardDTO;
import com.health.dto.MealResponseDTO;
import com.health.dto.ParticularTimeRequestDTO;
import com.health.dto.ParticularTimeResponseDTO;
import com.health.dto.UserProfileDataDTO;
import com.health.dto.WalkingResponseDTO;
import com.health.dto.WaterResponseDTO;
import com.health.dto.WorkoutResponseDTO;
import com.health.pojo.ExerciseEntry;
import com.health.pojo.MealEntry;
import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;
import com.health.pojo.WaterLogs;
import com.health.pojo.enums.HealthDataType;
import com.health.repo.MealEntryRepo;
import com.health.repo.ExerciseEntryRepo;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WalkingLogsRepo;
import com.health.repo.WaterLogsRepo;
import com.health.util.UserClock;

@Service
public class DataSummaryDaoImpl implements DataSummaryDao {

//    private final CorsConfigurationSource corsConfigurationSource;
	
	
	@Autowired
	private UserProfileDataRepo profileDataRepo;
	
	@Autowired
	private MealEntryRepo MealEntryRepo;
	
	@Autowired
	private WaterLogsRepo waterLogsRepo;
	
	@Autowired
	private ExerciseEntryRepo exerciseEntryRepo;
	
	@Autowired 
	private WalkingLogsRepo walkingLogsRepo;

//    DataSummaryDaoImpl(CorsConfigurationSource corsConfigurationSource) {
//        this.corsConfigurationSource = corsConfigurationSource;
//    }

	@Transactional
	@Override  
	public DashboardDTO getTodaysSummary(String email) throws Exception {
		
		try {
			// Create a Custom Date Range: Feb 1st to Feb 15th
//			LocalDate start = LocalDate.of(2026, 2, 1);
//			LocalDate endD = LocalDate.of(2026, 2, 27);
//
//			// Create the Mock Request
//			ParticularTimeRequestDTO mockRequest = new ParticularTimeRequestDTO(
//			    HealthDataType.ALL,  // Type
//			    "CUSTOM",             // Period
//			    start,                // Custom Start
//			    endD                  // Custom End
//			);
//			
//			ParticularTimeResponseDTO data2=	getParticularTimeSummary(email, mockRequest);
//		    System.out.println("================================================================="+data2);
//			
            UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

            LocalDate today = UserClock.today();
            LocalDate end=today;
            UserProfileDataDTO userProfileData = getUserProfileSummary(email);
            MealResponseDTO mealLog= getMealSummary(email,profile,today,end);
            WorkoutResponseDTO workoutData = getWorkoutSummary(email,profile, today,end);
            WaterResponseDTO waterData = getUserWaterSummary(email, today,end);

            WalkingResponseDTO walking = getUserWalkingSummary(email, today, end);
//            		walkingLogsRepo.findByUserProfileAndLogDate(profile, today)
//		               .orElseThrow(()-> new RuntimeException("no walking log"));
//
//                .orElseGet(() -> {
//                    WalkingLog emptyLog = new WalkingLog();
//                    emptyLog.setSteps(0);
//                    // Get goal from profile or set a default
//                    emptyLog.setDailyStepGoal(emptyLog.getDailyStepGoal()); 
//                    return emptyLog;
//                });

    
            DashboardDTO summary = new DashboardDTO();
            summary.setProfile(userProfileData);
            summary.setDailyLog(mealLog);
            summary.setWalkingStats(walking); // <--- Added this
            summary.setWorkoutLog(workoutData);
            summary.setTotalWaterToday(waterData);
            
            return summary;

        }
		catch (IllegalArgumentException e) {
			throw e; // e.g. no profile yet: a 400 the client can act on
		}
	}
	
	
	
	@Override
	public ParticularTimeResponseDTO getParticularTimeSummary(String email, ParticularTimeRequestDTO req)
			throws Exception {
		try {
			 UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
		                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));
//             System.out.println("--------------------------"+profile+"fklhgio----------------------------------------profile");

			if (req == null || req.getType() == null) {
				throw new IllegalArgumentException("type is required");
			}
			LocalDate today = UserClock.today();
			LocalDate endDate = today;
		    LocalDate startDate;
		    String period = req.getPeriod() == null ? "TODAY" : req.getPeriod().toUpperCase();

		    // 1. Calculate Start Date
		    switch (period) {
		        case "WEEKLY":
		            startDate = endDate.with(DayOfWeek.MONDAY);
		            break;
		        case "MONTHLY":
		            startDate = endDate.withDayOfMonth(1);
		            break;
		        case "CUSTOM":
		            startDate = req.getCustomStartDate();
		            endDate = req.getCustomEndDate();
		            if (startDate == null || endDate == null) {
		            	throw new IllegalArgumentException("customStartDate and customEndDate are required for CUSTOM");
		            }
		            if (endDate.isBefore(startDate)) {
		            	throw new IllegalArgumentException("customEndDate must not be before customStartDate");
		            }
		            break;
		        case "TODAY":
		            startDate = endDate;
		            break;
		        default:
		            startDate = endDate;
		    }
		 // 2. Validate 2-month constraint
		    if (startDate.isBefore(today.minusMonths(2))) {
		        startDate = today.minusMonths(2);
		    }

		    ParticularTimeResponseDTO response = new ParticularTimeResponseDTO();

		    // 3. Fetch Data based on Enum
		    if (req.getType() == HealthDataType.FOOD || req.getType() == HealthDataType.ALL) {
		        MealResponseDTO mealLog= getMealSummary(email,profile,startDate,endDate);
		    	response.setFoodData(mealLog);
		    }
		    if (req.getType() == HealthDataType.WATER || req.getType() == HealthDataType.ALL) {
		    	WaterResponseDTO waterData = getUserWaterSummary(email, startDate,endDate);
		        response.setWaterData(waterData);
		    }
		    if (req.getType() == HealthDataType.STEPCOUNTER || req.getType() == HealthDataType.ALL) {
		    	WalkingResponseDTO walking = getUserWalkingSummary(email, startDate, endDate);
//		    			 walkingLogsRepo.findByUserProfileAndLogDate(profile, startDate)
//		               .orElseThrow(()-> new RuntimeException("no walking log"));
//		    			 .orElseGet(() -> {
//		                     WalkingLog emptyLog = new WalkingLog();
//		                     emptyLog.setSteps(0);
//		                     // Get goal from profile or set a default
//		                     emptyLog.setDailyStepGoal(emptyLog.getDailyStepGoal()); 
//		                     return emptyLog;
//		                 });		       
		    	 response.setStepData(walking);
		    }
		    if (req.getType() == HealthDataType.EXERCISE || req.getType() == HealthDataType.ALL) {
	            WorkoutResponseDTO workoutData = getWorkoutSummary(email,profile, startDate,endDate);
		        response.setExerciseData(workoutData);
		    }
		    if (req.getType() == HealthDataType.HEALTH || req.getType() == HealthDataType.ALL) {
		    	WaterResponseDTO waterData = getUserWaterSummary(email, startDate,endDate);
		        response.setWaterData(waterData);
		    }
			return response;
		} catch (IllegalArgumentException e) {
			throw e;
		}
	}



	private static <T> double sum(List<T> items, java.util.function.Function<T, ? extends Number> field) {
		return items.stream()
				.map(field)
				.filter(java.util.Objects::nonNull)
				.mapToDouble(Number::doubleValue)
				.sum();
	}

	/** Totals cover the whole range, not just its first day. */
	@Transactional(readOnly = true)
	public MealResponseDTO getMealSummary(String email,UserProfileData user,LocalDate startDate, LocalDate endDate) {
		List<MealEntry>mealEntries=MealEntryRepo.findMealsByDateRange(user, startDate,endDate);

        return new MealResponseDTO(startDate,
        		sum(mealEntries, MealEntry::getCalories),
        		sum(mealEntries, MealEntry::getProtein),
        		sum(mealEntries, MealEntry::getCarbs),
        		sum(mealEntries, MealEntry::getFats),
        		mealEntries);
	}

	/** Totals cover the whole range, not just its first day. */
	@Transactional(readOnly = true)
	public WorkoutResponseDTO getWorkoutSummary(String email,UserProfileData user,LocalDate today,LocalDate end)  {
		List<ExerciseEntry>ExerciseEntries=exerciseEntryRepo.findExercisesInRange(user, today,end);
		double totalMins = sum(ExerciseEntries, ExerciseEntry::getDurationMinutes);
		// Constructor order is (calories, minutes, hours, exercises).
        return new WorkoutResponseDTO(
        		sum(ExerciseEntries, ExerciseEntry::getCaloriesBurned),
        		totalMins,
        		totalMins / 60.0,
        		ExerciseEntries);
	}
	

	@Transactional(readOnly = true)
	public WaterResponseDTO getUserWaterSummary(String email,LocalDate today, LocalDate end) {
		
		 UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
	                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

		List<WaterLogs>WaterLogslist=waterLogsRepo.findByUserProfile_User_UserEmailAndLogDateBetweenOrderByLogDateAsc(email, today,end);
        Double water = waterLogsRepo.getTotalWaterForDay(profile, today,end);

		 WaterResponseDTO dataDTO= new WaterResponseDTO(
				 water
				 ,WaterLogslist);
        return dataDTO;
	}
	
	@Transactional(readOnly = true)
	public WalkingResponseDTO getUserWalkingSummary(String email,LocalDate today, LocalDate end) {
//		
//		 WalkingLog walk = walkingLogsRepo.findByUser_User_UserEmail(email)
//				 .orElseGet( ()->  new WalkingLog());
////	                .orElseThrow(() -> new RuntimeException("Profile not found of walking lof"));

		List<WalkingLog>WalkLogslist=walkingLogsRepo.findByUser_User_UserEmailAndLogDateBetweenOrderByLogDateAsc(email, today,end);
//        Double water = waterLogsRepo.getTotalWaterForDay(profile, today,end);

        WalkingResponseDTO dataDTO= new WalkingResponseDTO(WalkLogslist);
        return dataDTO;
	}
	
	@Transactional(readOnly = true)
	public UserProfileDataDTO getUserProfileSummary(String email) {
		
		 UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
	                .orElseThrow(() -> new IllegalArgumentException("Profile not found"));

		
		 UserProfileDataDTO dataDTO= new UserProfileDataDTO(
				 profile.getAge(),
				 profile.getCurrentHeightCm(),
				 profile.getHeightUnit(),
				 profile.getCurrentWeightKg(),
				 profile.getWeightUnit(),
				 profile.getBmi(),
				 profile.getTargetDailyCalorie(),
				 profile.getTargetDailyWalk(),
				 profile.getDailyWaterGoalMl(),
				 profile.getTargetWeightKg(),
				 profile.getDailyGoalWorkoutTarget(),
				 profile.getHeartRate(),
				 profile.getGender(),
				 profile.getGoal(),
				 profile.getActivityLevel(),
				 profile.getExerciseTypes(),
				 profile.getDietaryPreferences(),
				 profile.getHealthConditions(),
				profile.getIsOnboardingComplete()
				
				 
				 );
        return dataDTO;
	}
}


