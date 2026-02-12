package com.health.daoImpl;

import java.time.LocalDate;
//import java.time.LocalDateTime;
import java.util.List;
//import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.dao.DataSummaryDao;
import com.health.dto.DashboardDTO;
import com.health.dto.MealResponseDTO;
import com.health.dto.UserProfileDataDTO;
import com.health.dto.WaterResponseDTO;
import com.health.dto.WorkoutResponseDTO;
import com.health.pojo.DailyMealLogs;
import com.health.pojo.ExerciseEntry;
import com.health.pojo.MealEntry;
import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;
import com.health.pojo.WaterLogs;
import com.health.pojo.WorkoutSession;
import com.health.repo.MealEntryRepo;
import com.health.repo.DailyMealRepo;
import com.health.repo.ExerciseEntryRepo;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WalkingLogsRepo;
import com.health.repo.WaterLogsRepo;
import com.health.repo.WorkoutSessionRepo;

@Service
public class DataSummaryDaoImpl implements DataSummaryDao {
	
	
	@Autowired
	private UserProfileDataRepo profileDataRepo;
	
	@Autowired
	private MealEntryRepo MealEntryRepo;
	
	@Autowired
	private DailyMealRepo dailyMealRepo;
	
	@Autowired
	private WaterLogsRepo waterLogsRepo;
	
	@Autowired
	private ExerciseEntryRepo exerciseEntryRepo;
	
	@Autowired
	private WorkoutSessionRepo sessionRepo;
	
	@Autowired 
	private WalkingLogsRepo walkingLogsRepo;

	@Transactional
	@Override  
	public DashboardDTO getTodaysSummary(String email) throws Exception {
		
		try {
            UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
                .orElseThrow(() -> new RuntimeException("Profile not found"));

            LocalDate today = LocalDate.now();
            UserProfileDataDTO userProfileData = getUserProfileSummary(email);
            MealResponseDTO mealLog= getMealSummary(email,today);
            WorkoutResponseDTO workoutData = getWorkoutSummary(email, today);
            WaterResponseDTO waterData = getUserWaterSummary(email, today);

            WalkingLog walking = walkingLogsRepo.findByUserProfileAndLogDate(profile, today)
                .orElseGet(() -> {
                    WalkingLog emptyLog = new WalkingLog();
                    emptyLog.setSteps(0);
                    // Get goal from profile or set a default
                    emptyLog.setDailyStepGoal(emptyLog.getDailyStepGoal()); 
                    return emptyLog;
                });

    
            DashboardDTO summary = new DashboardDTO();
            summary.setProfile(userProfileData);
            summary.setDailyLog(mealLog);
            summary.setWalkingStats(walking); // <--- Added this
            summary.setWorkoutLog(workoutData);
            summary.setTotalWaterToday(waterData);

            return summary;

        } catch (Exception e) {
            throw new IllegalAccessError("Exception occured:"+e.getMessage());
        }
	}
	@Transactional(readOnly = true)
	public MealResponseDTO getMealSummary(String email,LocalDate today) {
		
		DailyMealLogs mealLog = dailyMealRepo.findByUserProfile_User_UserEmailAndLogDate(email
        		, today).orElse(new DailyMealLogs());
		List<MealEntry>mealEntries=MealEntryRepo.findMeals(email, today);
		
        MealResponseDTO mealResponseDTO= new MealResponseDTO(today,
        		mealLog.getTotalDailyCalories(),
        		mealLog.getTotalDailyProtein(),
        		mealLog.getTotalDailyCarbs(),
        		mealLog.getTotalDailyFats(),
        		mealEntries);
        return mealResponseDTO;
	}
	@Transactional(readOnly = true)
	public WorkoutResponseDTO getWorkoutSummary(String email,LocalDate today)  {
		
		WorkoutSession  workoutSession= sessionRepo.findByUserProfile_User_UserEmailAndStartTime(email
        		, today).orElse(new WorkoutSession());
		
		List<ExerciseEntry>ExerciseEntries=exerciseEntryRepo.findExercises(email, today);
		
        WorkoutResponseDTO workoutResponse= new WorkoutResponseDTO(
        		workoutSession.getTotalCaloriesBurned(),
        		workoutSession.getTotalHrsWorkoutToday(),
        		workoutSession.getTotalMinsWorkoutToday(),
        		ExerciseEntries);
        System.out.println(workoutResponse);
        return workoutResponse;
	}
	

	@Transactional(readOnly = true)
	public WaterResponseDTO getUserWaterSummary(String email,LocalDate today) {
		
		 UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
	                .orElseThrow(() -> new RuntimeException("Profile not found"));

		List<WaterLogs>WaterLogslist=waterLogsRepo.findWaters(email, today);
        Double water = waterLogsRepo.getTotalWaterForDay(profile, today);

		 WaterResponseDTO dataDTO= new WaterResponseDTO(
				 water
				 ,WaterLogslist);
        return dataDTO;
	}
	
	@Transactional(readOnly = true)
	public UserProfileDataDTO getUserProfileSummary(String email) {
		
		 UserProfileData profile = profileDataRepo.findByUser_UserEmail(email)
	                .orElseThrow(() -> new RuntimeException("Profile not found"));

		
		 UserProfileDataDTO dataDTO= new UserProfileDataDTO(
				 profile.getAge(),
				 profile.getCurrentHeightCm(),
				 profile.getHeightUnit(),
				 profile.getCurrentWeightKg(),
				 profile.getWeightUnit(),
				 profile.getBmi(),
				 profile.getTargetDailyCalorie(),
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


