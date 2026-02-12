//package com.health.daoImpl;
//
//import java.time.LocalDate;
//
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.ResponseEntity;
//import org.springframework.stereotype.Service;
//
//import com.health.dao.WalkingLogsDao;
//import com.health.pojo.UserProfileData;
//import com.health.pojo.WalkingLog;
//import com.health.repo.UserProfileDataRepo;
//import com.health.repo.WalkingLogsRepo;
//
//@Service
//public class WalkingLogsDaoImpl implements WalkingLogsDao {
//	
//	@Autowired
//	private UserProfileDataRepo userProfileDataRepo;
//	
//	@Autowired
//	private WalkingLogsRepo walkingLogsRepo;
//
//	@Override
//	public ResponseEntity<?> syncSteps(String email, Integer totalStepsToday) {
//		try {
//	        UserProfileData profile = userProfileDataRepo.findByUser_UserEmail(email).get();
//	        
//	        // Find today's walking log or create a new one
//	        WalkingLog walkingLog = walkingLogsRepo.findByUserProfileAndLogDate(profile, LocalDate.now())
//	                .orElse(new WalkingLog());
//	        
//	        walkingLog.setUserProfile(profile);
//	        walkingLog.setLogDate(LocalDate.now());
//	        
//	        // Update steps and auto-calculate distance/calories
//	        walkingLog.updateSteps(totalStepsToday);
//	        
//	        walkingLogsRepo.save(walkingLog);
//	        return ResponseEntity.ok(walkingLog);
//	    } catch (Exception e) {
//	        return ResponseEntity.internalServerError().body("Step Sync Error");
//	    }
//	}
//
//}
