package com.j2ee.paymentapplication.Security;

import com.j2ee.paymentapplication.models.Utilisateur;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.security.core.userdetails.UserDetails;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Function;

import static javax.crypto.Cipher.SECRET_KEY;


@Component
public class JwtUtil {

    private final SecretKey secretKey;
    private final String rawSecret;

    public JwtUtil(@Value("${jwt.secret}") String secret) {
        this.rawSecret = secret;
        this.secretKey = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
        System.out.println("🔐 [Init] Using secret key: " + secret); // Only for debugging
        System.out.println("🧠 [DEBUG] JwtUtil constructed with secret: " + secret);

    }

    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }

    public Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }

    private Claims extractAllClaims(String token) {
        try {
            System.out.println("🔍 [Verify] Validating token: " + token);
            return Jwts.parserBuilder()
                    .setSigningKey(secretKey)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
        } catch (JwtException e) {
            System.err.println("❌ [Error] Token validation failed: " + e.getMessage());
            throw e;
        }
    }

    private Boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }

    public String generateToken(UserDetails userDetails) {
        Map<String, Object> claims = new HashMap<>();
        String token = createToken(claims, userDetails.getUsername());
        System.out.println("✅ [Create] Generated token: " + token);
        return token;
    }
    public String generateTokenWithUserId(Utilisateur user) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("id", user.getId());  // ✅ Only added here
        return createToken(claims, user.getEmail());  // subject = email
    }

    private String createToken(Map<String, Object> claims, String subject) {
        return Jwts.builder()
                .setClaims(claims)
                .setSubject(subject)
                .setIssuedAt(new Date())
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 10)) // 10h
                .signWith(secretKey, SignatureAlgorithm.HS256)
                .compact();
    }

    public Boolean validateToken(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        System.out.println("👤 [validateToken] Token username: " + username);
        System.out.println("👤 [validateToken] UserDetails username: " + userDetails.getUsername());
        System.out.println("⏳ [validateToken] Token expired? " + isTokenExpired(token));

        boolean valid = username.equals(userDetails.getUsername()) && !isTokenExpired(token);
        System.out.println("✅ [validateToken] Final result: " + valid);

        return valid;
    }


}