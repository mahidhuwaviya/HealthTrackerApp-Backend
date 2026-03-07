package com.health.daoImpl;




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
import com.health.services.EmailService;
import com.health.services.JwtService;
import com.health.services.OtpJwtService;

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

    @Autowired
    private OtpJwtService otpJwtService;

    @Autowired
    private EmailService emailService;


   
    
    @Transactional
	@Override
	public String createUserAccount(@RequestBody UserInfoRequestDTO u) throws Exception {
	
//	    	System.out.println("user infor is::"+u);
	        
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
	        UserInfo user = new UserInfo(u.getUserName(),u.getUserEmail(),hashPass);
	        UserInfo savedUser = userRepo.save(user);
	
	        // 201 Created is the standard for new accounts
	        return jwtService.generateToken(savedUser.getUserEmail());	
	    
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
        System.out.println(u.getUserPasswordHash()+"jg999999999999000000000000000000");

        try {
            String hashPass = u.getUserPasswordHash();
            System.out.println(hashPass+u.getUserPasswordHash()+"jg999999999999000000000000000000");

            Authentication authentication = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(identifier, hashPass));
            System.out.println(hashPass+u.getUserPasswordHash()+"jg999999999999000000000000000000"+authentication);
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
	
			if(userRepo.findByUserEmail(userEmail).isPresent()) {
				String token = jwtService.generateToken(userEmail);
		        return token;
			}
			else if (userRepo.findByUserEmail(userEmail).isEmpty()) {
//				System.out.println("i ma herer "+ userEmail);
//				UserInfo newUser= new UserInfo();
//				newUser.setUserEmail(userEmail);
//				newUser.setUserName(userEmail.split("@")[0]);
//				newUser.setUserPasswordHash(outhSecretPasswordforNewUsers);
				UserInfoRequestDTO newUser= new UserInfoRequestDTO(userEmail.split("@")[0],userEmail,outhSecretPasswordforNewUsers);
				createUserAccount(newUser);
				String token = jwtService.generateToken(userEmail);
		        return token;
			}
	        throw new IllegalArgumentException( "SomeIssue Occure in OAuth");
		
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
	            throw new IllegalArgumentException("UserEmail Dosen't Exists");
	        }
		String otpToSend= otpJwtService.generateOtp();
		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
		emailService.sendOtpEmailForForgotPassword(req.getEmail(), otpToSend);
		return jwtTokentoSend;
		
	}
	@Override
	public String sendOtpforVerifyEmail(OtpVerificationRequestDTO req) throws Exception {
		 if (userRepo.findByUserEmail(req.getEmail()).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Exists");
	        }
		String otpToSend= otpJwtService.generateOtp();
		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
		emailService.sendOtpEmailForVerifyEmail(req.getEmail(), otpToSend);
		return jwtTokentoSend;
	}
	@Override
	public String sendOtpforVerifyNewEmail(OtpVerificationRequestDTO req) throws Exception {
		 if (userRepo.findByUserEmail(req.getEmail()).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Exists");
	        }
		String otpToSend= otpJwtService.generateOtp();
		String jwtTokentoSend=otpJwtService.createVerificationToken(req.getEmail(), otpToSend);
		emailService.sendOtpEmailForVerifyEmail(req.getEmail(), otpToSend);
		return jwtTokentoSend;
	}

	@Override
	public Boolean verifyOtp(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
		
		try {
	        otpJwtService.validateOtpToken(
	        		verificationToken, 
	            request.getEmail(), 
	            request.getOtp()
	            );
	        System.out.println(request+"kngs8888888888888888888888000000000000-----------------------------------------------------------------");
	        return true;

	        
//	        UserInfo user=  userRepo.findByUserEmail(request.email())
//	        		.orElseThrow(()->new IllegalAccessError());
//	        String passTpUpdate= passwordEncoder.encode(request.newPassword());
//	        user.setUserPasswordHash(passTpUpdate);
//	        userRepo.save(user);
//	        		jwtService.generateToken(user.getUserEmail());	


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

//	@Override
//	public Boolean verifyOtptoUpdateEmail(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
//		
//		try {
//	        otpJwtService.validateOtpToken(
//	        		verificationToken, 
//	            request.getEmail(), 
//	            request.getOtp()
//	            );
//	        System.out.println(request+"kngs8888888888888888888888000000000000-----------------------------------------------------------------");
//	        return true;
//
//	        
////	        UserInfo user=  userRepo.findByUserEmail(request.email())
////	        		.orElseThrow(()->new IllegalAccessError());
////	        String passTpUpdate= passwordEncoder.encode(request.newPassword());
////	        user.setUserPasswordHash(passTpUpdate);
////	        userRepo.save(user);
////	        		jwtService.generateToken(user.getUserEmail());	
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
	        System.out.println(user+"-----------------0000000000000000000");
	        user.setUserName(userName);
	        userRepo.saveAndFlush(user);
	        System.out.println(user+"-----------------0000000000000000000");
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
	public String UpdateUserEmail(OtpVerificationRequestDTO request,String verificationToken,String userOldEmail) throws Exception {
		
		try {
	        otpJwtService.validateOtpToken(
	        		verificationToken, 
	        		   request.getEmail(), 
	   	            request.getOtp()
	        );

	        
	        UserInfo user=  userRepo.findByUserEmail(userOldEmail)
	        		.orElseThrow(() -> new RuntimeException("User not found for: " +userOldEmail));
	        user.setUserEmail(request.getEmail());
	        System.out.println(user+"-----------------0000000000000000000");
	        userRepo.saveAndFlush(user);
	        System.out.println(user+"-----------------0000000000000000000");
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
	@Transactional
	@Override
	public String UpdateUserPassword(OtpVerificationRequestDTO request,String verificationToken) throws Exception {
		
		try {
	        otpJwtService.validateOtpToken(
	        		verificationToken, 
	        		   request.getEmail(), 
	   	            request.getOtp()
	        );

	        
	        UserInfo user=  userRepo.findByUserEmail(request.getEmail())
	        		.orElseThrow(() -> new RuntimeException("User not found for: " + request.getEmail()));
	        String passTpUpdate= passwordEncoder.encode(request.getPassword());
	        System.out.println(user+"-----------------0000000000000000000");
	        user.setUserPasswordHash(passTpUpdate);
	        userRepo.saveAndFlush(user);
	        System.out.println(user+"-----------------0000000000000000000");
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
