package com.example.demo.common;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT工具类，用于生成和验证token
 */
@Component
public class JwtUtils {

    // 从配置文件中读取JWT密钥
    @Value("${jwt.secret:defaultSecretKeyForDevelopmentOnly}")
    private String jwtSecret;

    // 从配置文件中读取JWT过期时间（毫秒）
    @Value("${jwt.expiration:3600000}")  // 默认1小时
    private int jwtExpirationMs;
    
    // 用于HS512算法的安全密钥（懒加载）
    private SecretKey secretKey;
    
    // 获取或创建安全密钥
    private SecretKey getSecretKey() {
        if (secretKey == null) {
            // 使用配置文件中的密钥，如果长度不够则进行处理
            // 注意：HS512算法需要至少512位（64字节）的密钥
            if (jwtSecret != null && jwtSecret.length() >= 64) {
                // 密钥足够长，直接使用
                secretKey = Keys.hmacShaKeyFor(jwtSecret.getBytes());
            } else {
                // 密钥不够长，生成一个基于配置密钥的安全密钥
                // 这确保了即使配置文件中的密钥较短，也能生成一个安全的密钥
                try {
                    MessageDigest md = MessageDigest.getInstance("SHA-512");
                    byte[] keyBytes = md.digest(jwtSecret.getBytes(StandardCharsets.UTF_8));
                    secretKey = Keys.hmacShaKeyFor(keyBytes);
                } catch (NoSuchAlgorithmException e) {
                    // 如果SHA-512不可用，则回退到创建一个新的随机密钥
                    secretKey = Keys.secretKeyFor(SignatureAlgorithm.HS512);
                }
            }
        }
        return secretKey;
    }

    // 生成token
    public String generateToken(String username, Map<String, Object> claims) {
        // 当前时间
        Date now = new Date();
        // 过期时间
        Date expiryDate = new Date(now.getTime() + jwtExpirationMs);

        // 如果没有提供claims，创建一个新的
        if (claims == null) {
            claims = new HashMap<>();
        }

        // 设置默认的用户名claim
        claims.put("sub", username);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)  // 签发时间
                .setExpiration(expiryDate)  // 过期时间
                .signWith(getSecretKey(), SignatureAlgorithm.HS512)  // 签名算法和密钥
                .compact();
    }

    // 从token中获取用户名
    public String getUsernameFromToken(String token) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.getSubject();
    }

    // 验证token是否有效
    public boolean validateToken(String token) {
        try {
            Jwts.parserBuilder()
                    .setSigningKey(getSecretKey())
                    .build()
                    .parseClaimsJws(token);
            return true;
        } catch (SignatureException e) {
            // 签名错误
            System.out.println("Invalid JWT signature: " + e.getMessage());
        } catch (MalformedJwtException e) {
            // 无效的JWT
            System.out.println("Invalid JWT token: " + e.getMessage());
        } catch (ExpiredJwtException e) {
            // JWT过期
            System.out.println("JWT token is expired: " + e.getMessage());
        } catch (UnsupportedJwtException e) {
            // 不支持的JWT
            System.out.println("JWT token is unsupported: " + e.getMessage());
        } catch (IllegalArgumentException e) {
            // JWT claims为空
            System.out.println("JWT claims string is empty: " + e.getMessage());
        }
        return false;
    }

    // 从token中获取特定的claim
    public <T> T getClaimFromToken(String token, String claimName, Class<T> type) {
        Claims claims = Jwts.parserBuilder()
                .setSigningKey(getSecretKey())
                .build()
                .parseClaimsJws(token)
                .getBody();

        return claims.get(claimName, type);
    }
}