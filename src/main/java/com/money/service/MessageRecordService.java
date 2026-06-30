package com.money.service;

import com.money.pojo.KnowledgePageResult;

public interface MessageRecordService {
    KnowledgePageResult findPage(Integer page, Integer size);
}
