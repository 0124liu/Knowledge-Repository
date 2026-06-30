package com.money.service;

import com.money.pojo.KnowledgePageResult;

public interface FavoriteService {
    String favorite(Long articleId, Long userId);

    void cancel(Long articleId, Long userId);

    KnowledgePageResult findPage(Long userId, Integer page, Integer size);
}
