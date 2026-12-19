package com.health.services;

//import java.security.NoSuchAlgorithmException;
//import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

//import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
	

	
	@Value("${app.secretkey}")
	private String secretKey;

	public String generateToken(String UserName) {
		Map<String, Object> claims = new HashMap<>();
		
		
		return Jwts.builder()
				.claims()
				.add(claims)
				.subject(UserName)
				.issuedAt(new Date(System.currentTimeMillis()))
				// Same lifetime as the accessToken cookie (1 day): a token copied out of the
				// browser shouldn't outlive the session by 6 days.
				.expiration(new Date(System.currentTimeMillis()+ 1000L*60*60*24))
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
