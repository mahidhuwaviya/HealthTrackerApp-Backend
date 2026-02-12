package com.health.util;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

@Component
public class CookieUtils {

    public void setJwtCookie(HttpServletResponse response, String token) {
        Cookie cookie = new Cookie("accessToken", token);
        cookie.setHttpOnly(true);   // Prevents JavaScript from reading the token (XSS Protection)
        cookie.setSecure(false);    // Set to TRUE in production (requires HTTPS)
        cookie.setPath("/");        // Available for all API routes
        cookie.setMaxAge(7* 24 * 60 * 60); // 1 day expiration
        // cookie.setAttribute("SameSite", "Strict"); // Protects against CSRF
        response.addCookie(cookie);
    }

    public void clearJwtCookie(HttpServletResponse response) {
        Cookie cookie = new Cookie("accessToken", null);
        cookie.setHttpOnly(true);
        cookie.setPath("/");
        cookie.setMaxAge(0); // Immediately expires the cookie
        response.addCookie(cookie);
    }
}