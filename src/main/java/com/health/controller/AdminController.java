package com.health.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.UserProfileDataDaoImpl;

import com.health.dto.UserProfileDataDTO;
import com.health.pojo.UserInfo;
import com.health.repo.UserInfoRepo;

import jakarta.transaction.Transactional;

import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/admin")
public class AdminController {
	
//	@Autowired
//	private DataSummaryDaoImpl dataSummaryDaoImpl;
//	
//	@Autowired
//	private UserInfoDaoImpl userDaoImpl;
//	
	@Autowired
	private UserInfoRepo infoRepo;
	

	@Autowired
	private UserProfileDataDaoImpl userprofiledaoImpl;
	
	
	@GetMapping("/getAllUsers")
	public ResponseEntity<?> GetALLUsers() {
		try {
			List<UserInfo> allUsers= infoRepo.findAll();
			for(UserInfo user: allUsers) {
				user.setUserPasswordHash(null);
			}
			return ResponseEntity.ok(allUsers);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured"+e.getMessage());
		}
	}
	/** The body is the raw email; tolerate surrounding whitespace or JSON quotes. */
	private static String cleanEmail(String body) {
		if (body == null) {
			throw new IllegalArgumentException("Email is required");
		}
		String s = body.trim();
		if (s.length() >= 2 && s.startsWith("\"") && s.endsWith("\"")) {
			s = s.substring(1, s.length() - 1).trim();
		}
		if (s.isEmpty()) {
			throw new IllegalArgumentException("Email is required");
		}
		return s;
	}

	@PostMapping("/getUser")
	public ResponseEntity<?> GetUser(@RequestBody  String email) {
		try {
			String cleanEmail = cleanEmail(email);
			infoRepo.findByUserEmail(cleanEmail)
					.orElseThrow(() -> new IllegalArgumentException("no user exists"));
			UserProfileDataDTO userData= userprofiledaoImpl.GetUserProfileData(cleanEmail);
			return ResponseEntity.ok().body(userData);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured "+e.getMessage());
		}
	}
	
//	@PostMapping("/getUsersDailyData")
//	public ResponseEntity<?> GetUsersDailyData(@RequestBody String entity) {
//		try {
//			
//			return ResponseEntity.ok(null);
//		} catch (Exception e) {
//			e.printStackTrace();
//			return ResponseEntity.badRequest().body("exception occured"+e.getMessage());
//		}
//	}
	
	@Transactional
	@DeleteMapping("/deleteUserData")
	public ResponseEntity<?> deleteUserCompletely(@RequestBody String email)  {
	    
	    try {
			UserInfo user= infoRepo.findByUserEmail(cleanEmail(email))
					.orElseThrow(() -> new IllegalArgumentException("no user exists"));
		    // Cascades to the profile and all of the user's logs.
		    infoRepo.delete(user);
			// Don't echo the entity back: it carries the password hash.
			return ResponseEntity.ok().body("deleted");
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured "+e.getMessage());
		}
	}

}
