package com.health.daoImpl;

import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.health.dao.WalkingLogsDao;
import com.health.dto.WalkingEntryRequestDTO;
import com.health.pojo.UserProfileData;
import com.health.pojo.WalkingLog;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WalkingLogsRepo;

@Service
public class WalkingLogsDaoImpl implements WalkingLogsDao {
	
	@Autowired
	private UserProfileDataRepo userProfileDataRepo;
	
	@Autowired
	private WalkingLogsRepo walkingLogsRepo;

	@Override
	public Boolean syncSteps(String email, WalkingEntryRequestDTO requestData) throws Exception {
		try {
	        UserProfileData profile = userProfileDataRepo.findByUser_UserEmail(email).get();
		//	LocalDate logDate= LocalDate.parse(requestData.getDate());
	        LocalDate logDate= LocalDate.now();
	        // Find today's walking log or create a new one
	        WalkingLog walkingLog = walkingLogsRepo.findByUserAndLogDate(profile, LocalDate.now())
	                .orElse(new WalkingLog());
	        
	        walkingLog.setUserProfile(profile);
	        walkingLog.setLogDate(logDate);
	        
//	         Update steps and auto-calculate distance/calories
	        walkingLog.updateSteps(requestData.getDisCovered());
	        
	        walkingLogsRepo.save(walkingLog);
	        return true;
	    } catch (Exception e) {
	    	e.printStackTrace();
	        throw new IllegalAccessError();
	    }
	}

}
