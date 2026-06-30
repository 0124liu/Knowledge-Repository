package com.money.mapper;

import com.money.pojo.MessageRecord;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface MessageRecordMapper {

    @Insert("insert into kb_message_record(message_key, topic, tag, consumer_group, status, retry_count, message_body) " +
            "values(#{messageKey}, #{topic}, #{tag}, #{consumerGroup}, #{status}, #{retryCount}, #{messageBody})")
    void insert(MessageRecord messageRecord);

    @Select("select id, message_key, topic, tag, consumer_group, status, retry_count, message_body, error_message, consumed_at, created_at, updated_at " +
            "from kb_message_record where message_key = #{messageKey} and consumer_group = #{consumerGroup}")
    MessageRecord findByKey(@Param("messageKey") String messageKey, @Param("consumerGroup") String consumerGroup);

    @Update("update kb_message_record set status = 'SUCCESS', consumed_at = now(), error_message = null where message_key = #{messageKey} and consumer_group = #{consumerGroup}")
    void updateSuccess(@Param("messageKey") String messageKey, @Param("consumerGroup") String consumerGroup);

    @Update("update kb_message_record set status = 'FAILED', retry_count = retry_count + 1, error_message = #{errorMessage} where message_key = #{messageKey} and consumer_group = #{consumerGroup}")
    void updateFailed(@Param("messageKey") String messageKey, @Param("consumerGroup") String consumerGroup, @Param("errorMessage") String errorMessage);

    @Select("select id, message_key, topic, tag, consumer_group, status, retry_count, message_body, error_message, consumed_at, created_at, updated_at " +
            "from kb_message_record order by created_at desc limit #{offset}, #{size}")
    List<MessageRecord> findPage(@Param("offset") Integer offset, @Param("size") Integer size);

    @Select("select count(*) from kb_message_record")
    Long countPage();
}
