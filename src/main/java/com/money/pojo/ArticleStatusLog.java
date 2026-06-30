package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticleStatusLog {
    private Long id;
    private Long articleId;
    private Long userId;
    private String oldStatus;
    private String newStatus;
    private String remark;
    private LocalDateTime createdAt;
}
