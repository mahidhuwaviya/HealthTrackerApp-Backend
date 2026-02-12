package com.health.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.health.pojo.UserPrincipal;
import com.health.repo.UserInfoRepo;

@Service
public class MyUserDetailsServices implements UserDetailsService {

	@Autowired 
	private UserInfoRepo userRepo;
	
	
	
	@Override
	public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
	    return userRepo.findByUserEmail(input)
	            .or(() -> userRepo.findByUserName(input)) // Fallback to Username if Email fails
	            .map(UserPrincipal::new)
	            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + input));
	}
	
//	@Override
//	public UserDetails loadUserByUsername(String input) throws UsernameNotFoundException {
//	
//		UserInfo user = userRepo.findByUserEmail(input)
//	            .orElseThrow(() -> new UsernameNotFoundException("User not found"));
//	     
//		return new UserPrincipal(user);
//
//	}

}
