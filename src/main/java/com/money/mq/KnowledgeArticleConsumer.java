package com.money.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.money.constant.MqTopicConstants;
import com.money.mapper.MessageRecordMapper;
import com.money.pojo.ArticlePublishMessage;
import com.money.pojo.MessageRecord;
import com.money.utils.RedisKeyUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@ConditionalOnProperty(name = "knowledge.rocketmq.consumer-enabled", havingValue = "true")
public class KnowledgeArticleConsumer {

    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();
    @Autowired
    private MessageRecordMapper messageRecordMapper;
    @Autowired
    private StringRedisTemplate stringRedisTemplate;

    public void consume(String body) {
        ArticlePublishMessage message = null;
        try {
            message = objectMapper.readValue(body, ArticlePublishMessage.class);
            MessageRecord oldRecord = messageRecordMapper.findByKey(
                    message.getMessageKey(),
                    MqTopicConstants.ARTICLE_PUBLISHED_CONSUMER_GROUP
            );
            if (oldRecord != null && "SUCCESS".equals(oldRecord.getStatus())) {
                return;
            }
            if (oldRecord == null) {
                MessageRecord record = new MessageRecord();
                record.setMessageKey(message.getMessageKey());
                record.setTopic(MqTopicConstants.KNOWLEDGE_ARTICLE_TOPIC);
                record.setTag(MqTopicConstants.ARTICLE_PUBLISHED_TAG);
                record.setConsumerGroup(MqTopicConstants.ARTICLE_PUBLISHED_CONSUMER_GROUP);
                record.setStatus("PROCESSING");
                record.setRetryCount(0);
                record.setMessageBody(body);
                messageRecordMapper.insert(record);
            }
            stringRedisTemplate.opsForHash().put(RedisKeyUtils.articleStats(message.getArticleId()), "viewCount", "0");
            stringRedisTemplate.opsForHash().put(RedisKeyUtils.articleStats(message.getArticleId()), "favoriteCount", "0");
            stringRedisTemplate.opsForZSet().add(RedisKeyUtils.hotArticle(message.getUserId()), String.valueOf(message.getArticleId()), 0);
            messageRecordMapper.updateSuccess(message.getMessageKey(), MqTopicConstants.ARTICLE_PUBLISHED_CONSUMER_GROUP);
        } catch (Exception e) {
            log.info("消费文章发布消息失败 {}", e.getMessage());
            if (message != null) {
                messageRecordMapper.updateFailed(
                        message.getMessageKey(),
                        MqTopicConstants.ARTICLE_PUBLISHED_CONSUMER_GROUP,
                        e.getMessage()
                );
            }
            throw new RuntimeException(e);
        }
    }
}
