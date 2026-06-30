package com.money.mapper;

import com.money.pojo.KnowledgeArticle;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface FavoriteMapper {

    @Insert("insert ignore into kb_favorite(user_id, article_id) values(#{userId}, #{articleId})")
    void insert(@Param("userId") Long userId, @Param("articleId") Long articleId);

    @Delete("delete from kb_favorite where user_id = #{userId} and article_id = #{articleId}")
    void delete(@Param("userId") Long userId, @Param("articleId") Long articleId);

    @Delete("delete from kb_favorite where article_id = #{articleId}")
    void deleteByArticleId(Long articleId);

    @Select("select count(*) from kb_favorite where user_id = #{userId} and article_id = #{articleId}")
    Integer exists(@Param("userId") Long userId, @Param("articleId") Long articleId);

    @Select("select a.id, a.user_id, a.category_id, a.title, a.summary, a.status, a.view_count, a.published_at, " +
            "a.created_at, a.updated_at, f.created_at favorite_at from kb_favorite f " +
            "inner join kb_article a on a.id = f.article_id where f.user_id = #{userId} and a.deleted = 0 " +
            "order by f.created_at desc limit #{offset}, #{size}")
    List<KnowledgeArticle> findPage(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("size") Integer size);

    @Select("select count(*) from kb_favorite f inner join kb_article a on a.id = f.article_id where f.user_id = #{userId} and a.deleted = 0")
    Long countPage(Long userId);

    @Select("select count(*) from kb_favorite where user_id = #{userId} and date(created_at) = #{date}")
    Integer countByDate(@Param("userId") Long userId, @Param("date") LocalDate date);
}
