package com.money.service;

import com.money.pojo.KnowledgeCategory;

import java.util.List;

public interface KnowledgeCategoryService {
    KnowledgeCategory insert(KnowledgeCategory category, Long userId);

    List<KnowledgeCategory> findAll(Long userId);

    boolean update(Long id, KnowledgeCategory category, Long userId);

    String delete(Long id, Long userId);
}
