package com.money.service.impl;

import com.money.mapper.KnowledgeTagMapper;
import com.money.pojo.KnowledgeTag;
import com.money.service.KnowledgeTagService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class KnowledgeTagServiceImpl implements KnowledgeTagService {

    @Autowired
    private KnowledgeTagMapper tagMapper;

    @Override
    public KnowledgeTag insert(KnowledgeTag tag, Long userId) {
        if (tag.getName() == null || tag.getName().trim().length() == 0) {
            return null;
        }
        if (tagMapper.countByName(userId, tag.getName(), null) > 0) {
            return null;
        }
        tag.setUserId(userId);
        tagMapper.insert(tag);
        return tag;
    }

    @Override
    public List<KnowledgeTag> findAll(Long userId) {
        return tagMapper.findAll(userId);
    }

    @Override
    public boolean update(Long id, KnowledgeTag tag, Long userId) {
        if (tag.getName() == null || tag.getName().trim().length() == 0) {
            return false;
        }
        if (tagMapper.findByIdAndUserId(id, userId) == null) {
            return false;
        }
        if (tagMapper.countByName(userId, tag.getName(), id) > 0) {
            return false;
        }
        tag.setId(id);
        tag.setUserId(userId);
        return tagMapper.update(tag) > 0;
    }

    @Override
    @Transactional
    public boolean delete(Long id, Long userId) {
        if (tagMapper.findByIdAndUserId(id, userId) == null) {
            return false;
        }
        tagMapper.deleteArticleTag(id, userId);
        tagMapper.delete(id, userId);
        return true;
    }
}
