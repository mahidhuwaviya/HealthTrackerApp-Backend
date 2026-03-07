package com.health.controller;

import java.security.Principal;
//import java.util.UUID;
//
//import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.pojo.UserInfo;
import com.health.pojo.UserProfileData;
import com.health.daoImpl.UserInfoDaoImpl;
import com.health.dto.UserInfoResponseDTO;

@RestController
@RequestMapping("/api")
public class UserInfoController {
	private UserInfoDaoImpl userDaoImpl;
	
	public UserInfoController(UserInfoDaoImpl userDaoImpl) {
		this.userDaoImpl = userDaoImpl;
	}




	@GetMapping("/userInfo")
	public String greet() {
		return "helpppp";
	}
	
	@GetMapping("/userData")
	public ResponseEntity<UserInfoResponseDTO> getUserInfo(Principal principal ) throws Exception{
		UserInfo user =userDaoImpl.getUserAccount(principal.getName());
//		System.out.println(user);
		UserInfoResponseDTO userDto= new UserInfoResponseDTO(user.getUserName(),user.getUserEmail(), user.getRole());
		return ResponseEntity.ok(userDto);
	}
	
	@PostMapping("/userProfileDetails")
	public void dataa(@RequestBody UserProfileData ud,Principal principal ) throws Exception {
//		UserInfo user =userDaoImpl.getUserAccount(principal.getName());
		
	}
	

}
