package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeArticle {
    private Long id;
    private Long userId;
    private Long categoryId;
    private String categoryName;
    private String title;
    private String summary;
    private String content;
    private String status;
    private Long viewCount;
    private Boolean favorite;
    private LocalDateTime favoriteAt;
    private LocalDateTime publishedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Integer deleted;
    private List<Long> tagIds;
    private List<KnowledgeTag> tags;
}
