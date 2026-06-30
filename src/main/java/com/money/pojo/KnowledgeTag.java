package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgeTag {
    private Long id;
    private Long userId;
    private String name;
    private Long articleCount;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
