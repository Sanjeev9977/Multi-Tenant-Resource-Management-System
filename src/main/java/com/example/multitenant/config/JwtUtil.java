package com.example.multitenant.config;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import javax.crypto.SecretKey;
import java.util.Date;
import java.nio.charset.StandardCharsets;
import java.util.Base64;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {

    private static final String SECRET_KEY =
            "bXktc3VwZXItc2VjdXJlLXN0YXRpYy1zZWNyZXQta2V5LWF0LWxlYXN0LTI1Ni1iaXRz";

    private static final SecretKey secretKey =
            Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET_KEY));

 
    public String generateToken(String username, String role, String tenant) {
        return Jwts.builder()
                .setSubject(username)
                .claim("role", role)
                .claim("tenant", tenant)  
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10))
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY)
                .compact();
    }

    public Claims validateToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(secretKey)
                .build()
                .parseClaimsJws(token)
                .getBody();
    }

    public Claims extractClaims(String token) {
        return validateToken(token);
    }
}
 