package com.money.utils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;

import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌操作工具类
 */
public class JwtUtils {

    // 1. 定义密钥，与测试类中保持一致
    private static final String SECRET_KEY = "aXRoZWltYQ==";

    // 2. 定义过期时间：12小时 (毫秒)
    private static final long EXPIRATION_TIME = 12 * 3600 * 1000;

    /**
     * 生成 JWT 令牌
     *
     * @param claims 需要存入令牌的数据（如 id, username 等）
     * @return 生成的 JWT 字符串
     */
    public static String generateJwt(Map<String, Object> claims) {
        return Jwts.builder()
                .signWith(SignatureAlgorithm.HS256, SECRET_KEY) // 使用 HS256 算法和密钥签名
                .addClaims(claims) // 添加自定义数据
                .setExpiration(new Date(System.currentTimeMillis() + EXPIRATION_TIME)) // 设置过期时间
                .compact();
    }

    /**
     * 解析 JWT 令牌
     *
     * @param jwt 需要解析的 JWT 字符串
     * @return 解析出的 Claims 对象（包含数据）
     */
    public static Claims parseJwt(String jwt) {
        return Jwts.parser()
                .setSigningKey(SECRET_KEY) // 设置签名密钥
                .parseClaimsJws(jwt) // 解析令牌
                .getBody(); // 获取载荷部分
    }
}