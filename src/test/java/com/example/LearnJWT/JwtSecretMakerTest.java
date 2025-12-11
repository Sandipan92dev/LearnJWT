package com.example.LearnJWT;



import javax.crypto.SecretKey;
//import javax.xml.datatype.DatatypeConstants;

import org.junit.jupiter.api.Test;

//import io.jsonwebtoken.Claims;
//import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import jakarta.xml.bind.DatatypeConverter;

public class JwtSecretMakerTest {
	
	@Test
//	public void generateSecretKey() {
//		SecretKey key = Jwts.SIG.HS512.key().build();
//	}
    public void generateSecretKey() {
        SecretKey key = Keys.secretKeyFor(io.jsonwebtoken.SignatureAlgorithm.HS512);
//        System.out.println("Generated Secret Key: " + key);
        
     String  encodedKey =  DatatypeConverter.printHexBinary(key.getEncoded());
     System.out.println("Generated encodedKey Key: " + encodedKey);
    }
	
	
	


}
