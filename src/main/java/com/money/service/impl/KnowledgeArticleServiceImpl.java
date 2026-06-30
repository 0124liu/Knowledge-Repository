package com.money.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.money.mapper.*;
import com.money.mq.KnowledgeArticleProducer;
import com.money.pojo.*;
import com.money.service.KnowledgeArticleService;
import com.money.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class KnowledgeArticleServiceImpl implements KnowledgeArticleService {

    @Autowired
    private KnowledgeArticleMapper articleMapper;
    @Autowired
    private KnowledgeCategoryMapper categoryMapper;
    @Autowired
    private KnowledgeTagMapper tagMapper;
    @Autowired
    private ArticleTagMapper articleTagMapper;
    @Autowired
    private FavoriteMapper favoriteMapper;
    @Autowired
    private ArticleStatusLogMapper statusLogMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;
    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    @Autowired
    private KnowledgeArticleProducer articleProducer;

    @Override
    @Transactional
    public KnowledgeArticle insert(KnowledgeArticle article, Long userId) {
        if (!checkArticle(article, userId)) {
            return null;
        }
        article.setUserId(userId);
        article.setStatus("DRAFT");
        articleMapper.insert(article);
        insertArticleTags(article.getId(), article.getTagIds());
        return article;
    }

    @Override
    @Transactional
    public boolean update(Long id, KnowledgeArticle article, Long userId) {
        KnowledgeArticle oldArticle = articleMapper.findByIdAndUserId(id, userId);
        if (oldArticle == null || !checkArticle(article, userId)) {
            return false;
        }
        article.setId(id);
        article.setUserId(userId);
        articleMapper.update(article);
        articleTagMapper.deleteByArticleId(id);
        insertArticleTags(id, article.getTagIds());
        stringRedisTemplate.delete(RedisKeyUtils.articleDetail(id));
        return true;
    }

    @Override
    @Transactional
    public boolean delete(Long id, Long userId) {
        KnowledgeArticle article = articleMapper.findByIdAndUserId(id, userId);
        if (article == null) {
            return false;
        }
        articleMapper.delete(id, userId);
        articleTagMapper.deleteByArticleId(id);
        favoriteMapper.deleteByArticleId(id);
        stringRedisTemplate.delete(RedisKeyUtils.articleDetail(id));
        stringRedisTemplate.opsForZSet().remove(RedisKeyUtils.hotArticle(userId), String.valueOf(id));
        return true;
    }

    @Override
    public KnowledgeArticle findById(Long id, Long userId) {
        String detailKey = RedisKeyUtils.articleDetail(id);
        try {
            String json = stringRedisTemplate.opsForValue().get(detailKey);
            if (json != null && json.length() > 0) {
                return objectMapper.readValue(json, KnowledgeArticle.class);
            }
        } catch (Exception e) {
            log.info("读取文章缓存失败 {}", e.getMessage());
        }

        KnowledgeArticle article = articleMapper.findByIdAndUserId(id, userId);
        if (article == null) {
            return null;
        }
        article.setTags(articleTagMapper.findTagsByArticleId(id));
        article.setFavorite(favoriteMapper.exists(userId, id) > 0);
        articleMapper.increaseViewCount(id, userId);
        article.setViewCount(article.getViewCount() == null ? 1L : article.getViewCount() + 1);
        stringRedisTemplate.opsForZSet().incrementScore(RedisKeyUtils.hotArticle(userId), String.valueOf(id), 1);
        try {
            stringRedisTemplate.opsForValue().set(detailKey, objectMapper.writeValueAsString(article), 30, TimeUnit.MINUTES);
        } catch (Exception e) {
            log.info("写入文章缓存失败 {}", e.getMessage());
        }
        return article;
    }

    @Override
    public KnowledgePageResult findPage(Long userId, String keyword, Long categoryId, Long tagId, String status, String orderBy, Integer page, Integer size) {
        if (page == null || page < 1) {
            page = 1;
        }
        if (size == null || size < 1 || size > 100) {
            size = 10;
        }
        Integer offset = (page - 1) * size;
        Long total = articleMapper.countPage(userId, keyword, categoryId, tagId, status);
        List<KnowledgeArticle> records = articleMapper.findPage(userId, keyword, categoryId, tagId, status, orderBy, offset, size);
        Long pages = total % size == 0 ? total / size : total / size + 1;
        return new KnowledgePageResult(page, size, total, pages, records);
    }

    @Override
    @Transactional
    public String publish(Long id, Long userId) {
        KnowledgeArticle article = articleMapper.findByIdAndUserId(id, userId);
        if (article == null) {
            return "文章不存在";
        }
        if (!"DRAFT".equals(article.getStatus())) {
            return "只有草稿文章可以发布";
        }
        articleMapper.publish(id, userId);
        ArticleStatusLog statusLog = new ArticleStatusLog();
        statusLog.setArticleId(id);
        statusLog.setUserId(userId);
        statusLog.setOldStatus("DRAFT");
        statusLog.setNewStatus("PUBLISHED");
        statusLog.setRemark("发布文章");
        statusLogMapper.insert(statusLog);
        stringRedisTemplate.delete(RedisKeyUtils.articleDetail(id));

        ArticlePublishMessage message = new ArticlePublishMessage();
        message.setMessageKey("ARTICLE_PUBLISHED_" + id + "_" + System.currentTimeMillis());
        message.setArticleId(id);
        message.setUserId(userId);
        message.setTitle(article.getTitle());
        message.setPublishedAt(LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")));
        articleProducer.sendArticlePublishedMessage(message);
        return null;
    }

    @Override
    @Transactional
    public String cancelPublish(Long id, Long userId) {
        KnowledgeArticle article = articleMapper.findByIdAndUserId(id, userId);
        if (article == null) {
            return "文章不存在";
        }
        if (!"PUBLISHED".equals(article.getStatus())) {
            return "只有已发布文章可以取消发布";
        }
        articleMapper.cancelPublish(id, userId);
        ArticleStatusLog statusLog = new ArticleStatusLog();
        statusLog.setArticleId(id);
        statusLog.setUserId(userId);
        statusLog.setOldStatus("PUBLISHED");
        statusLog.setNewStatus("DRAFT");
        statusLog.setRemark("取消发布");
        statusLogMapper.insert(statusLog);
        stringRedisTemplate.delete(RedisKeyUtils.articleDetail(id));
        stringRedisTemplate.opsForZSet().remove(RedisKeyUtils.hotArticle(userId), String.valueOf(id));
        return null;
    }

    @Override
    public List<KnowledgeArticle> hot(Long userId, Integer limit) {
        if (limit == null || limit < 1 || limit > 100) {
            limit = 10;
        }
        Set<String> members = stringRedisTemplate.opsForZSet().reverseRange(RedisKeyUtils.hotArticle(userId), 0, limit - 1);
        if (members == null || members.isEmpty()) {
            return new ArrayList<>();
        }
        List<Long> articleIds = new ArrayList<>();
        for (String member : members) {
            articleIds.add(Long.valueOf(member));
        }
        return articleMapper.findPublishedByIds(userId, articleIds);
    }

    private boolean checkArticle(KnowledgeArticle article, Long userId) {
        if (article.getTitle() == null || article.getTitle().trim().length() == 0) {
            return false;
        }
        if (article.getContent() == null || article.getContent().trim().length() == 0) {
            return false;
        }
        if (article.getTitle().length() > 200) {
            return false;
        }
        if (article.getSummary() != null && article.getSummary().length() > 500) {
            return false;
        }
        if (article.getCategoryId() != null && categoryMapper.findByIdAndUserId(article.getCategoryId(), userId) == null) {
            return false;
        }
        if (article.getTagIds() != null && !article.getTagIds().isEmpty()) {
            Integer tagCount = tagMapper.countByIds(userId, article.getTagIds());
            return tagCount == article.getTagIds().size();
        }
        return true;
    }

    private void insertArticleTags(Long articleId, List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return;
        }
        for (Long tagId : tagIds) {
            articleTagMapper.insert(articleId, tagId);
        }
    }
}
