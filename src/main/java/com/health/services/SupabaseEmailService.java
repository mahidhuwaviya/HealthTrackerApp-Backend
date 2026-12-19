package com.health.services;

import java.util.HashMap;
import java.util.Map;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class SupabaseEmailService {

    @Value("${supabase.url}") // Put your project URL in application.properties
    private String supabaseBaseUrl;
    
    @Value("${supabase.anon.key}")
    private String supabaseKey;

//    public void sendOtpEmailForVerifyEmailToOldEmails(String email) {
//        // Construct the full URL for OTP
//        String otpUrl = supabaseBaseUrl + "/auth/v1/otp";
//        
//        RestTemplate restTemplate = new RestTemplate();
//
//        // Prepare Headers
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.set("apikey", supabaseKey);
//        headers.set("Authorization", "Bearer " + supabaseKey);
//
//        // Prepare Body (Corrected: Use .put instead of .add)
//        Map<String, Object> body = new HashMap<>();
//        body.put("email", email);
//        body.put("type", "recovery");
//        body.put("create_user", false); // false for password reset, true for signup
//
//        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
//
//        try {
//            ResponseEntity<String> response = restTemplate.postForEntity(otpUrl, request, String.class);
//            System.out.println("Supabase OTP Response: " + response.getStatusCode());
//        } catch (Exception e) {
//            throw new RuntimeException("Supabase Auth Error: " + e.getMessage());
//        }
//    }
    
    public void sendOtpEmailForVerifyEmailToNewEmails(String email) {
        // Construct the full URL for OTP
        String otpUrl = supabaseBaseUrl + "/auth/v1/otp";
        
        RestTemplate restTemplate = new RestTemplate();

        // Prepare Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", supabaseKey);
        headers.set("Authorization", "Bearer " + supabaseKey);

        // Prepare Body (Corrected: Use .put instead of .add)
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("create_user", true); 
        body.put("type", "signup"); // false for password reset, true for signup

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(otpUrl, request, String.class);
            System.out.println("Supabase OTP Response: " + response.getStatusCode());
        } catch (Exception e) {
            // Don't let the API answer "Otp sent" when no email went out.
            System.err.println("Error calling Supabase Auth: " + e.getMessage());
            throw new RuntimeException("Could not send the verification email. Please try again.");
        }
    }
//    
//    public void sendOtpEmailForForgotPassword(String email) {
//        // Construct the full URL for OTP
//        String otpUrl = supabaseBaseUrl + "/auth/v1/otp";
//        
//        RestTemplate restTemplate = new RestTemplate();
//
//        // Prepare Headers
//        HttpHeaders headers = new HttpHeaders();
//        headers.setContentType(MediaType.APPLICATION_JSON);
//        headers.set("apikey", supabaseKey);
//        
//        headers.set("Authorization", "Bearer " + supabaseKey);
//
//        // Prepare Body (Corrected: Use .put instead of .add)
//        Map<String, Object> body = new HashMap<>();
//        body.put("email", email);
//        body.put("type", "recovery");
//
//        body.put("create_user", false); // false for password reset, true for signup
//
//        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);
//
//        try {
//            ResponseEntity<String> response = restTemplate.postForEntity(otpUrl, request, String.class);
//            System.out.println("Supabase OTP Response: " + response.getStatusCode());
//        } catch (Exception e) {
//        	throw new RuntimeException("Supabase Auth Error: " + e.getMessage());        }
//    }
//    
   public void sendOtpEmailForForgotPassword(String email) {
    String otpUrl = supabaseBaseUrl + "/auth/v1/otp";
    RestTemplate restTemplate = new RestTemplate();

    HttpHeaders headers = new HttpHeaders();
    headers.setContentType(MediaType.APPLICATION_JSON);
    headers.set("apikey", supabaseKey);
    headers.set("Authorization", "Bearer " + supabaseKey);

    Map<String, Object> body = new HashMap<>();
    body.put("email", email.trim()); // Always trim
    body.put("type", "recovery"); 
    
    // Setting this to true temporarily can help bypass the 
    // "Signups not allowed" error if the user isn't in Supabase's auth table yet.
    body.put("create_user", true); 

    HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

    try {
        ResponseEntity<String> response = restTemplate.postForEntity(otpUrl, request, String.class);
        System.out.println("Supabase OTP Response: " + response.getStatusCode());
    } catch (Exception e) {
        throw new RuntimeException("Supabase Auth Error: " + e.getMessage());
    }
}
    public boolean verifyOtptoOld(String email, String token) {
        // Construct the full URL for Verification
        String verifyUrl = supabaseBaseUrl + "/auth/v1/verify";
        
        RestTemplate restTemplate = new RestTemplate();

        // Prepare Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", supabaseKey);
        headers.set("Authorization", "Bearer " + supabaseKey);

        // Prepare Body
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("token", token);
        body.put("type", "recovery"); // Use "recovery" for forgot password, "signup" for new users

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(verifyUrl, request, String.class);
            
            // If Supabase returns 200/201, the OTP is correct!
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Supabase OTP Verified successfully for: " + email);
                return true;
            }
        } catch (Exception e) {
            throw new RuntimeException("Supabase Auth Error: " + e.getMessage());
        }
        return false;
    }
    
    /**
     * Verifies an email OTP sent via /auth/v1/otp. Type "email" accepts both
     * first-time (signup confirmation) and repeat (magic link) codes.
     * Throws on an invalid or expired code.
     */
    public boolean verifyEmailOtp(String email, String token) {
        String verifyUrl = supabaseBaseUrl + "/auth/v1/verify";
        RestTemplate restTemplate = new RestTemplate();

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", supabaseKey);
        headers.set("Authorization", "Bearer " + supabaseKey);

        Map<String, Object> body = new HashMap<>();
        body.put("email", email.trim());
        body.put("token", token.trim());
        body.put("type", "email");

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(verifyUrl, new HttpEntity<>(body, headers), String.class);
            return response.getStatusCode().is2xxSuccessful();
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid or expired verification code");
        }
    }

    public boolean verifyOtptoNew(String email, String token) {
        // Construct the full URL for Verification
        String verifyUrl = supabaseBaseUrl + "/auth/v1/verify";
        
        RestTemplate restTemplate = new RestTemplate();

        // Prepare Headers
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        headers.set("apikey", supabaseKey);
        headers.set("Authorization", "Bearer " + supabaseKey);

        // Prepare Body
        Map<String, Object> body = new HashMap<>();
        body.put("email", email);
        body.put("token", token);
        body.put("type", "signup"); // Use "recovery" for forgot password, "signup" for new users

        HttpEntity<Map<String, Object>> request = new HttpEntity<>(body, headers);

        try {
            ResponseEntity<String> response = restTemplate.postForEntity(verifyUrl, request, String.class);
            
            // If Supabase returns 200/201, the OTP is correct!
            if (response.getStatusCode().is2xxSuccessful()) {
                System.out.println("Supabase OTP Verified successfully for: " + email);
                return true;
            }
        } catch (Exception e) {
            throw new RuntimeException("Supabase Auth Error: " + e.getMessage());
        }
        return false;
    }
    
//  public void sendOtpEmailForVerifyEmail(String to, String otp ) {
//  SimpleMailMessage message = new SimpleMailMessage();
//  message.setTo(to);
//  message.setSubject("Your HealthTrack Verification Code");
//  message.setText("Use this code to verify your email: " + otp);
//  mailSender.send(message);
//}
//public void sendOtpEmailForForgotPassword(String to, String otp ) {
//  SimpleMailMessage message = new SimpleMailMessage();
//  message.setTo(to);
//  message.setSubject("Your HealthTrack Verification Code");
//  message.setText("Use this code to update your password: " + otp);
//  mailSender.send(message);
//}
}