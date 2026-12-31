package com.example.taskmonitor.service;

import com.example.taskmonitor.errs.CustomError;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import io.jsonwebtoken.SignatureAlgorithm;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {

    private final Key accessKey;
    private final Key refreshKey;
    private final long accessExpirationMs; // 1 day in milliseconds
    private final long refreshExpirationMs;

    public JwtService(@Value("${access.token.secret}") String accessSecret,
                      @Value("${access.token.expiration-ms}") long accessExpirationMs,
                      @Value("${refresh.token.secret}") String refreshSecret,
                      @Value("${refresh.token.expiration-ms}") long refreshExpirationMs
                      ) {
        this.accessKey = Keys.hmacShaKeyFor(accessSecret.getBytes());
        this.accessExpirationMs = accessExpirationMs;
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes());
        this.refreshExpirationMs = refreshExpirationMs;
    }

    public String generateToken(String name, String subject, String role) {
        Date now = new Date();
        long expirationMs;

        Key key;
        if (name.equals("accessToken")) {
            expirationMs = accessExpirationMs;
            key = accessKey;
        } else if (name.equals("refreshToken")) {
            expirationMs = refreshExpirationMs;
            key = refreshKey;
        } else {
            throw new CustomError("Invalid token name", 400);
        }

        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setSubject(subject)
                .claim("role", role)
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    public boolean isValidToken(String name, String token) {
        try {
            Key key;
            if (name.equals("accessToken")) {
                key = accessKey;
            } else if (name.equals("refreshToken")) {
                key = refreshKey;
            } else {
                throw new CustomError("Invalid token name", 400);
            }
            Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token);
            return true;
        } catch (JwtException e) {
            return false;
        }
    }

    public String decodeToken(String name, String token) {
        Claims claims = getClaims(name, token);
        return claims.getSubject();
    }

    public Claims getClaims(String name, String token) {
        Key key;

        if (name.equals("accessToken")) {
            key = accessKey;
        } else if (name.equals("refreshToken")) {
            key = refreshKey;
        } else {
            throw new CustomError("Invalid token name", 400);
        }

        return Jwts.parserBuilder()
                .setSigningKey(key)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

}
