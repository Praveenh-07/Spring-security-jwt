package com.java.springsecurity.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

@Service
public class JwtService {


    private String secretkey = "";
    private static final long accessExpiration = 1000 * 60 * 15;   // 15 minutes
    private static final long refreshExpiration = 1000 * 60 * 60 * 24 * 7; // 7 days


    public JwtService() {

        try {
        	//generate a key using algorithm
        	//Why HmacSHA256: Used for symmetric signing (same key for sign + verify) & Compatible with JWT HS256
            KeyGenerator keyGen = KeyGenerator.getInstance("HmacSHA256");
            // Generates a random secret key, Key size typically 256 bits
            SecretKey sk = keyGen.generateKey();
            //convert that key into string
            secretkey = Base64.getEncoder().encodeToString(sk.getEncoded());
        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    public String generateAccessToken(UserDetails userDetails) {
    	//Creates a container for custom JWT claims
        Map<String, Object> claims = new HashMap<>();
        //This map is for custom claims
        //custom claims (roles, email, etc.)
        claims.put("roles", userDetails.getAuthorities()
                .stream()
                .map(auth -> auth.getAuthority())
                .toList());
        //standard claims (sub, iat, exp)
        //Builder pattern used to assemble the token step by step
       return Jwts.builder()
    	        //Claims = data stored inside the token payload
    		   //Adds custom claims to JWT payload
		        .claims(claims)
		        //Identifies who the token belongs to
		        .subject(userDetails.getUsername())
		        //Timestamp when token was created
		        .issuedAt(new Date())
		        //Defines token lifetime
		        .expiration(new Date(System.currentTimeMillis() + accessExpiration))
		        //Returns SecretKey, Used to sign and later verify the token
		        //Symmetric signing algorithm
		        //Prevents token tampering
		        //If payload is changed → signature verification fails
		        .signWith(getKey(), Jwts.SIG.HS256)
		        //Builds the JWT
		        //Serializes it into a string
		        .compact();

    }
    
    public String generateRefreshToken(UserDetails userDetails) {
        
		return Jwts.builder()
				//Identifies the owner of the refresh token
                .subject(userDetails.getUsername())
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + refreshExpiration))
                //It allows you to distinguish token types.
                .claim("type", "refresh")
                //Uses the same secret key as access token
                .signWith(getKey(), Jwts.SIG.HS256)
                .compact();
    }
    
	public boolean isRefreshToken(String token) {
		try {
            Claims claims = extractAllClaims(token);
            return "refresh".equals(claims.get("type"));
        } catch (Exception e) {
            return false;
        }
	}

    private SecretKey getKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretkey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

    public String extractUserName(String token) {
        // extract the username from jwt token
        return extractClaim(token, Claims ->Claims.getSubject());
    }

    private <T> T extractClaim(String token, Function<Claims, T> claimResolver) {
        final Claims claims = extractAllClaims(token);
        return claimResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
    	//This parser is responsible for:
			//validating JWT structure
			//verifying signature
			//decoding claims
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                //Checks token format
                //Verifies signature using the provided key
                //Validates:expiration (exp), issued time (iat),Decodes payload
                .parseSignedClaims(token)
                //Extracts the Claims object, Claims = JWT payload
                .getPayload();
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        final String userName = extractUserName(token);
        return (userName.equals(userDetails.getUsername()) && !isTokenExpired(token));
    }

    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    private Date extractExpiration(String token) {
        return extractClaim(token, Claims -> Claims.getExpiration());
    }


    



}