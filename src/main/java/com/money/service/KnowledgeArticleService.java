package com.money.service;

import com.money.pojo.KnowledgeArticle;
import com.money.pojo.KnowledgePageResult;

import java.util.List;

public interface KnowledgeArticleService {
    KnowledgeArticle insert(KnowledgeArticle article, Long userId);

    boolean update(Long id, KnowledgeArticle article, Long userId);

    boolean delete(Long id, Long userId);

    KnowledgeArticle findById(Long id, Long userId);

    KnowledgePageResult findPage(Long userId, String keyword, Long categoryId, Long tagId, String status, String orderBy, Integer page, Integer size);

    String publish(Long id, Long userId);

    String cancelPublish(Long id, Long userId);

    List<KnowledgeArticle> hot(Long userId, Integer limit);
}
