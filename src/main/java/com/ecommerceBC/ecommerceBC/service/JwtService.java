package com.ecommerceBC.ecommerceBC.service;

import java.util.Date;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.LongStream;

import javax.crypto.SecretKey;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;

@Service
public class JwtService {

    @Value("${security.jwt.secret-key}")
    private String secretKey;

     @Value("${security.jwt.token-expiration}")
    private Long tokenExpiration;

  
    private SecretKey getSigninKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }

   
    public String generateToken(Long userId, String rolId, String userName) {
        return Jwts.builder()
                .claims(Map.of("userId", userId.toString(), "rolId", rolId))
                .subject(userName)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + tokenExpiration))
                .signWith(getSigninKey())
                .compact();
    }

      public Boolean isTokenValid(String token) {
        try {
            Jwts.parser().verifyWith(getSigninKey()).build().parseSignedClaims(token);
            return true;
        } catch (JwtException e) {
            System.err.println("Token is invalid: " + e.getMessage());
            return false;
        } catch (Exception e) {
            System.err.println("Ocurrio un error inesperado: " + e.getMessage());
            return false;
        }
    }

      public <T> T extractClaims(String token, Function<Claims, T> resolver) {
        final Claims claims = Jwts.parser()
                .verifyWith(getSigninKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        return resolver.apply(claims);
    }

 
    public String extractUsername(String token) {
        return extractClaims(token, Claims::getSubject);
    }

    
    public String extractUserId(String token) {
        return extractClaims(token, claims -> claims.get("userId", String.class));
    }

    public String extractRolId(String token) {
        return extractClaims(token, claims -> claims.get("rolId", String.class));
    }

   
    public String extractRole(String token) {
        return extractClaims(token, claims -> claims.get("rolId", String.class));
    }

  
    public String extractEmail(String token) {
        return extractUsername(token);
    }

        public String refreshToken(String token) throws Exception {
        Claims claims;

        try {
            claims = Jwts.parser()
                    .verifyWith(getSigninKey())
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            throw new Exception("Token is expired " + e.getMessage());
        } catch (JwtException e) {
            throw new Exception("Token is invalid " + e.getMessage());
        } catch (Exception e) {
            throw new Exception("Server error " + e.getMessage());
        }

        return generateToken(Long.valueOf(claims.get("userId", String.class)), claims.get("rolId", String.class), claims.getSubject());
    }
}
