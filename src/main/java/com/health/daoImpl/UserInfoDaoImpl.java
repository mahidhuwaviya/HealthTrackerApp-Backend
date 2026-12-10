package com.health.daoImpl;




import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
//import org.springframework.web.cors.CorsConfigurationSource;
import com.health.dao.UserInfoDao;
import com.health.dto.OtpVerificationRequestDTO;
import com.health.dto.UserInfoRequestDTO;
import com.health.pojo.UserInfo;
import com.health.pojo.UserPrincipal;
import com.health.repo.UserInfoRepo;
import com.health.services.JwtService;
import com.health.services.SupabaseEmailService;

//import com.health.services.EmailService;
//import com.health.services.OtpJwtService;
//import com.health.services.SendGridEmailService;

import io.jsonwebtoken.ExpiredJwtException;

@Service
public class UserInfoDaoImpl implements UserInfoDao {
//
//	@Autowired
//    private  CorsConfigurationSource corsConfigurationSource;


	//would be in file
	@Value("${app.pepper}")
	private String pepper;
	
	@Value("${app.outhSecretPasswordforNewUsers}")
	private String outhSecretPasswordforNewUsers;
	    

    @Autowired
    private JwtService jwtService;
    
    @Autowired
    @Lazy
    private AuthenticationManager authenticationManager;
    
    @Autowired
    private UserInfoRepo userRepo;

    @Autowired
    @Lazy
    private PasswordEncoder passwordEncoder;

//    @Autowired
//    private OtpJwtService otpJwtService;

    @Autowired
    private SupabaseEmailService emailService;


   
    
    @Transactional
	@Override
	public String createUserAccount(@RequestBody UserInfoRequestDTO u) throws Exception {
	
//	    	System.out.println("user infor is::"+u);
			String cleanEmail = u.getUserEmail().trim();

	        // 1. Check if email exists (409 Conflict is better than 200)
	        if (userRepo.findByUserEmail(u.getUserEmail()).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Already Exists");
	        }
	
	        // 2. Defensive checks (400 Bad Request)
	        if (u.getUserEmail() == null || u.getUserEmail().isBlank()) {
	        	throw new IllegalArgumentException("Email is required");

	        }
//	        if (u.getUserName() == null || u.userName().isBlank()) {
//	            throw new IllegalArgumentException( "Username is required");
//	        }
	        if (u.getPassword() == null || u.getPassword().isBlank()) {
	            throw new IllegalArgumentException("Password is required");
	        }
	
	        // 3. Success Logic
	        String hashPass = passwordEncoder.encode(u.getPassword());
//	        System.out.println(hashPass+u.getPassword());
	        UserInfo user = new UserInfo(cleanEmail.split("@")[0],cleanEmail,hashPass);
	        UserInfo savedUser = userRepo.save(user);
	
	        // 201 Created is the standard for new accounts
	        return jwtService.generateToken(savedUser.getUserEmail());	
	    
	}

    /**
     * Email/password sign-up: verifies the OTP that was sent to the address
     * (getOtp with val=verifyEmail) before creating the account.
     */
    @Transactional
    public String createVerifiedUserAccount(OtpVerificationRequestDTO request) throws Exception {
        if (request.getEmail() == null || request.getEmail().isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }
        if (request.getOtp() == null || request.getOtp().isBlank()) {
            throw new IllegalArgumentException("Verification code is required");
        }
        String email = request.getEmail().trim();
        if (userRepo.findByUserEmail(email).isPresent()) {
            throw new IllegalArgumentException("UserEmail Already Exists");
        }
        if (!emailService.verifyEmailOtp(email, request.getOtp())) {
            throw new IllegalArgumentException("Invalid or expired verification code");
        }
        return createUserAccount(new UserInfoRequestDTO(email, request.getPassword()));
    }

    @Transactional
    @Override
    public Boolean DeleteUserAccount(String email) throws Exception {
        UserInfo user = userRepo.findByUserEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // This triggers:
        // 1. Delete all ExerciseEntries & MealEntries
        // 2. Delete all WorkoutSessions & DailyMealLogs
        // 3. Delete the UserProfileData
        // 4. Finally delete the UserInfo
        userRepo.delete(user); 
        return true;
        
    }

    @Override
    public String checkUserCredentials(@RequestBody UserInfo u) throws Exception {
        // 1. Determine the identifier (Email or Username)
        String identifier =u.getUserEmail() ;
                            

        if (identifier == null || identifier.isBlank()) {
            throw new IllegalArgumentException("Username or Email must be provided");
        }

        try {
            String hashPass = u.getUserPasswordHash();

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, hashPass));
            if (authentication.isAuthenticated()) {
                // 3. Get the principal and generate token 
                // We use the identifier from the authenticated principal to be safe
                UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
                
                // Generate token using the subject (could be email or username)
                return jwtService.generateToken(principal.getUsername());
            }
        } catch (AuthenticationException e) {
            // Catching specific Spring Security exceptions is better for debugging
        	System.out.println("Detailed Auth Error: " + e.getMessage());
            e.printStackTrace(); 
            throw new Exception("Invalid credentials 3: " + e.getMessage());
//            throw new Exception("Invalid credentials 3");
        }

        throw new Exception("Login Failed");
    }
	
	@Override // there is a alternate method
	public String UserLoginUsingOauth(String userEmail ) throws Exception{
		String cleanEmail = userEmail.trim();
	Optional<UserInfo> existingUser = userRepo.findByUserEmail(cleanEmail);
			if(existingUser.isPresent()) {
				String token = jwtService.generateToken(userEmail);
		        return token;
			}
//				System.out.println("i ma herer "+ userEmail);
//				UserInfo newUser= new UserInfo();
//				newUser.setUserEmail(userEmail);
//				newUser.setUserName(userEmail.split("@")[0]);
//				newUser.setUserPasswordHash(outhSecretPasswordforNewUsers);
				// Google users sign in through Google, so give each one a random password
				// nobody knows. (They can still set their own via Forgot Password.)
				UserInfoRequestDTO newUser= new UserInfoRequestDTO(cleanEmail,cleanEmail.split("@")[0],randomUnusablePassword());
				createUserAccount(newUser);
				String token = jwtService.generateToken(cleanEmail);
		        return token;
			
//	        throw new IllegalArgumentException( "SomeIssue Occure in OAuth");
		
	}

	private static final SecureRandom SECURE_RANDOM = new SecureRandom();

	/** 32 random bytes, Base64url (43 chars): never stored or shown anywhere. */
	static String randomUnusablePassword() {
		byte[] bytes = new byte[32];
		SECURE_RANDOM.nextBytes(bytes);
		return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
	}

	@Override
	public UserInfo getUserAccount(String userEmail) throws Exception {
		UserInfo user= userRepo.findByUserEmail(userEmail)
				.orElseThrow(()-> new IllegalArgumentException("No Acoount Found"+ userEmail));
	
		return user;
	}

	@Override
	public String sendOtpforUpdatePassword(OtpVerificationRequestDTO req) throws Exception {
		 if (!userRepo.findByUserEmail(req.getEmail()).isPresent()) {
	            throw new IllegalArgumentException("No account found with this email");
	        }
//		String otpToSend= otpJwtService.generateOtp();
//		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
		emailService.sendOtpEmailForForgotPassword(req.getEmail());
		return "email sent";
		
	}
	@Override
	public String sendOtpforVerifyEmail(OtpVerificationRequestDTO req) throws Exception {
		 if (userRepo.findByUserEmail(req.getEmail()).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Exists");
	        }
//		String otpToSend= otpJwtService.generateOtp();
//		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
		emailService.sendOtpEmailForVerifyEmailToNewEmails(req.getEmail());
		return "email sent";
	}
//	@Override
//	public String sendOtpforVerifyNewEmail(OtpVerificationRequestDTO req) throws Exception {
//		 if (userRepo.findByUserEmail(req.getEmail()).isPresent()) {
//	            throw new IllegalArgumentException("UserEmail Exists");
//	        }
////		String otpToSend= otpJwtService.generateOtp();
////		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
//		emailService.sendOtpEmailForVerifyEmailToNewEmails(req.getEmail());
//		return "email sent";
//	}
//
//	@Override
//	public Boolean verifyOtpforNewEmail(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
//		
//		try {
////	        otpJwtService.validateOtpToken(
////	        		verificationToken, 
////	            request.getEmail(), 
////	            request.getOtp()
////	            );
////			Boolean isVerified=emailService.verifyOtptoNew(request.getEmail(),request.getOtp());
//	        System.out.println(request+"kngs8888888888888888888888000000000000-----------------------------------------------------------------");
//	        return isVerified;
//
//	        
//
//
//	    } 
//		catch (ExpiredJwtException e) {
//            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
//            }
//           catch (RuntimeException e) {
//	        // This will catch "OTP has expired", "Invalid OTP", etc
//	    	e.printStackTrace();
//	    	throw new RuntimeException(e.getMessage());
////	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//	    }
//	}
//	@Override
//	public Boolean verifyOtpforOldEmail(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
//		
//		try {
//
//			Boolean isVerified=emailService.verifyOtptoOld(request.getEmail(),request.getOtp());
//	        System.out.println(request+"kngs8888888888888888888888000000000000-----------------------------------------------------------------");
//	        return isVerified;
//
//	       
//
//	    } 
//		catch (ExpiredJwtException e) {
//            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
//            }
//           catch (RuntimeException e) {
//	        // This will catch "OTP has expired", "Invalid OTP", etc
//	    	e.printStackTrace();
//	    	throw new RuntimeException(e.getMessage());
////	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
//	    }
//	}

	
	@Transactional
	@Override
	public Boolean UpdateUserName(String userEmail,String userName) throws Exception {
		
		try {
	        UserInfo user=  userRepo.findByUserEmail(userEmail)
	        		.orElseThrow(() -> new RuntimeException("User not found for: " + userEmail));
	        user.setUserName(userName);
	        userRepo.saveAndFlush(user);
            return true;

	    } 
		catch (ExpiredJwtException e) {
            // This is specifically where the 5-minute timeout is caught
            throw new RuntimeException("OTP has expired. Please request a new one.");
            }
           catch (RuntimeException e) {
	        // This will catch "OTP has expired", "Invalid OTP", etc
	    	e.printStackTrace();
	    	throw new RuntimeException(e.getMessage());
//	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	    }
	}
	@Transactional
	@Override
	public String UpdateUserEmail(OtpVerificationRequestDTO request,String verificationToken,String currentUserEmail) throws Exception {
		// currentUserEmail must come from the authenticated session, never from the request.
		if (currentUserEmail == null || currentUserEmail.isBlank()) {
			throw new IllegalArgumentException("Not logged in");
		}
		if (request.getEmail() == null || request.getEmail().isBlank()
				|| request.getOtp() == null || request.getOtp().isBlank()) {
			throw new IllegalArgumentException("New email and verification code are required");
		}
		String newEmail = request.getEmail().trim();
		if (newEmail.equalsIgnoreCase(currentUserEmail)) {
			throw new IllegalArgumentException("New email is the same as the current email");
		}
		if (userRepo.findByUserEmail(newEmail).isPresent()) {
			throw new IllegalArgumentException("This email is already in use");
		}

		// Proves the user owns the new address; throws on a wrong or expired code.
		if (!emailService.verifyEmailOtp(newEmail, request.getOtp())) {
			throw new IllegalArgumentException("Invalid or expired verification code");
		}

		UserInfo user = userRepo.findByUserEmail(currentUserEmail)
				.orElseThrow(() -> new IllegalArgumentException("Account not found"));
		user.setUserEmail(newEmail);
		userRepo.saveAndFlush(user);
		return jwtService.generateToken(user.getUserEmail());
	}
	@Transactional
	@Override
	public String UpdateUserPassword(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
		
		try {
//	        otpJwtService.validateOtpToken(
//	        		verificationToken, 
//	        		   request.getEmail(), 
//	   	            request.getOtp()
//	        );
			Boolean isVerified=emailService.verifyOtptoOld(request.getEmail(),request.getOtp());
			if (!Boolean.TRUE.equals(isVerified)) {
				throw new RuntimeException("Invalid OTP code");
			}

	        
	        UserInfo user=  userRepo.findByUserEmail(request.getEmail())
	        		.orElseThrow(() -> new RuntimeException("User not found for: " + request.getEmail()));
	        String passTpUpdate= passwordEncoder.encode(request.getPassword());
	        user.setUserPasswordHash(passTpUpdate);
	        userRepo.saveAndFlush(user);
	        return jwtService.generateToken(user.getUserEmail());	


	    } 
		catch (ExpiredJwtException e) {
            // This is specifically where the 5-minute timeout is caught
            throw new RuntimeException("OTP has expired. Please request a new one.");
            }
           catch (RuntimeException e) {
	        // This will catch "OTP has expired", "Invalid OTP", etc
	    	e.printStackTrace();
	    	throw new RuntimeException(e.getMessage());
//	        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
	    }
	}

}
