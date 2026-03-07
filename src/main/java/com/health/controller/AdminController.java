package com.health.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.DataSummaryDaoImpl;
import com.health.daoImpl.UserInfoDaoImpl;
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
			System.out.println("here i am");
			return ResponseEntity.ok(allUsers);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured"+e.getMessage());
		}
	}
	@PostMapping("/getUser")
	public ResponseEntity<?> GetUser(@RequestBody  String email) {
		try {
			System.out.println(email);
			UserInfo user= infoRepo.findByUserEmail(email)
					.orElseThrow(()->{
						throw new IllegalAccessError("no user exists");
					});
			user.setUserPasswordHash(null);
			UserProfileDataDTO userData= userprofiledaoImpl.GetUserProfileData(email);		
			return ResponseEntity.ok().body(userData);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured "+e.getMessage());
		}
	}
	
//	@PostMapping("/getUsersDailyData")
//	public ResponseEntity<?> GetUsersDailyData(@RequestBody String entity) {
//		try {
//			//TODO: process POST request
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
			System.out.println("deleted");
			System.out.println(email);
			UserInfo user= infoRepo.findByUserEmail(email)
					.orElseThrow(()->{
						throw new IllegalAccessError("no user exists");
					});
		    // This triggers:
		    // 1. Delete all ExerciseEntries & MealEntries
		    // 2. Delete all WorkoutSessions & DailyMealLogs
		    // 3. Delete the UserProfileData
		    // 4. Finally delete the UserInfo
		    infoRepo.delete(user); 		
			return ResponseEntity.ok().body(user);
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.badRequest().body("exception occured "+e.getMessage());
		}
	}

}
