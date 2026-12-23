package com.health.daoImpl;




import java.security.SecureRandom;
import java.util.Base64;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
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
	        // 1. Defensive checks (400 Bad Request), before touching the values
	        if (u.getUserEmail() == null || u.getUserEmail().isBlank()) {
	        	throw new IllegalArgumentException("Email is required");
	        }
	        validatePassword(u.getPassword());
			String cleanEmail = u.getUserEmail().trim();

	        // 2. Check if email exists
	        if (userRepo.findByUserEmail(cleanEmail).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Already Exists");
	        }

	        // 3. Success Logic
	        String hashPass = passwordEncoder.encode(u.getPassword());
	        UserInfo user = new UserInfo(uniqueUserName(cleanEmail.split("@")[0]),cleanEmail,hashPass);
	        UserInfo savedUser = userRepo.save(user);

	        return jwtService.generateToken(savedUser.getUserEmail());
	}

	/**
	 * Email/password sign-up: the account is created only after the emailed code proves
	 * the person owns the address. Without this, anyone could register someone else's
	 * email and later read the data that person logs after signing in with Google.
	 */
	@Transactional
	public String registerVerifiedUser(String email, String otp, String password) throws Exception {
		if (email == null || email.isBlank()) {
			throw new IllegalArgumentException("Email is required");
		}
		if (otp == null || otp.isBlank()) {
			throw new IllegalArgumentException("Verification code is required");
		}
		validatePassword(password);
		String cleanEmail = email.trim();
		if (userRepo.findByUserEmail(cleanEmail).isPresent()) {
			throw new IllegalArgumentException("UserEmail Already Exists");
		}
		// Throws IllegalArgumentException on a wrong or expired code.
		if (!emailService.verifyEmailOtp(cleanEmail, otp)) {
			throw new IllegalArgumentException("Invalid or expired verification code");
		}
		return createUserAccount(new UserInfoRequestDTO(cleanEmail, password));
	}

	static final int MIN_PASSWORD_LENGTH = 6;
	// BCrypt only reads the first 72 bytes, and the pepper is appended after the password,
	// so long passwords would silently drop the pepper. Keep room for it.
	static final int MAX_PASSWORD_LENGTH = 40;

	static void validatePassword(String password) {
		if (password == null || password.isBlank()) {
			throw new IllegalArgumentException("Password is required");
		}
		if (password.length() < MIN_PASSWORD_LENGTH) {
			throw new IllegalArgumentException("Password must be at least " + MIN_PASSWORD_LENGTH + " characters");
		}
		if (password.getBytes(java.nio.charset.StandardCharsets.UTF_8).length > MAX_PASSWORD_LENGTH) {
			throw new IllegalArgumentException("Password must be at most " + MAX_PASSWORD_LENGTH + " characters");
		}
	}

	/** Usernames are unique; john@gmail.com and john@yahoo.com must not collide. */
	private String uniqueUserName(String base) {
		String name = (base == null || base.isBlank()) ? "user" : base;
		if (name.length() > 90) {
			name = name.substring(0, 90);
		}
		String candidate = name;
		while (userRepo.findByUserName(candidate).isPresent()) {
			candidate = name + "-" + java.util.UUID.randomUUID().toString().substring(0, 6);
		}
		return candidate;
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
            // The controller maps this to 401; never reveal which part was wrong.
            throw new BadCredentialsException("Invalid email or password");
        }

        throw new BadCredentialsException("Invalid email or password");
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

	/** 24 random bytes, Base64url (32 chars, within MAX_PASSWORD_LENGTH): never stored or shown anywhere. */
	static String randomUnusablePassword() {
		byte[] bytes = new byte[24];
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
		// Answer the same way whether or not the account exists, so this endpoint
		// can't be used to check which emails are registered. No email is sent
		// for an unknown address.
		if (!userRepo.findByUserEmail(req.getEmail()).isPresent()) {
			return "email sent";
		}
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
		
		String cleanName = userName == null ? "" : userName.trim();
		if (cleanName.isEmpty()) {
			throw new IllegalArgumentException("Username cannot be empty");
		}
		if (cleanName.length() > 100) {
			throw new IllegalArgumentException("Username must be at most 100 characters");
		}
        UserInfo user=  userRepo.findByUserEmail(userEmail)
        		.orElseThrow(() -> new IllegalArgumentException("User not found"));
        if (cleanName.equals(user.getUserName())) {
        	return true;
        }
        if (userRepo.findByUserName(cleanName).isPresent()) {
        	throw new IllegalArgumentException("That username is already taken");
        }
        user.setUserName(cleanName);
        userRepo.saveAndFlush(user);
        return true;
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
		
		// Check the new password before the code is spent, so a bad password doesn't burn the OTP.
		validatePassword(request.getPassword());
		try {
			Boolean isVerified=emailService.verifyOtptoOld(request.getEmail(),request.getOtp());
			if (!Boolean.TRUE.equals(isVerified)) {
				throw new RuntimeException("Invalid OTP code");
			}

	        
	        UserInfo user=  userRepo.findByUserEmail(request.getEmail())
	        		.orElseThrow(() -> new RuntimeException("Invalid OTP code")); // same as a wrong code: don't reveal which emails have accounts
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
