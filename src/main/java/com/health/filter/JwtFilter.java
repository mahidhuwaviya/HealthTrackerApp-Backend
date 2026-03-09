package com.health.filter;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import com.health.services.JwtService;
import com.health.services.MyUserDetailsServices;

import io.jsonwebtoken.ExpiredJwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class JwtFilter extends OncePerRequestFilter {
	
    @Autowired
    private JwtService jwtService;
	
    @Autowired
    ApplicationContext context;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        
        String jwtToken = null;
        String userName = null;

        // 1. EXTRACT TOKEN FROM COOKIES
        // Instead of the Authorization header, we look for our "accessToken" cookie
        if (request.getCookies() != null) {
        	System.out.println("Authorization Header: " + request.getHeader("Authorization"));
            for (Cookie cookie : request.getCookies()) {
                if ("accessToken".equals(cookie.getName())) {
                    jwtToken = cookie.getValue();
                    break;
                }
            }
        }

        try {
            if (jwtToken != null) {
                // 2. EXTRACT USERNAME
                userName = jwtService.extractUserName(jwtToken);
            }

            if (userName != null && SecurityContextHolder.getContext().getAuthentication() == null) {
                
                UserDetails userDetails = context.getBean(MyUserDetailsServices.class).loadUserByUsername(userName);
                
                if (jwtService.validateToken(jwtToken, userDetails)) {
                    UsernamePasswordAuthenticationToken authToken = 
                            new UsernamePasswordAuthenticationToken(userDetails, null, userDetails.getAuthorities());
                    authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
                    SecurityContextHolder.getContext().setAuthentication(authToken);
                }
            }
        } catch (ExpiredJwtException e) {
            // This triggers the 401 response that your Frontend Interceptor is waiting for
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\": \"Session expired. Please log in again.\"}");
            return; 
        } catch (Exception e) {
            // Silently fail for other issues to avoid crashing the filter chain
        }
        
        filterChain.doFilter(request, response);
    }
}