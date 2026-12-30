// JwtService.java
package com.poly.authservice.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import javax.crypto.SecretKey;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class JwtService {

    @Value("${spring.app.secretkey}")
    private String secretKey;

    @Value("${spring.app.expiration}")
    private long expiration;

    // Forge et signe le jeton : sub = username, claims privés = roles + etudiantId
    public String generateToken(String username, List<String> roles, Long etudiantId) {
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", roles);
        if (etudiantId != null) {
            claims.put("etudiantId", etudiantId);
        }

        return Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(new Date(System.currentTimeMillis()))
                .expiration(new Date(System.currentTimeMillis() + expiration))
                .signWith(getSigningKey())
                .compact();
    }

    // Clé Base64 -> SecretKey (HS256 si la clé fait 256 bits ou plus)
    private SecretKey getSigningKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}