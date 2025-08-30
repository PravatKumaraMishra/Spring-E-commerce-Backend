package com.codewithmosh.store.services;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class JwtService {
    private static final long TOKEN_EXPIRATION = (24*60*60);
    public String generateToken(String email){
        return Jwts.builder()
                .subject(email)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + TOKEN_EXPIRATION * 1000))
                .signWith(Keys.hmacShaKeyFor("Weaksecrect".getBytes()))
                .compact();
    }
}
