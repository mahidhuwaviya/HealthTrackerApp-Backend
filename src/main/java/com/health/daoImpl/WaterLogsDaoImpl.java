package com.health.daoImpl;


import java.time.LocalDate;

import org.springframework.beans.factory.annotation.Autowired;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.dao.WaterLogsDao;
import com.health.dto.WaterLogRequestDTO;
import com.health.pojo.UserProfileData;
import com.health.pojo.WaterLogs;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WaterLogsRepo;
import com.health.util.UserClock;

@Service
public class WaterLogsDaoImpl implements WaterLogsDao {

	static final double MAX_ML_PER_ENTRY = 5000;
	
	@Autowired
	private UserProfileDataRepo userProfileDataRepo;
	
	@Autowired
	private WaterLogsRepo wateLogsRepo;

	@Transactional
	@Override
	public Boolean addWater(String email, WaterLogRequestDTO request) throws Exception {
//		System.out.println(email+"djdgkhg");
		
		
		UserProfileData user= userProfileDataRepo.findByUser_UserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Profile not found"));
		if (request.getAmount() == null || !(request.getAmount() > 0)) {
			throw new IllegalArgumentException("Amount must be more than 0");
		}
		 double amountInMl = request.getAmount();
	        if ("oz".equalsIgnoreCase(request.getUnit())) {
	            amountInMl = request.getAmount() * 29.5735;
	        }
	        if (amountInMl > MAX_ML_PER_ENTRY) {
	        	throw new IllegalArgumentException("A single entry can be at most " + (int) MAX_ML_PER_ENTRY + " ml");
	        }

	        WaterLogs water = new WaterLogs();
	        water.setAmountMl(amountInMl);
	        // The user's day, not the server's (UTC) day.
	        water.setLogDate(UserClock.loggableDate(request.getDate()));
	        water.setUserProfile(user);
	        wateLogsRepo.save(water);
	        
	        return true;
	    
	}
	
	@Transactional
	@Override
	public Boolean deleteWater(String email, WaterLogRequestDTO requestDTO) throws Exception {
		// Preferred: delete exactly one entry, and only if it belongs to the caller.
		if (requestDTO.getWaterLogId() != null) {
			WaterLogs entry = wateLogsRepo.findById(requestDTO.getWaterLogId())
					.orElseThrow(() -> new RuntimeException("Water entry not found"));
			if (!email.equals(entry.getUserProfile().getUser().getUserEmail())) {
				throw new SecurityException("You are not authorized to delete this entry");
			}
			wateLogsRepo.delete(entry);
			return true;
		}

		// Legacy (no id): deletes every entry with this amount on that date.
		// Kept only so older frontends keep working; remove once the frontend sends waterLogId.
		UserProfileData profile= userProfileDataRepo.findByUser_UserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Profile not found"));

		 double amt = requestDTO.getAmount();
	        if ("oz".equalsIgnoreCase(requestDTO.getUnit())) {
	        	amt = requestDTO.getAmount() * 29.5735; 
	        }
			LocalDate date= LocalDate.parse(requestDTO.getDate());

	        
	        wateLogsRepo.deleteSpecificLog(profile, date, amt);
	        return true;
	    
	
	}

}
