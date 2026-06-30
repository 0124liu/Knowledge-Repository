package com.money.service;

import com.money.pojo.KnowledgeTag;

import java.util.List;

public interface KnowledgeTagService {
    KnowledgeTag insert(KnowledgeTag tag, Long userId);

    List<KnowledgeTag> findAll(Long userId);

    boolean update(Long id, KnowledgeTag tag, Long userId);

    boolean delete(Long id, Long userId);
}
