package com.miyvtianjianh.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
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

    private final SecretKey accessKey;
    private final SecretKey refreshKey;
    private final long accessExpireSec;
    private final long refreshExpireSec;

    public JwtUtil(
            @Value("${jwt.access-secret}") String accessSecret,
            @Value("${jwt.refresh-secret}") String refreshSecret,
            @Value("${jwt.access-expire-seconds}") long accessExpireSec,
            @Value("${jwt.refresh-expire-seconds}") long refreshExpireSec) {
        this.accessKey = Keys.hmacShaKeyFor(accessSecret.getBytes(StandardCharsets.UTF_8));
        this.refreshKey = Keys.hmacShaKeyFor(refreshSecret.getBytes(StandardCharsets.UTF_8));
        this.accessExpireSec = accessExpireSec;
        this.refreshExpireSec = refreshExpireSec;
    }

    public String issueAccessToken(Long userId, TerminalType terminal) {
        return build(userId, terminal, accessKey, accessExpireSec);
    }

    public String issueRefreshToken(Long userId, TerminalType terminal) {
        return build(userId, terminal, refreshKey, refreshExpireSec);
    }

    public Claims parseAccessToken(String token) {
        return parse(token, accessKey);
    }

    public Claims parseRefreshToken(String token) {
        return parse(token, refreshKey);
    }

    public long getAccessExpireSec() {
        return accessExpireSec;
    }

    public long getRefreshExpireSec() {
        return refreshExpireSec;
    }

    private String build(Long userId, TerminalType terminal, SecretKey key, long expireSec) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("uid", userId);
        claims.put("term", terminal.name());
        long now = System.currentTimeMillis();
        return Jwts.builder()
                .claims(claims)
                .issuedAt(new Date(now))
                .expiration(new Date(now + expireSec * 1000))
                .signWith(key)
                .compact();
    }

    private Claims parse(String token, SecretKey key) {
        Jws<Claims> jws = Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
        return jws.getPayload();
    }
}