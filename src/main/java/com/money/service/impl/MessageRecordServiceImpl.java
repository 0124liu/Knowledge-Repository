package com.money.service.impl;

import com.money.mapper.MessageRecordMapper;
import com.money.pojo.KnowledgePageResult;
import com.money.pojo.MessageRecord;
import com.money.service.MessageRecordService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MessageRecordServiceImpl implements MessageRecordService {

    @Autowired
    private MessageRecordMapper messageRecordMapper;

    @Override
    public KnowledgePageResult findPage(Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        Integer offset = (page - 1) * size;
        Long total = messageRecordMapper.countPage();
        List<MessageRecord> records = messageRecordMapper.findPage(offset, size);
        Long pages = total % size == 0 ? total / size : total / size + 1;
        return new KnowledgePageResult(page, size, total, pages, records);
    }
}
