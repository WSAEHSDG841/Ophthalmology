package com.boai.ophthalmology.common.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import lombok.extern.slf4j.Slf4j;

import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * JWT 工具类
 *
 * @author Boai
 * @since 2024
 */
@Slf4j
public class JwtUtil {

    /**
     * 生成 Token
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param roleType 角色类型
     * @param secret   密钥
     * @param expire   过期时间（秒）
     * @return Token
     */
    public static String generateToken(Long userId, String username, Integer roleType, String secret, Long expire) {
        Date now = new Date();
        Date expiryDate = new Date(now.getTime() + expire * 1000);

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", userId);
        claims.put("username", username);
        claims.put("roleType", roleType);

        return Jwts.builder()
                .setClaims(claims)
                .setIssuedAt(now)
                .setExpiration(expiryDate)
                .signWith(SignatureAlgorithm.HS512, secret)
                .compact();
    }

    /**
     * 解析 Token
     *
     * @param token  Token
     * @param secret 密钥
     * @return Claims
     */
    public static Claims parseToken(String token, String secret) {
        try {
            return Jwts.parser()
                    .setSigningKey(secret)
                    .parseClaimsJws(token)
                    .getBody();
        } catch (Exception e) {
            log.error("解析 Token 失败：{}", e.getMessage());
            return null;
        }
    }

    /**
     * 验证 Token 是否有效
     *
     * @param token  Token
     * @param secret 密钥
     * @return 是否有效
     */
    public static boolean validateToken(String token, String secret) {
        try {
            Claims claims = parseToken(token, secret);
            if (claims == null) {
                return false;
            }
            // 检查是否过期
            Date expiration = claims.getExpiration();
            return expiration.after(new Date());
        } catch (Exception e) {
            log.error("验证 Token 失败：{}", e.getMessage());
            return false;
        }
    }

    /**
     * 从 Token 中获取用户ID
     *
     * @param token  Token
     * @param secret 密钥
     * @return 用户ID
     */
    public static Long getUserIdFromToken(String token, String secret) {
        Claims claims = parseToken(token, secret);
        if (claims == null) {
            return null;
        }
        Object userId = claims.get("userId");
        if (userId instanceof Integer) {
            return ((Integer) userId).longValue();
        }
        return (Long) userId;
    }

    /**
     * 从 Token 中获取用户名
     *
     * @param token  Token
     * @param secret 密钥
     * @return 用户名
     */
    public static String getUsernameFromToken(String token, String secret) {
        Claims claims = parseToken(token, secret);
        return claims != null ? (String) claims.get("username") : null;
    }

    /**
     * 从 Token 中获取角色类型
     *
     * @param token  Token
     * @param secret 密钥
     * @return 角色类型
     */
    public static Integer getRoleTypeFromToken(String token, String secret) {
        Claims claims = parseToken(token, secret);
        return claims != null ? (Integer) claims.get("roleType") : null;
    }

}
