package com.money.config;

import com.money.constant.MqTopicConstants;
import com.money.mq.KnowledgeArticleConsumer;
import org.apache.rocketmq.client.consumer.DefaultMQPushConsumer;
import org.apache.rocketmq.client.consumer.listener.ConsumeConcurrentlyStatus;
import org.apache.rocketmq.client.consumer.listener.MessageListenerConcurrently;
import org.apache.rocketmq.client.exception.MQClientException;
import org.apache.rocketmq.client.producer.DefaultMQProducer;
import org.apache.rocketmq.common.message.MessageExt;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.nio.charset.StandardCharsets;

@Configuration
public class RocketMqClientConfig {

    @Value("${rocketmq.name-server}")
    private String nameServer;

    @Value("${rocketmq.producer.group}")
    private String producerGroup;

    @Value("${rocketmq.producer.send-message-timeout:10000}")
    private Integer sendMessageTimeout;

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    public DefaultMQProducer knowledgeArticleRocketMQProducer() {
        DefaultMQProducer producer = new DefaultMQProducer(producerGroup);
        producer.setNamesrvAddr(nameServer);
        producer.setSendMsgTimeout(sendMessageTimeout);
        producer.setVipChannelEnabled(false);
        producer.setRetryTimesWhenSendFailed(2);
        return producer;
    }

    @Bean(initMethod = "start", destroyMethod = "shutdown")
    @ConditionalOnProperty(prefix = "knowledge.rocketmq", name = "consumer-enabled", havingValue = "true")
    public DefaultMQPushConsumer knowledgeArticleRocketMQConsumer(KnowledgeArticleConsumer handler)
            throws MQClientException {
        DefaultMQPushConsumer consumer = new DefaultMQPushConsumer(MqTopicConstants.ARTICLE_PUBLISHED_CONSUMER_GROUP);
        consumer.setNamesrvAddr(nameServer);
        consumer.setVipChannelEnabled(false);
        consumer.subscribe(MqTopicConstants.KNOWLEDGE_ARTICLE_TOPIC, MqTopicConstants.ARTICLE_PUBLISHED_TAG);
        consumer.registerMessageListener((MessageListenerConcurrently) (messages, context) -> {
            try {
                for (MessageExt message : messages) {
                    handler.consume(new String(message.getBody(), StandardCharsets.UTF_8));
                }
                return ConsumeConcurrentlyStatus.CONSUME_SUCCESS;
            } catch (Exception e) {
                return ConsumeConcurrentlyStatus.RECONSUME_LATER;
            }
        });
        return consumer;
    }
}
