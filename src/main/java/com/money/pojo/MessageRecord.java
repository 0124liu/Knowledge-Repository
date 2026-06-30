package com.money.pojo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class MessageRecord {
    private Long id;
    private String messageKey;
    private String topic;
    private String tag;
    private String consumerGroup;
    private String status;
    private Integer retryCount;
    private String messageBody;
    private String errorMessage;
    private LocalDateTime consumedAt;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
