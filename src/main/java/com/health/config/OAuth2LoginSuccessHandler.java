package com.health.config;

import com.health.daoImpl.UserInfoDaoImpl;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler implements AuthenticationSuccessHandler {

    @Autowired
    @Lazy
    private UserInfoDaoImpl userDaoImpl;
    
    
    @Value("${app.oauth2.success.redirect.url}")
    private String successRedirectUrl;
    
    
   @Override
   public void onAuthenticationSuccess(HttpServletRequest request, HttpServletResponse response, 
                                    Authentication authentication) throws IOException, ServletException {
    
    OAuth2User principal = (OAuth2User) authentication.getPrincipal();
    String userEmail = principal.getAttribute("email");

    try {
        // 1. Generate the token
        String token = userDaoImpl.UserLoginUsingOauth(userEmail);
        
        // 2. SET THE SECURE COOKIE (Instead of putting it in the URL)
        Cookie jwtCookie = new Cookie("accessToken", token);
        jwtCookie.setHttpOnly(true);
        jwtCookie.setSecure(true); // Set to true in production with HTTPS
        jwtCookie.setPath("/");
        jwtCookie.setMaxAge(24 * 60 * 60); // 1 day
        response.addCookie(jwtCookie);

        // 3. Clear the temporary OAuth2 request cookie
        Cookie oauthCookie = new Cookie("oauth2_auth_request", "");
        oauthCookie.setPath("/");
        oauthCookie.setMaxAge(0);
        response.addCookie(oauthCookie);

        // 4. Redirect to dashboard WITHOUT the token in the URL
        response.sendRedirect(successRedirectUrl+"/dashboard");
    } catch (Exception e) {
        response.sendRedirect(successRedirectUrl+"/login?error=oauth_failed");
    }
}
}