package com.money.service.impl;

import com.money.mapper.KnowledgeCategoryMapper;
import com.money.pojo.KnowledgeCategory;
import com.money.service.KnowledgeCategoryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class KnowledgeCategoryServiceImpl implements KnowledgeCategoryService {

    @Autowired
    private KnowledgeCategoryMapper categoryMapper;

    @Override
    public KnowledgeCategory insert(KnowledgeCategory category, Long userId) {
        if (category.getName() == null || category.getName().trim().length() == 0) {
            return null;
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        if (categoryMapper.countByName(userId, category.getName(), null) > 0) {
            return null;
        }
        category.setUserId(userId);
        categoryMapper.insert(category);
        return category;
    }

    @Override
    public List<KnowledgeCategory> findAll(Long userId) {
        return categoryMapper.findAll(userId);
    }

    @Override
    public boolean update(Long id, KnowledgeCategory category, Long userId) {
        if (category.getName() == null || category.getName().trim().length() == 0) {
            return false;
        }
        if (categoryMapper.findByIdAndUserId(id, userId) == null) {
            return false;
        }
        if (categoryMapper.countByName(userId, category.getName(), id) > 0) {
            return false;
        }
        if (category.getSort() == null) {
            category.setSort(0);
        }
        category.setId(id);
        category.setUserId(userId);
        return categoryMapper.update(category) > 0;
    }

    @Override
    public String delete(Long id, Long userId) {
        if (categoryMapper.findByIdAndUserId(id, userId) == null) {
            return "分类不存在";
        }
        if (categoryMapper.countArticle(id, userId) > 0) {
            return "分类下存在文章，不能删除";
        }
        categoryMapper.delete(id, userId);
        return null;
    }
}
