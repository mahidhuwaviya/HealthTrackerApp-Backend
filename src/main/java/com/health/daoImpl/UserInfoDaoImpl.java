package com.health.daoImpl;



import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.RequestBody;
import com.health.dao.UserInfoDao;
import com.health.pojo.UserInfo;
import com.health.pojo.UserPrincipal;
import com.health.repo.UserInfoRepo;
import com.health.services.JwtService;

@Service
public class UserInfoDaoImpl implements UserInfoDao {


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
    private PasswordEncoder passwordEncoder;

  

    @Transactional
	@Override
	public String createUserAccount(@RequestBody UserInfo u) throws Exception {
	
//	    	System.out.println("user infor is::"+u);
	        
	        // 1. Check if email exists (409 Conflict is better than 200)
	        if (userRepo.findByUserEmail(u.getUserEmail()).isPresent()) {
	            throw new IllegalArgumentException("UserEmail Already Exists");
	        }
	
	        // 2. Defensive checks (400 Bad Request)
	        if (u.getUserEmail() == null || u.getUserEmail().isBlank()) {
	        	throw new IllegalArgumentException("Email is required");

	        }
	        if (u.getUserName() == null || u.getUserName().isBlank()) {
	            throw new IllegalArgumentException( "Username is required");
	        }
	        if (u.getUserPasswordHash() == null || u.getUserPasswordHash().isBlank()) {
	            throw new IllegalArgumentException("Password is required");
	        }
	
	        // 3. Success Logic
	        String hashPass = passwordEncoder.encode(u.getUserPasswordHash());
	        u.setUserPasswordHash(hashPass);
	        UserInfo savedUser = userRepo.save(u);
	
	        // 201 Created is the standard for new accounts
	        return jwtService.generateToken(savedUser.getUserEmail());	
	    
	}

	@Override
	public String checkUserCredentials(@RequestBody UserInfo u) throws Exception {
		 
			String identifier = (u.getUserEmail() != null && !u.getUserEmail().isBlank()) 
                    ? u.getUserEmail() 
                    : u.getUserName();

			if (identifier == null || identifier.isBlank()) {
			    throw new IllegalArgumentException ("UserEmail must be provided");
			}
			Authentication authentication= authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(identifier, u.getUserPasswordHash()));
			if(authentication.isAuthenticated()) {
				UserPrincipal principal = (UserPrincipal) authentication.getPrincipal();
				return jwtService.generateToken(principal.getUsername());
				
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
				UserInfo newUser= new UserInfo();
				newUser.setUserEmail(userEmail);
				newUser.setUserName(userEmail.split("@")[0]);
				newUser.setUserPasswordHash(outhSecretPasswordforNewUsers);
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
	
	
	        
//	        another logic if this was a highTraffic app 
//	         .orElseGet() to reduce database latency.
//		@Override
//	        public String UserLoginUsingOauth(String userEmail) throws Exception {
//	            // 1. Try to find the user first
//	            return userRepo.findByUserEmail(userEmail)
//	                .map(user -> jwtService.generateToken(user.getUserEmail())) // If found, just return token
//	                .orElseGet(() -> {
//	                    // 2. If not found, create them
//	                    UserInfo newUser = new UserInfo();
//	                    newUser.setUserEmail(userEmail);
//	                    newUser.setUserName(userEmail.split("@")[0]);
//	                    newUser.setUserPasswordHash(passwordEncoder.encode(outhSecretPasswordforNewUsers));
//	                    
//	                    userRepo.save(newUser); // Database UNIQUE constraint handles the "strictness"
//	                    return jwtService.generateToken(userEmail);
//	                });
//	        }
//	        
	



}
