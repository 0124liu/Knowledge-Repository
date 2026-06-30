package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ArticlePublishMessage {
    private String messageKey;
    private Long articleId;
    private Long userId;
    private String title;
    private String publishedAt;
}
