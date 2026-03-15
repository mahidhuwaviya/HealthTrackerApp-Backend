package com.health.controller;

import java.io.IOException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.health.daoImpl.UserInfoDaoImpl;
import com.health.dto.OtpVerificationRequestDTO;
import com.health.dto.UserInfoRequestDTO;
import com.health.pojo.UserInfo;
import com.health.pojo.enums.getOtpType;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class UserAuthenticationController {
	
	@Autowired
	private UserInfoDaoImpl userDaoImpl;
	
	
	private void setCookieForLogin(HttpServletResponse response, String token) {
        ResponseCookie cookie = ResponseCookie.from("accessToken", token)
                .httpOnly(true)
                .secure(true)    // Required for SameSite=None
                .path("/")
                .maxAge(24 * 60 * 60)
                .sameSite("None") // FIX: Allows Vercel to talk to Render
                .build();
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
        
    }
//	private void setCookieForOtpForforgotPassword(HttpServletResponse response, String token) {
//		ResponseCookie cookie = ResponseCookie.from("OtpVerifyToken", token)
//	            .httpOnly(true)
//	            .secure(true)
//	            .path("/")
//	            .maxAge(3 * 60)
//	            .sameSite("None") // FIX
//	            .build();
//	    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
//    }
//	private void setCookieForOtpForverifyemail(HttpServletResponse response, String token) {
//		ResponseCookie cookie = ResponseCookie.from("OtpVerifyToken", token)
//	            .httpOnly(true)
//	            .secure(true)
//	            .path("/")
//	            .maxAge(1 * 60)
//	            .sameSite("None") // FIX
//	            .build();
//	    response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
//    }


	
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
	public ResponseEntity<?> userAccountCreate(@RequestBody  OtpVerificationRequestDTO u,HttpServletResponse response) {
		try {
//			System.out.println("i'm here");
//			if (u.getUserName() == null || u.getUserName().isBlank()) {
//				String username = u.getUserEmail().split("@")[0];
//			    u.setUserName(username);
//		
			System.out.println(u);
			UserInfoRequestDTO us= new UserInfoRequestDTO(u.getEmail(),u.getPassword());
			String token= userDaoImpl.createUserAccount(us) ;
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
	@PostMapping("/getOtp")
	public ResponseEntity<?> sendOtp(@RequestBody OtpVerificationRequestDTO req,HttpServletResponse response){
		try {

			if(getOtpType.ForgotPassword.equals(req.getVal())) {
			String token= userDaoImpl.sendOtpforUpdatePassword(req);

//			setCookieForOtpForforgotPassword(response, token);
			return ResponseEntity.ok("Otp sent");
			}
			if(getOtpType.verifyEmail.equals(req.getVal())) {
				String token= userDaoImpl.sendOtpforVerifyEmail(req);
//			setCookieForOtpForverifyemail(response, token);
			return ResponseEntity.ok("Otp sent");
				}
			if(getOtpType.UpdateEmail.equals(req.getVal())) {
				String token= userDaoImpl.sendOtpforUpdatePassword(req);
//				setCookieForOtpForforgotPassword(response, token);
			return ResponseEntity.ok("Otp sent");
				}
			return ResponseEntity.badRequest().body("Otp not sent");
			
			
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
//	@PostMapping("/verifyOtp")
//	public ResponseEntity<?> verifyOtp(@RequestBody OtpVerificationRequestDTO re,
//			@CookieValue(value  = "OtpVerifyToken", required = false) String verificationToken ,
//	        Principal principal,HttpServletResponse response){
//		try {
//            System.out.println(verificationToken);
//		    Boolean token=userDaoImpl.verifyOtp(re,verificationToken);
////		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
////			setCookieForLogin(response, token);
//			if(token) {
//				return ResponseEntity.ok("Otp  verified");
//
//			}
//			return ResponseEntity.badRequest().body("Otp not verified");
//			
//		}
//		catch (ExpiredJwtException e) {
//            // This is specifically where the 5-minute timeout is caught
////            throw new RuntimeException("OTP has expired. Please request a new one.");
//    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
//                    .body("Exception occurred: " + e.getMessage());
//        }catch (Exception e) {
//			e.printStackTrace();
//			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body("Exception occurred: " + e.getMessage());
//		}
//	}
	@PutMapping("/UpdatePassword")
	public ResponseEntity<?> UpdateUserPassword(@RequestBody OtpVerificationRequestDTO re, @CookieValue(value  = "OtpVerifyToken", required = false) String verificationToken ,Principal principal,HttpServletResponse response){
		try {
//		    Boolean token=userDaoImpl.verifyOtpforOldEmail(re,verificationToken);
//		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
//			setCookieForLogin(response, token);
//		    if(token) {
			String newToken = userDaoImpl.UpdateUserPassword(re, verificationToken);
			return ResponseEntity.ok("passsword updated");

//		    }
			
//			return ResponseEntity.badRequest().body("not updated");
			
		}
		
		catch (ExpiredJwtException e) {
            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
    		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Exception occurred: " + e.getMessage());
        }
		catch (RuntimeException e) {
	        // This will catch "Supabase Auth Error" or "User not found"
	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	    }catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}

	@PutMapping("/UpdateEmail")
	public ResponseEntity<?> UpdateUserEmail(@RequestBody OtpVerificationRequestDTO re, @CookieValue(value  = "OtpVerifyToken", required = false) String verificationToken ,String oldEmail,HttpServletResponse response){
		try {
//		    Boolean token=userDaoImpl.verifyOtpforNewEmail(re,verificationToken);
////		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
////			setCookieForLogin(response, token);
//		    if(token) {
		    	String o=userDaoImpl.UpdateUserEmail(re, verificationToken, oldEmail);
//	        	setCookieForLogin(response, o);
				return ResponseEntity.ok("email updated");

//		    }
//			return ResponseEntity.badRequest().body("not updated");
			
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
