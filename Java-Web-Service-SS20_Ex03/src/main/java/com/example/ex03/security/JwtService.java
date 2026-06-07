package com.example.ex03.security;

import com.example.ex03.entity.AppUser;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.security.Key;
import java.util.Date;

@Service
public class JwtService {
    private final Key key = Keys.hmacShaKeyFor("InventorySystemVerySecretKey32BytesLength!!".getBytes());

    // Access Token: 10 phút, Refresh Token: 3 ngày
    private final long ACCESS_TIME = 10 * 60 * 1000L;
    private final long REFRESH_TIME = 3L * 24 * 60 * 60 * 1000L;

    public String generateAccessToken(AppUser user) {
        return Jwts.builder().setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + ACCESS_TIME))
                .signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public String generateRefreshToken(AppUser user) {
        return Jwts.builder().setSubject(user.getUsername())
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + REFRESH_TIME))
                .signWith(key, SignatureAlgorithm.HS256).compact();
    }

    public String extractUsername(String token) {
        return Jwts.parserBuilder().setSigningKey(key).build().parseClaimsJws(token).getBody().getSubject();
    }
}