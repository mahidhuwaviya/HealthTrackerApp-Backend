//package com.health.services;
//
//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.ExpiredJwtException;
//import io.jsonwebtoken.JwtException;
//import io.jsonwebtoken.Jwts;
//import io.jsonwebtoken.security.Keys;
//
//import org.springframework.beans.factory.annotation.Value;
//import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.stereotype.Service;
//
//import javax.crypto.SecretKey;
//import java.nio.charset.StandardCharsets;
//import java.util.Date;
//import java.util.Random;
//
//@Service
//public class OtpJwtService {
//	
//	private final SecretKey key;
//    private final PasswordEncoder OtpEncoder;
//
//    // Spring will inject both the secret from properties and the PasswordEncoder bean here
//    public OtpJwtService(
//            @Value("${app.outhSecretforOTP}") String secret, 
//            PasswordEncoder otpEncoder) {
//        
//        this.OtpEncoder = otpEncoder;
//        // Now secret is guaranteed to be not null
//        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
//    }
//    public String generateOtp() {
//        return String.format("%04d", new Random().nextInt(9999));
//    }
//
//    public String createVerificationToken(String email, String otp) {
//        String hashedOtp = OtpEncoder.encode(otp);
//
//        return Jwts.builder()
//                .subject(email)
//                .claim("otp", hashedOtp)
//                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 5)) // 5 Minutes
//                .signWith(key)
//                .compact();
//    }
//    public boolean validateOtpToken(String token, String email, String userInputOtp)throws Exception {
//        try {
//            Claims claims = Jwts.parser()
//                    .verifyWith(key) // Modern JJWT 0.12.x syntax
//                    .build()
//                    .parseSignedClaims(token)
//                    .getPayload();
//
//            // 1. Check if the email in the token matches the user's email
//            if (!claims.getSubject().equals(email)) {
//            	throw new RuntimeException("Token email does not match provided email");            }
//
//            // 2. Extract the hashed OTP from the claims
//            String hashedOtp = claims.get("otp", String.class);
//            if (!OtpEncoder.matches(userInputOtp, hashedOtp)) {
//                throw new RuntimeException("Invalid OTP code");
//            }
//            // 3. Check if the user's input matches the hash
//            return OtpEncoder.matches(userInputOtp, hashedOtp);
//        } catch (ExpiredJwtException e) {
//            // This is specifically where the 5-minute timeout is caught
//            throw new RuntimeException("OTP has expired. Please request a new one.");
//        } catch (JwtException | IllegalArgumentException e) {
//            // This catches tampering, wrong signatures, or malformed tokens
//            throw new RuntimeException("Invalid verification token");
//        }
//    }
//}
