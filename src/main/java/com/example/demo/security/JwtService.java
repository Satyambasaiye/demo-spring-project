package com.example.demo.security;
 
import io.jsonwebtoken.Claims;

import io.jsonwebtoken.Jwts;

import org.springframework.beans.factory.annotation.Value;

import org.springframework.core.io.Resource;

import org.springframework.stereotype.Service;
 
import java.nio.charset.StandardCharsets;

import java.security.KeyFactory;

import java.security.PublicKey;

import java.security.spec.X509EncodedKeySpec;

import java.util.Base64;

import java.util.Date;

import java.util.function.Function;
 
@Service

public class JwtService {
 
    private final PublicKey publicKey;
 
    public JwtService(@Value("${jwt.public-key-location}") Resource publicKeyResource) throws Exception {

        String keyContent = new String(publicKeyResource.getInputStream().readAllBytes(), StandardCharsets.UTF_8)

                .replace("-----BEGIN PUBLIC KEY-----", "")

                .replace("-----END PUBLIC KEY-----", "")

                .replaceAll("\\s", "");
 
        byte[] decoded = Base64.getDecoder().decode(keyContent);

        X509EncodedKeySpec spec = new X509EncodedKeySpec(decoded);

        this.publicKey = KeyFactory.getInstance("RSA").generatePublic(spec);

    }
 
    public String extractUsername(String token) {

        return extractClaim(token, Claims::getSubject);

    }
 
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {

        final Claims claims = extractAllClaims(token);

        return claimsResolver.apply(claims);

    }
 
    public boolean isTokenValid(String token) {

        try {

            Claims claims = extractAllClaims(token);

            return claims.getExpiration() == null || !claims.getExpiration().before(new Date());

        } catch (Exception e) {

            return false;

        }

    }
 
    public Claims extractAllClaims(String token) {

        return Jwts.parser()

                .verifyWith(publicKey)

                .build()

                .parseSignedClaims(token)

                .getPayload();

    }

}

 