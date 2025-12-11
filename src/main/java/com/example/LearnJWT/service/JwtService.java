package com.example.LearnJWT.service;

import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;

import javax.crypto.SecretKey;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwt;
//import io.jsonwebtoken.claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {
    private static final String SECRET = "8CE775F2C4AE155120A38B03BE307A0F156F5DBF1E59F4464AD3814DB8FB79F2E8184F4C2D67CE4126714BD873E79946C503546F1AA4DB53DC6316C51CD56AB0";
    private static final long VALIDITY = TimeUnit.MINUTES.toMillis(30);

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>(); 
        claims.put("iss", "https://www.google.com/");

        return Jwts.builder()
                .setClaims(claims) 
                .setSubject(userDetails.getUsername()) 
                .setIssuedAt(Date.from(Instant.now())) 
                .setExpiration(Date.from(Instant.now().plusMillis(VALIDITY))) // Set expiration
                .signWith(generateKey()) // Signing key
                .compact(); // Generate token
    }

    private SecretKey generateKey() {
        byte[] decodeKey = Base64.getDecoder().decode(SECRET);
        return Keys.hmacShaKeyFor(decodeKey);
    }
    
	// its for get the username from JwtAuthenticationFilter.java file
    
    public String extractUsername(String jwt) {
        Claims claims = getClaims(jwt);
        return claims.getSubject(); // Extract and return the subject
    }
    
    private Claims getClaims(String jwt) {
    	return Jwts.parserBuilder() // Create a parser builder
                .setSigningKey(generateKey()) // Set the signing key
                .build() // Build the parser
                .parseClaimsJws(jwt) // Parse the JWT and get JWS (JSON Web Signature)
                .getBody(); // Extract the claims from the JWS
    	
    }
    
    public boolean isTokenValid(String jwt) {
    	Claims claims = getClaims(jwt);
    	return claims.getExpiration().after(Date.from(Instant.now()));  // check the token is not expire
    }

	
}
