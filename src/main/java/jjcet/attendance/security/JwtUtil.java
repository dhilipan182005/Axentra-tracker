/*
 * Decompiled with CFR 0.152.
 * 
 * Could not load the following classes:
 *  io.jsonwebtoken.Claims
 *  io.jsonwebtoken.ExpiredJwtException
 *  io.jsonwebtoken.JwtException
 *  io.jsonwebtoken.Jwts
 *  io.jsonwebtoken.security.Keys
 *  org.springframework.beans.factory.annotation.Value
 *  org.springframework.http.HttpStatus
 *  org.springframework.security.core.userdetails.UserDetails
 *  org.springframework.stereotype.Component
 */
package jjcet.attendance.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.function.Function;
import javax.crypto.SecretKey;
import jjcet.attendance.exception.CustomException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

@Component
public class JwtUtil {
    @Value(value="${jwt.secret}")
    private String secret;
    @Value(value="${jwt.expiration}")
    private long expiration;
    private static final String ISSUER = "attendance-system";

    private SecretKey getSignKey() {
        if (this.secret == null || this.secret.length() < 32) {
            throw new IllegalStateException("JWT secret must be at least 256 bits (32 chars)");
        }
        return Keys.hmacShaKeyFor((byte[])this.secret.getBytes(StandardCharsets.UTF_8));
    }

    public String generateToken(String userId, String role, Long teacherId) {
        HashMap<String, Object> claims = new HashMap<String, Object>();
        claims.put("role", role);
        if (teacherId != null) {
            claims.put("teacherId", teacherId);
        }
        return Jwts.builder().claims(claims).subject(userId).issuer(ISSUER).issuedAt(new Date()).expiration(new Date(System.currentTimeMillis() + this.expiration)).signWith((Key)this.getSignKey()).compact();
    }

    public String extractUserId(String token) {
        return this.extractClaim(token, Claims::getSubject);
    }

    public String extractRole(String token) {
        return this.extractClaim(token, claims -> (String)claims.get("role", String.class));
    }

    public Date extractExpiration(String token) {
        return this.extractClaim(token, Claims::getExpiration);
    }

    public <T> T extractClaim(String token, Function<Claims, T> resolver) {
        Claims claims = this.parseClaims(token);
        return resolver.apply(claims);
    }

    private Claims parseClaims(String token) {
        try {
            return (Claims)Jwts.parser().verifyWith(this.getSignKey()).requireIssuer(ISSUER).build().parseSignedClaims((CharSequence)token).getPayload();
        }
        catch (ExpiredJwtException e) {
            throw new CustomException("Token expired", HttpStatus.UNAUTHORIZED, "TOKEN_EXPIRED");
        }
        catch (JwtException | IllegalArgumentException e) {
            throw new CustomException("Invalid token", HttpStatus.UNAUTHORIZED, "INVALID_TOKEN");
        }
    }

    public boolean validateToken(String token, String userId) {
        try {
            Claims claims = this.parseClaims(token);
            return claims.getSubject().equalsIgnoreCase(userId) && !this.isExpired(claims);
        }
        catch (CustomException e) {
            return false;
        }
    }

    public boolean validateToken(String token, UserDetails userDetails) {
        try {
            Claims claims = this.parseClaims(token);
            return claims.getSubject().equalsIgnoreCase(userDetails.getUsername()) && !this.isExpired(claims);
        }
        catch (CustomException e) {
            return false;
        }
    }

    private boolean isExpired(Claims claims) {
        return claims.getExpiration().before(new Date());
    }
}
