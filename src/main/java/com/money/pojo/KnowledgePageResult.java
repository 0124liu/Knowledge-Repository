package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class KnowledgePageResult {
    private Integer page;
    private Integer size;
    private Long total;
    private Long pages;
    private List<?> records;
}
