package com.health.controller;

import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.UserProfileDataDaoImpl;
import com.health.dto.UserProfileDataDTO;
import com.health.dto.UserProfileDataDTO;
import com.health.pojo.UserProfileData;

@RestController
@RequestMapping("/api/userProfileData")
public class UserProfileDataController {
	
	@Autowired
	private UserProfileDataDaoImpl userprofiledaoImpl;
	
	@PostMapping("/submit")
	public ResponseEntity<?> submitOnboarding(@RequestBody UserProfileDataDTO profileData, Principal principal) throws Exception {

			boolean isProfileDataSaved=userprofiledaoImpl.AddUserProfileData(profileData, principal.getName());

			if (!isProfileDataSaved) {
		        return ResponseEntity.internalServerError().body("Failed to save profile data");
		    }
			UserProfileDataDTO userDataSaved= userprofiledaoImpl.GetUserProfileData(principal.getName());
			return ResponseEntity.ok(userDataSaved);
			
			
			
		
	}
	@PutMapping("/update")
	public ResponseEntity<?> updateOnboarding(@RequestBody UserProfileDataDTO profileData, Principal principal) throws Exception {
		
	    boolean isUserProfileDataUpdated= userprofiledaoImpl.UpdateUserProfileData(profileData,principal.getName());
	    if (!isUserProfileDataUpdated) {
	        return ResponseEntity.internalServerError().body("Failed to save profile data");
	    }
	    UserProfileDataDTO userDataSaved= userprofiledaoImpl.GetUserProfileData(principal.getName());
//	    System.out.println(profileData);
		return ResponseEntity.ok(userDataSaved);
		
		
	}
	

	
	@GetMapping("/getUserProfileData")
	public ResponseEntity<?> getUserProfileData(Principal principal) throws Exception { 
		UserProfileDataDTO userDataSaved= userprofiledaoImpl.GetUserProfileData(principal.getName());
		return ResponseEntity.ok(userDataSaved);
		
	}

	
}
