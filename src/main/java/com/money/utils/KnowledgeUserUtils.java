package com.money.utils;

import io.jsonwebtoken.Claims;
import jakarta.servlet.http.HttpServletRequest;

public class KnowledgeUserUtils {

    private KnowledgeUserUtils() {
    }

    public static Long getLoginUserId(HttpServletRequest request) {
        String token = request.getHeader("X-Token");
        if (token == null || token.length() == 0) {
            token = request.getHeader("token");
        }
        if (token == null || token.length() == 0) {
            return null;
        }
        try {
            Claims claims = JwtUtils.parseJwt(token);
            Object id = claims.get("id");
            Long userId;
            if (id instanceof Number) {
                userId = ((Number) id).longValue();
            } else {
                userId = Long.valueOf(String.valueOf(id));
            }
            if (userId <= Integer.MAX_VALUE) {
                CurrentHolder.setCurrentId(userId.intValue());
            }
            return userId;
        } catch (Exception e) {
            return null;
        }
    }
}
