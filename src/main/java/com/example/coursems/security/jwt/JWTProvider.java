package com.example.coursems.security.jwt;

import com.example.coursems.exception.JWTException;
import com.example.coursems.security.principal.CustomUserDetails;
import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;


import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Date;


@Component
@Slf4j
public class JWTProvider {
    @Value("${jwt-secret}")
    private String jwtSecret;
    @Value("${jwt-expire}")
    private Long jwtExpire;
    @Value("${jwt-refresh-expire}")
    private Long jwtRefreshExpire;

    public String generateToken(String username) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        Instant now = Instant.now();

        return Jwts.builder()
                .subject(username)
                .issuedAt(Date.from(now))
                .signWith(key)
                .expiration(Date.from(now.plusMillis(jwtExpire)))
                .compact();
    }

    public boolean validToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        try {
            Jwts.parser().verifyWith(key).build().parseSignedClaims(token);
            return true;
        } catch (UnsupportedJwtException e) {
            log.error("Hệ thống không hỗ trợ bảo mật với jwt " + e.getMessage());
            throw new JWTException("Hệ thống không hỗ trợ bảo mật với jwt " + e.getMessage());
        } catch (ExpiredJwtException e) {
            log.error("Chuỗi JWT hết hạn " + e.getMessage());
            throw new JWTException("Chuỗi JWT hết hạn " + e.getMessage());
        } catch (MalformedJwtException e) {
            log.error("Chuỗi JWT không đúng " + e.getMessage());
            throw new JWTException("Chuỗi JWT không đúng " + e.getMessage());
        } catch (JwtException e) {
            log.error("Lỗi xử lý chuỗi JWT " + e.getMessage());
            throw new JWTException("Lỗi xử lý chuỗi JWT " + e.getMessage());
        } catch (Exception e) {
            log.error("Có lỗi xảy ra " + e.getMessage());
            throw new JWTException("Có lỗi xảy ra " + e.getMessage());
        }

    }

    public String getUsernameFromToken(String token) {
        SecretKey key = Keys.hmacShaKeyFor(jwtSecret.getBytes(StandardCharsets.UTF_8));
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload().getSubject();
    }

}