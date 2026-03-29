package com.farm.config;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

@Component
public class JwtUtil {
    @Value("${jwt.secret}") private String secret;
    @Value("${jwt.expiration}") private long expiration;
    private SecretKey getKey() { return Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8)); }
    public String generateToken(Long userId, String username, Integer role) {
        Map<String,Object> c = new HashMap<>();
        c.put("userId", userId); c.put("username", username); c.put("role", role);
        return Jwts.builder().setClaims(c).setSubject(username).setIssuedAt(new Date())
            .setExpiration(new Date(System.currentTimeMillis() + expiration))
            .signWith(getKey(), SignatureAlgorithm.HS256).compact();
    }
    public Claims parseToken(String t) { return Jwts.parserBuilder().setSigningKey(getKey()).build().parseClaimsJws(t).getBody(); }
    public boolean validateToken(String t) { try { parseToken(t); return true; } catch (JwtException e) { return false; } }
    public Long getUserId(String t) { return parseToken(t).get("userId", Long.class); }
    public Integer getRole(String t) { return parseToken(t).get("role", Integer.class); }
}
