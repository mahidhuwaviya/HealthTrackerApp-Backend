package com.health.controller;

import java.io.IOException;
import java.security.Principal;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.UserInfoDaoImpl;
import com.health.dto.OtpVerificationRequestDTO;
import com.health.pojo.UserInfo;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class UserAuthenticationController {
	
	
	private UserInfoDaoImpl userDaoImpl;
	
	public UserAuthenticationController(UserInfoDaoImpl userDaoImpl) {
		this.userDaoImpl = userDaoImpl;
	}
	private void setCookieForLogin(HttpServletResponse response, String token) {
        Cookie jwtCookie = new Cookie("accessToken", token);
        jwtCookie.setHttpOnly(true); // Secure from XSS
        jwtCookie.setSecure(false);  // Set to true in production (HTTPS)
        jwtCookie.setPath("/");      // Global path
        jwtCookie.setMaxAge(24 * 60 * 60); // 1 day expiration
        response.addCookie(jwtCookie);
    }
	private void setCookieForOtp(HttpServletResponse response, String token) {
        Cookie jwtCookie = new Cookie("OtpVerifyToken", token);
        jwtCookie.setHttpOnly(true); // Secure from XSS
        jwtCookie.setSecure(false);  // Set to true in production (HTTPS)
        jwtCookie.setPath("/");      // Global path
        jwtCookie.setMaxAge(3 * 60); // 1 day expiration
        response.addCookie(jwtCookie);
    }


	
	@GetMapping("/google-auth")
    public void googleSuccess(@AuthenticationPrincipal OAuth2User principal, HttpServletResponse response) throws IOException {
        try {
        	String token= userDaoImpl.UserLoginUsingOauth(principal.getAttribute("email"));
        	setCookieForLogin(response, token);
//        	response.sendRedirect("http://localhost:5000/login");       
        }
        catch(IllegalArgumentException e) {
        	e.printStackTrace();
//        	response.sendRedirect("http://localhost:5000/login?error=oauth_failed");			
		}
        catch (Exception e) {
			e.printStackTrace();
//			response.sendRedirect("http://localhost:5000/login?error=oauth_failed");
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
			setCookieForLogin(response, token);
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
			setCookieForLogin(response, token);
			return ResponseEntity.ok("Login successful");
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	@GetMapping("/getOtp")
	public ResponseEntity<?> sendOtp(@RequestParam("email") String userEmailtoSendOtp,HttpServletResponse response){
		try {
			String token= userDaoImpl.sendOtp(userEmailtoSendOtp);
			setCookieForOtp(response, token);
			
			return ResponseEntity.ok("Otp sent");
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	@PostMapping("/verifyOtp")
	public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequestDTO re,
			@CookieValue(value  = "OtpVerifyToken", required = false) String verificationToken ,
	        Principal principal,HttpServletResponse response){
		try {
            System.out.println(verificationToken);
		    Boolean token=userDaoImpl.verifyOtptoUpdatePassword(re,verificationToken);
//		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
//			setCookieForLogin(response, token);
			
			return ResponseEntity.ok("Otp being verified");
			
		}
		catch (ExpiredJwtException e) {
            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Exception occurred: " + e.getMessage());
        }catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	@PutMapping("/UpdatePassword")
	public ResponseEntity<?> UpdateUserPassword(@RequestBody OtpVerificationRequestDTO re, @CookieValue(value  = "OtpVerifyToken", required = false) String verificationToken ,Principal principal,HttpServletResponse response){
		try {
		    Boolean token=userDaoImpl.verifyOtptoUpdatePassword(re,verificationToken);
//		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
//			setCookieForLogin(response, token);
		    if(token) {
		    	userDaoImpl.UpdateUserPassword(re, verificationToken);
				return ResponseEntity.ok("passsword updated");

		    }
			
			return ResponseEntity.badRequest().body("not updated");
			
		}
		catch (ExpiredJwtException e) {
            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Exception occurred: " + e.getMessage());
        }catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	
	

}
