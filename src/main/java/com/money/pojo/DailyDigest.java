package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class DailyDigest {
    private Long id;
    private Long userId;
    private LocalDate digestDate;
    private Integer newArticleCount;
    private Integer updatedArticleCount;
    private Integer publishedArticleCount;
    private Integer favoriteCount;
    private String content;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
