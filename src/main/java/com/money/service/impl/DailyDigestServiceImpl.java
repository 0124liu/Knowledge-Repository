package com.money.service.impl;

import com.money.mapper.DailyDigestMapper;
import com.money.mapper.FavoriteMapper;
import com.money.mapper.KnowledgeArticleMapper;
import com.money.pojo.DailyDigest;
import com.money.pojo.KnowledgePageResult;
import com.money.service.DailyDigestService;
import com.money.utils.RedisKeyUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Service
public class DailyDigestServiceImpl implements DailyDigestService {

    @Autowired
    private DailyDigestMapper dailyDigestMapper;
    @Autowired
    private KnowledgeArticleMapper articleMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    @Override
    public DailyDigest generate(Long userId) {
        LocalDate today = LocalDate.now();
        String lockKey = RedisKeyUtils.digestLock(userId, today);
        String lockValue = UUID.randomUUID().toString();
        Boolean locked = stringRedisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, 30, TimeUnit.SECONDS);
        if (locked == null || !locked) {
            return null;
        }
        try {
            if (dailyDigestMapper.countByDate(userId, today) > 0) {
                return dailyDigestMapper.findByDate(userId, today);
            }
            DailyDigest digest = new DailyDigest();
            digest.setUserId(userId);
            digest.setDigestDate(today);
            digest.setNewArticleCount(articleMapper.countCreatedByDate(userId, today));
            digest.setUpdatedArticleCount(articleMapper.countUpdatedByDate(userId, today));
            digest.setPublishedArticleCount(articleMapper.countPublishedByDate(userId, today));
            digest.setFavoriteCount(favoriteMapper.countByDate(userId, today));
            List<String> titles = articleMapper.findTitlesByDate(userId, today);
            digest.setContent(buildContent(digest, titles));
            dailyDigestMapper.insert(digest);
            return digest;
        } finally {
            String value = stringRedisTemplate.opsForValue().get(lockKey);
            if (lockValue.equals(value)) {
                stringRedisTemplate.delete(lockKey);
            }
        }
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
        Long total = dailyDigestMapper.countPage(userId);
        List<DailyDigest> records = dailyDigestMapper.findPage(userId, offset, size);
        Long pages = total % size == 0 ? total / size : total / size + 1;
        return new KnowledgePageResult(page, size, total, pages, records);
    }

    @Override
    public DailyDigest findById(Long id, Long userId) {
        return dailyDigestMapper.findByIdAndUserId(id, userId);
    }

    private String buildContent(DailyDigest digest, List<String> titles) {
        StringBuilder content = new StringBuilder();
        content.append("今日新增文章：").append(digest.getNewArticleCount()).append("篇\n");
        content.append("今日更新文章：").append(digest.getUpdatedArticleCount()).append("篇\n");
        content.append("今日发布文章：").append(digest.getPublishedArticleCount()).append("篇\n");
        content.append("今日收藏文章：").append(digest.getFavoriteCount()).append("篇\n");
        content.append("今日文章标题：");
        if (titles == null || titles.isEmpty()) {
            content.append("暂无");
        } else {
            content.append(String.join("，", titles));
        }
        return content.toString();
    }
}
