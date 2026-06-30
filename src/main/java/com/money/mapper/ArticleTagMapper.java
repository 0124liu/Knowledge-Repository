package com.money.mapper;

import com.money.pojo.KnowledgeTag;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface ArticleTagMapper {

    @Insert("insert into kb_article_tag(article_id, tag_id) values(#{articleId}, #{tagId})")
    void insert(@Param("articleId") Long articleId, @Param("tagId") Long tagId);

    @Delete("delete from kb_article_tag where article_id = #{articleId}")
    void deleteByArticleId(Long articleId);

    @Select("select t.id, t.user_id, t.name, t.created_at, t.updated_at from kb_tag t " +
            "inner join kb_article_tag at on at.tag_id = t.id where at.article_id = #{articleId} order by t.id asc")
    List<KnowledgeTag> findTagsByArticleId(Long articleId);
}
