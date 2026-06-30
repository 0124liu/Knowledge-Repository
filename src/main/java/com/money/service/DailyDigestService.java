package com.money.service;

import com.money.pojo.DailyDigest;
import com.money.pojo.KnowledgePageResult;

public interface DailyDigestService {
    DailyDigest generate(Long userId);

    KnowledgePageResult findPage(Long userId, Integer page, Integer size);

    DailyDigest findById(Long id, Long userId);
}
