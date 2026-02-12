package com.health.controller;

import java.io.IOException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.UserInfoDaoImpl;
import com.health.pojo.UserInfo;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class UserAuthenticationController {
	
	
	private UserInfoDaoImpl userDaoImpl;
	
	public UserAuthenticationController(UserInfoDaoImpl userDaoImpl) {
		this.userDaoImpl = userDaoImpl;
	}
	private void setCookie(HttpServletResponse response, String token) {
        Cookie jwtCookie = new Cookie("accessToken", token);
        jwtCookie.setHttpOnly(true); // Secure from XSS
        jwtCookie.setSecure(false);  // Set to true in production (HTTPS)
        jwtCookie.setPath("/");      // Global path
        jwtCookie.setMaxAge(24 * 60 * 60); // 1 day expiration
        response.addCookie(jwtCookie);
    }

	
	@GetMapping("/google-auth")
    public void googleSuccess(@AuthenticationPrincipal OAuth2User principal, HttpServletResponse response) throws IOException {
        try {
        	String token= userDaoImpl.UserLoginUsingOauth(principal.getAttribute("email"));
        	setCookie(response, token);
        	response.sendRedirect("http://localhost:5000/login");       
        }
        catch(IllegalArgumentException e) {
        	e.printStackTrace();
        	response.sendRedirect("http://localhost:5000/login?error=oauth_failed");			
		}
        catch (Exception e) {
			e.printStackTrace();
			response.sendRedirect("http://localhost:5000/login?error=oauth_failed");
		}
    }
	
	
	
	@PostMapping("/userRegistration")
	public ResponseEntity<?> userAccountCreate(@RequestBody  UserInfo u,HttpServletResponse response) {
		try {
//			System.out.println("i'm here");
			if (u.getUserName() == null || u.getUserName().isBlank()) {
				String username = u.getUserEmail().split("@")[0];
			    u.setUserName(username);
			}
			String token= userDaoImpl.createUserAccount(u) ;
			setCookie(response, token);
			return ResponseEntity.ok("Registration successful");
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		}
		catch (Exception e) {
			e.printStackTrace();
			
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	
	
	@PostMapping("/userVerification")
	public ResponseEntity<?> isUserAccountExists(@RequestBody  UserInfo u,HttpServletResponse response) {
		try {
			String token= userDaoImpl.checkUserCredentials(u);
			setCookie(response, token);
			return ResponseEntity.ok("Login successful");
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	
	

}
