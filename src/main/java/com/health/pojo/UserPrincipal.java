package com.health.pojo;

import java.util.Collection;
import java.util.Collections;

import org.jspecify.annotations.Nullable;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Component;


public class UserPrincipal implements UserDetails {
	

	private UserInfo user;
	

	public UserPrincipal(UserInfo user) {
		super();
		this.user = user;
		 System.out.print(user); 
	
	}

	public UserPrincipal() {
		super();
	}

	@Override
	public Collection<? extends GrantedAuthority> getAuthorities() {
		return Collections.singleton( new SimpleGrantedAuthority(user.getRole()));
	}

	@Override
	public @Nullable String getPassword() {
		return user.getUserPasswordHash();
	}

	@Override
	public String getUsername() {
		return user.getUserEmail();
	}
	
	@Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return true;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return true;
    }

	
}
