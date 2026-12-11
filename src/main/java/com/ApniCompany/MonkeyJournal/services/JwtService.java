
package com.ApniCompany.MonkeyJournal.services;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

import org.springframework.beans.factory.annotation.Value;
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

    private String secretKey;

    // Generate secret key manually
    public static String generateSecretKey() {
        try {
            KeyGenerator keyGenerator =
                    KeyGenerator.getInstance("HmacSHA256");

            SecretKey key = keyGenerator.generateKey();

            return Base64.getUrlEncoder()
                    .withoutPadding()
                    .encodeToString(key.getEncoded());

        } catch (NoSuchAlgorithmException e) {
            throw new RuntimeException(e);
        }
    }

    // Constructor loads the existing secret key
    public JwtService(@Value("${jwt.secret}") String secret) {
        this.secretKey = secret;
    }

    // Get secret key
    public SecretKey getKey() {
        byte[] sk = Decoders.BASE64URL.decode(secretKey);
        return Keys.hmacShaKeyFor(sk);
    }

    // Generate JWT token
    public String generateToken(String username) {

        Map<String, Object> claims = new HashMap<>();

        return Jwts.builder()
                .claims()
                .subject(username)
                .add(claims)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + 1000L * 60 * 60))
                .and()
                .signWith(getKey())
                .compact();
    }

    // Extract username
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    // Extract claim
    private <T> T extractClaim(
            String token,
            Function<Claims, T> claimResolver) {

        final Claims claims = extractAllClaims(token);

        return claimResolver.apply(claims);
    }

    // Extract all claims
    private Claims extractAllClaims(String token) {
        return Jwts.parser()
                .verifyWith(getKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    // Validate token
    public boolean validateToken(
            String token,
            UserDetails userDetails) {

        if (token == null || userDetails == null) {
            return false;
        }

        try {
            String username = extractUsername(token);

            return username != null
                    && username.equals(userDetails.getUsername())
                    && userDetails.isEnabled()
                    && userDetails.isAccountNonLocked()
                    && userDetails.isAccountNonExpired()
                    && userDetails.isCredentialsNonExpired();

        } catch (io.jsonwebtoken.JwtException |
                 IllegalArgumentException e) {
            return false;
        }
    }

    // Run this method manually to generate a key
    public static void main(String[] args) {
        String secret = generateSecretKey();

        System.out.println("Generated Secret Key:");
        System.out.println(secret);
    }
}
