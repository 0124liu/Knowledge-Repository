package com.money.service.impl;

import com.money.mapper.FavoriteMapper;
import com.money.mapper.KnowledgeArticleMapper;
import com.money.pojo.KnowledgeArticle;
import com.money.pojo.KnowledgePageResult;
import com.money.service.FavoriteService;
import com.money.utils.RedisKeyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class FavoriteServiceImpl implements FavoriteService {

    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private KnowledgeArticleMapper articleMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public String favorite(Long articleId, Long userId) {
        if (articleMapper.findByIdAndUserId(articleId, userId) == null) {
            return "文章不存在";
        }
        favoriteMapper.insert(userId, articleId);
        stringRedisTemplate.opsForSet().add(RedisKeyUtils.userFavorite(userId), String.valueOf(articleId));
        stringRedisTemplate.opsForHash().increment(RedisKeyUtils.articleStats(articleId), "favoriteCount", 1);
        return null;
    }

    @Override
    public void cancel(Long articleId, Long userId) {
        favoriteMapper.delete(userId, articleId);
        stringRedisTemplate.opsForSet().remove(RedisKeyUtils.userFavorite(userId), String.valueOf(articleId));
        stringRedisTemplate.opsForHash().increment(RedisKeyUtils.articleStats(articleId), "favoriteCount", -1);
    }

    @Override
    public KnowledgePageResult findPage(Long userId, Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        Integer offset = (page - 1) * size;
        Long total = favoriteMapper.countPage(userId);
        List<KnowledgeArticle> records = favoriteMapper.findPage(userId, offset, size);
        Long pages = total % size == 0 ? total / size : total / size + 1;
        return new KnowledgePageResult(page, size, total, pages, records);
    }
}
