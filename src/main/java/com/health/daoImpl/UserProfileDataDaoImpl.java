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

	       if(userOpt.isPresent()) {
	    	   UserInfo currentUser = userOpt.get();
	    	   UserProfileData userData= new UserProfileData();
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
        System.out.println("-----------------------------"+u+"gere is the user");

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
    	
        System.out.println("-----------------------------"+currentUsertoUpdate+"gere is the user");

	    userProfileDataRepo.save(currentUsertoUpdate);
	    return true;
       
	}



	@Transactional
	@Override
	public UserProfileDataDTO GetUserProfileData(String userEmail) throws Exception {
	    
		UserProfileData profile= userProfileDataRepo.findByUser_UserEmail(userEmail)
			    		.orElseThrow(()-> new IllegalArgumentException("user dosen't exist,,"));
		return UserProfileDataDTO.fromEntity(profile);
	}


}
