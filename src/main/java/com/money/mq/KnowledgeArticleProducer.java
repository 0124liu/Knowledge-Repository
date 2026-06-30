package com.money.mq;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.money.constant.MqTopicConstants;
import com.money.pojo.ArticlePublishMessage;
import lombok.extern.slf4j.Slf4j;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.client.producer.SendResult;
import org.apache.rocketmq.common.message.Message;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;

@Slf4j
@Component
public class KnowledgeArticleProducer {

    @Autowired(required = false)
    private DefaultMQProducer rocketMQProducer;

    private ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    public void sendArticlePublishedMessage(ArticlePublishMessage message) {
        if (rocketMQProducer == null) {
            log.info("RocketMQ producer 未启用，跳过文章发布消息");
            return;
        }
        try {
            String body = objectMapper.writeValueAsString(message);
            Message mqMessage = new Message(
                    MqTopicConstants.KNOWLEDGE_ARTICLE_TOPIC,
                    MqTopicConstants.ARTICLE_PUBLISHED_TAG,
                    message.getMessageKey(),
                    body.getBytes(StandardCharsets.UTF_8)
            );
            SendResult sendResult = rocketMQProducer.send(mqMessage);
            log.info("文章发布消息发送成功 {}", sendResult);
        } catch (Exception e) {
            log.info("文章发布消息发送失败 {}", e.getMessage());
        }
    }
}
