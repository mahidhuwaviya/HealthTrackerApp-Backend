package com.health.daoImpl;


import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.dao.UserProfileDataDao;
import com.health.dto.UserProfileDataDTO;
import com.health.pojo.UserInfo;
import com.health.pojo.UserProfileData;
import com.health.repo.UserInfoRepo;
import com.health.repo.UserProfileDataRepo;

@Service
public class UserProfileDataDaoImpl implements UserProfileDataDao {


	@Autowired
	private UserProfileDataRepo userProfileDataRepo;
	
	@Autowired
	private UserInfoRepo userInfoRepo;

 
	@Transactional
	@Override
	public boolean AddUserProfileData(UserProfileDataDTO u,String userEmail) throws Exception{
	        
			Optional<UserInfo> userOpt = userInfoRepo.findByUserEmail(userEmail);
	        if (userOpt.isEmpty()) {
	            throw new IllegalArgumentException("user doesn't Exist");
	        }

	       validate(u);
	       if(userOpt.isPresent()) {
	    	   UserInfo currentUser = userOpt.get();
	    	   // Submitting onboarding twice (double click, retry) updates the existing
	    	   // profile; a second row would break the one-profile-per-user constraint.
	    	   UserProfileData userData= userProfileDataRepo.findByUser_UserEmail(userEmail)
	    			   .orElseGet(UserProfileData::new);
	    	   userData.setUser(currentUser);
	    	   userData.setAge(u.getAge());
	    	   userData.setCurrentWeightKg(u.getCurrentWeightKg());
	    	   userData.setWeightUnit(u.getWeightUnit());
	    	   userData.setCurrentHeightCm(u.getCurrentHeightCm() );
	       	   userData.setHeightUnit(u.getHeightUnit());
	           userData.setHeartRate(u.getHeartRate());
	           userData.setTargetWeightKg(u.getTargetWeightKg());
	           userData.setGoal(u.getGoal());
	           userData.setActivityLevel(u.getActivityLevel());
	           userData.setHealthConditions(u.getHealthConditions());
	           userData.setDietaryPreferences(u.getDietaryPreferences());
	           userData.setExerciseTypes(u.getExerciseTypes());
	           userData.setIsOnboardingComplete(true);
	           userData.setGender(u.getGender());
	           userData.setTargetDailyCalorie(u.getTargetDailyCalorie());
	           userData.setDailyGoalWorkoutTarget(u.getDailyGoalWorkoutTarget());
	           userData.setTargetDailyWalk(u.getTargetDailyWalk());
	           userData.setDailyWaterGoalMl(u.getdailyWaterGoalMl());
	       	
	    	   
		        userProfileDataRepo.save(userData);
		        return true;
	       }
           throw new IllegalArgumentException("some error ,,");

	  

	}


	@Override
	@Transactional
	public boolean UpdateUserProfileData(UserProfileDataDTO u,String userEmail) throws Exception {
		UserProfileData currentUsertoUpdate = userProfileDataRepo.findByUser_UserEmail(userEmail)
				.orElseThrow(()-> new IllegalArgumentException("user doesn't Exist"));
		validate(u);

		currentUsertoUpdate.setAge(u.getAge());
    	currentUsertoUpdate.setCurrentWeightKg(u.getCurrentWeightKg());
    	currentUsertoUpdate.setWeightUnit(u.getWeightUnit());
    	currentUsertoUpdate.setCurrentHeightCm(u.getCurrentHeightCm() );
    	currentUsertoUpdate.setHeightUnit(u.getHeightUnit());
    	currentUsertoUpdate.setHeartRate(u.getHeartRate());
    	currentUsertoUpdate.setTargetWeightKg(u.getTargetWeightKg());
    	currentUsertoUpdate.setGoal(u.getGoal());
        currentUsertoUpdate.setActivityLevel(u.getActivityLevel());
        currentUsertoUpdate.setHealthConditions(u.getHealthConditions());
    	currentUsertoUpdate.setDietaryPreferences(u.getDietaryPreferences());
    	currentUsertoUpdate.setExerciseTypes(u.getExerciseTypes());
    	currentUsertoUpdate.setIsOnboardingComplete(true);
    	currentUsertoUpdate.setGender(u.getGender());
    	currentUsertoUpdate.setTargetDailyCalorie(u.getTargetDailyCalorie());
    	currentUsertoUpdate.setDailyGoalWorkoutTarget(u.getDailyGoalWorkoutTarget());
    	currentUsertoUpdate.setTargetDailyWalk(u.getTargetDailyWalk());
    	currentUsertoUpdate.setDailyWaterGoalMl(u.getdailyWaterGoalMl());
    	

	    userProfileDataRepo.save(currentUsertoUpdate);
	    return true;
       
	}



	/** Rejects missing or impossible values (0 cm height gave BMI 0; negatives were stored). */
	static void validate(UserProfileDataDTO u) {
		if (u == null) {
			throw new IllegalArgumentException("Profile data is required");
		}
		requireRange("Age", u.getAge(), 1, 120, true);
		requireRange("Height (cm)", u.getCurrentHeightCm(), 50, 275, true);
		requireRange("Weight (kg)", u.getCurrentWeightKg(), 2, 500, true);
		requireRange("Target weight (kg)", u.getTargetWeightKg(), 2, 500, false);
		requireRange("Heart rate", u.getHeartRate(), 30, 220, false);
		requireRange("Daily calorie target", u.getTargetDailyCalorie(), 500, 10000, false);
		requireRange("Daily water goal (ml)", u.getdailyWaterGoalMl(), 1, 10000, false);
		requireRange("Daily step goal", u.getTargetDailyWalk(), 1, 100000, false);
		requireRange("Daily workout goal (minutes)", u.getDailyGoalWorkoutTarget(), 1, 1440, false);
	}

	private static void requireRange(String name, Number value, double min, double max, boolean required) {
		if (value == null) {
			if (required) {
				throw new IllegalArgumentException(name + " is required");
			}
			return;
		}
		double v = value.doubleValue();
		if (Double.isNaN(v) || v < min || v > max) {
			throw new IllegalArgumentException(name + " must be between " + (long) min + " and " + (long) max);
		}
	}

	@Transactional
	@Override
	public UserProfileDataDTO GetUserProfileData(String userEmail) throws Exception {
	    
		UserProfileData profile= userProfileDataRepo.findByUser_UserEmail(userEmail)
			    		.orElseThrow(()-> new IllegalArgumentException("user dosen't exist,,"));
		return UserProfileDataDTO.fromEntity(profile);
	}


}
