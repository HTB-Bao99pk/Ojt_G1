package com.group1.franchiseservice.common.security;

import com.group1.franchiseservice.model.entity.Account;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.Map;

@Service
public class JwtService {
    private final JwtProperties props;
    private final SecretKey key;

    public JwtService(JwtProperties props) {
        this.props = props;
        byte[] secretBytes = Decoders.BASE64URL.decode(props.secret());
        this.key = Keys.hmacShaKeyFor(secretBytes);
    }

    // Access Token (Ngắn hạn)
    public String generateAccessToken(Account user) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.accessTokenExpMinutes(), ChronoUnit.MINUTES);

        return Jwts.builder()
                .subject(user.getUsername())
                .claims(Map.of(
                        "uid", user.getId().toString(),
                        "role", user.getRole().name(),
                        "typ", "access" // Đánh dấu đây là access token
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    // Refresh Token (Dài hạn)
    public String generateRefreshToken(Account user, String jti) {
        Instant now = Instant.now();
        Instant exp = now.plus(props.refreshTokenExpDays(), ChronoUnit.DAYS);

        return Jwts.builder()
                .id(jti) // ID ngẫu nhiên của token (jwt id)
                .subject(user.getUsername())
                .claims(Map.of(
                        "uid", user.getId().toString(),
                        "typ", "refresh" // Đánh dấu là refresh token
                ))
                .issuedAt(Date.from(now))
                .expiration(Date.from(exp))
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }

    public Claims parseClaims(String token) {
        return Jwts.parser()
                .verifyWith(key)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }
}
