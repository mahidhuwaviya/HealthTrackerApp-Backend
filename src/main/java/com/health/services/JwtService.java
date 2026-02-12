package com.health.services;

import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	

	private String secretKey="";
	
	public JwtService() {
		try {
			KeyGenerator keyGen= KeyGenerator.getInstance("HmacSHA256");
			SecretKey sk= keyGen.generateKey();
			secretKey= Base64.getEncoder().encodeToString(sk.getEncoded());
		} catch (NoSuchAlgorithmException e) {
			// TODO Auto-generated catch block
			e.printStackTrace();
			
		}
	}

	public String generateToken(String UserName) {
		Map<String, Object> claims = new HashMap<>();
		
		
		return Jwts.builder()
				.claims()
				.add(claims)
				.subject(UserName)
				.issuedAt(new Date(System.currentTimeMillis()))
				.expiration(new Date(System.currentTimeMillis()+ 1000*60*60*24*7))
	            .and()
	            .signWith(getKey())
	            .compact();
	}

	private SecretKey getKey() {
		byte[] keyByte= Decoders.BASE64.decode(secretKey);
		return Keys.hmacShaKeyFor(keyByte);
	}

	public String extractUserName(String jwtToken) {
		return extractClaim(jwtToken,Claims::getSubject);
	}

	private <T> T extractClaim (String jwtToken, Function<Claims,T> claimResolver) {
		final Claims claims= extraxtAllClaims(jwtToken);
		return claimResolver.apply(claims);
	}

	private Claims extraxtAllClaims(String jwtToken) {
		return Jwts.parser()
				.verifyWith(getKey())
				.build()
				.parseSignedClaims(jwtToken)
				.getPayload();
				
	}

	public boolean validateToken(String jwtToken, UserDetails userDetails) {
		final String userName= extractUserName(jwtToken);
		return (userName.equals(userDetails.getUsername()) && !isTokenExpired(jwtToken));
	}
	private boolean isTokenExpired(String jwtToken) {
		return extractExpiration(jwtToken).before(new Date());
		
	}

	private Date extractExpiration(String jwtToken) {
		return extractClaim(jwtToken, Claims::getExpiration);
	}
	

}
