package com.health.daoImpl;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.health.dao.WaterLogsDao;
import com.health.dto.WaterLogRequestDTO;
import com.health.pojo.UserProfileData;
import com.health.pojo.WaterLogs;
import com.health.repo.UserProfileDataRepo;
import com.health.repo.WaterLogsRepo;

@Service
public class WaterLogsDaoImpl implements WaterLogsDao {
	
	@Autowired
	private UserProfileDataRepo userProfileDataRepo;
	
	@Autowired
	private WaterLogsRepo wateLogsRepo;

	@Transactional
	@Override
	public Boolean addWater(String email, WaterLogRequestDTO request) throws Exception {
		System.out.println(email+"djdgkhg");
		
		
		UserProfileData user= userProfileDataRepo.findByUser_UserEmail(email)
	            .orElseThrow(() -> new RuntimeException("Profile not found"));
		
		 double amountInMl = request.getAmount();
	        if ("oz".equalsIgnoreCase(request.getUnit())) {
	            amountInMl = request.getAmount() * 29.5735; 
	        }
	    
	 
	        WaterLogs water = new WaterLogs();
	        water.setAmountMl(amountInMl);
	        water.setUserProfile(user);
	        wateLogsRepo.save(water);
	        
	        return true;
	    
	}

}
