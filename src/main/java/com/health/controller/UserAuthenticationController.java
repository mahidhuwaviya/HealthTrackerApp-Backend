package com.health.controller;

import java.io.IOException;
import java.security.Principal;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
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
import com.health.pojo.UserInfo;
import com.health.pojo.enums.getOtpType;
import com.health.services.OtpRateLimits;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")
public class UserAuthenticationController {
	
	@Autowired
	private UserInfoDaoImpl userDaoImpl;

	@Autowired
	private OtpRateLimits otpRateLimits;
	
	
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
		otpRateLimits.beforeVerifying(u.getEmail()); // outside try: a 429 must not become a 500
		try {
			// The emailed code must be checked here: it proves the person owns the address.
			String token= userDaoImpl.registerVerifiedUser(u.getEmail(), u.getOtp(), u.getPassword());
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

		}catch(BadCredentialsException e) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(e.getMessage());
		}catch(IllegalArgumentException e) {
			return ResponseEntity.badRequest().body("Exception occurred:"+e.getMessage());
			
		} catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	@PostMapping("/getOtp")
	public ResponseEntity<?> sendOtp(@RequestBody OtpVerificationRequestDTO req,HttpServletRequest request,HttpServletResponse response){
		if (req.getEmail() == null || req.getEmail().isBlank()) {
			return ResponseEntity.badRequest().body("Email is required");
		}
		// Each call emails a code through Supabase: limit it so nobody can burn the quota.
		otpRateLimits.beforeSending(req.getEmail(), request);
		try {

			if(getOtpType.ForgotPassword.equals(req.getVal())) {
			userDaoImpl.sendOtpforUpdatePassword(req);

//			setCookieForOtpForforgotPassword(response, token);
			return ResponseEntity.ok("Otp sent");
			}
			if(getOtpType.verifyEmail.equals(req.getVal())) {
				userDaoImpl.sendOtpforVerifyEmail(req);
//			setCookieForOtpForverifyemail(response, token);
			return ResponseEntity.ok("Otp sent");
				}
			if(getOtpType.UpdateEmail.equals(req.getVal())) {
				// req.getEmail() is the NEW address: it must not belong to an account yet.
				userDaoImpl.sendOtpforVerifyEmail(req);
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
		otpRateLimits.beforeVerifying(re.getEmail());
		try {
//		    Boolean token=userDaoImpl.verifyOtpforOldEmail(re,verificationToken);
//		    String token= userDaoImpl.checkUserCredentials(PasswordUpdatedUser);
//			setCookieForLogin(response, token);
//		    if(token) {
			userDaoImpl.UpdateUserPassword(re, verificationToken);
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
	public ResponseEntity<?> UpdateUserEmail(@RequestBody OtpVerificationRequestDTO re, Principal principal, HttpServletResponse response){
		// The account to change is always the logged-in user; any oldEmail query param is ignored.
		if (principal == null) {
			return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Please log in to change your email");
		}
		otpRateLimits.beforeVerifying(re.getEmail());
		try {
			String newToken = userDaoImpl.UpdateUserEmail(re, null, principal.getName());
			// The old session token is tied to the old email; issue a fresh one.
			setCookieForLogin(response, newToken);
			return ResponseEntity.ok("email updated");
		}
		catch (IllegalArgumentException e) {
			return ResponseEntity.badRequest().body(e.getMessage());
		}
		catch (Exception e) {
			e.printStackTrace();
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Exception occurred: " + e.getMessage());
		}
	}
	

}
