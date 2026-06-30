package com.money.mapper;

import com.money.pojo.ArticleStatusLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ArticleStatusLogMapper {

    @Insert("insert into kb_article_status_log(article_id, user_id, old_status, new_status, remark) " +
            "values(#{articleId}, #{userId}, #{oldStatus}, #{newStatus}, #{remark})")
    void insert(ArticleStatusLog statusLog);
}
