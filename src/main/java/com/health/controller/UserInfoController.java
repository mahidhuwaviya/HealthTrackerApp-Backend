package com.health.controller;

import java.security.Principal;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.pojo.UserInfo;
import com.health.daoImpl.UserInfoDaoImpl;
import com.health.dto.UserInfoResponseDTO;

import jakarta.servlet.http.HttpServletResponse;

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
	
	@DeleteMapping("/userAccountDelete")
	public ResponseEntity<Boolean> deleterUser(Principal principal, HttpServletResponse response) throws Exception {
		// Only the logged-in user's own account can be deleted; any email in the body is ignored.
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
		}
		Boolean deleted = userDaoImpl.DeleteUserAccount(principal.getName());

		// The session belongs to a deleted account now: clear the login cookie.
		ResponseCookie cookie = ResponseCookie.from("accessToken", "")
				.path("/")
				.httpOnly(true)
				.secure(true)
				.sameSite("None")
				.maxAge(0)
				.build();
		response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
		return ResponseEntity.ok(deleted);
	}
	
	@PutMapping("/updateUserName")
	public ResponseEntity<UserInfoResponseDTO> UpdateUserName(@RequestBody String Username,Principal principal ) throws Exception {
		userDaoImpl.UpdateUserName(principal.getName(), Username);
		UserInfo user =userDaoImpl.getUserAccount(principal.getName());

		UserInfoResponseDTO userDto= new UserInfoResponseDTO(user.getUserName(),user.getUserEmail(), user.getRole());
		return ResponseEntity.ok(userDto);

	}
	
	

}
