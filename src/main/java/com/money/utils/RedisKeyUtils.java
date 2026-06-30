package com.money.utils;

import java.time.LocalDate;

public class RedisKeyUtils {

    private RedisKeyUtils() {
    }

    public static String articleDetail(Long articleId) {
        return "knowledge:article:detail:" + articleId;
    }

    public static String userFavorite(Long userId) {
        return "knowledge:user:favorite:" + userId;
    }

    public static String articleStats(Long articleId) {
        return "knowledge:article:stats:" + articleId;
    }

    public static String hotArticle(Long userId) {
        return "knowledge:article:hot:" + userId;
    }

    public static String digestLock(Long userId, LocalDate date) {
        return "knowledge:lock:digest:" + userId + ":" + date;
    }
}
