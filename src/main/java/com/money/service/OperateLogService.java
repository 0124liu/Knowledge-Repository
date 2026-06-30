package com.money.service;

import com.money.pojo.KnowledgePageResult;

public interface OperateLogService {
    KnowledgePageResult findPage(Integer page, Integer size);
}
