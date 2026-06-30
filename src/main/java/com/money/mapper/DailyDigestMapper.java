package com.money.mapper;

import com.money.pojo.DailyDigest;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface DailyDigestMapper {

    @Insert("insert into kb_daily_digest(user_id, digest_date, new_article_count, updated_article_count, published_article_count, favorite_count, content) " +
            "values(#{userId}, #{digestDate}, #{newArticleCount}, #{updatedArticleCount}, #{publishedArticleCount}, #{favoriteCount}, #{content})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(DailyDigest digest);

    @Select("select id, user_id, digest_date, new_article_count, updated_article_count, published_article_count, favorite_count, content, created_at, updated_at " +
            "from kb_daily_digest where id = #{id} and user_id = #{userId}")
    DailyDigest findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select("select id, user_id, digest_date, new_article_count, updated_article_count, published_article_count, favorite_count, content, created_at, updated_at " +
            "from kb_daily_digest where user_id = #{userId} order by digest_date desc limit #{offset}, #{size}")
    List<DailyDigest> findPage(@Param("userId") Long userId, @Param("offset") Integer offset, @Param("size") Integer size);

    @Select("select count(*) from kb_daily_digest where user_id = #{userId}")
    Long countPage(Long userId);

    @Select("select count(*) from kb_daily_digest where user_id = #{userId} and digest_date = #{digestDate}")
    Integer countByDate(@Param("userId") Long userId, @Param("digestDate") LocalDate digestDate);

    @Select("select id, user_id, digest_date, new_article_count, updated_article_count, published_article_count, favorite_count, content, created_at, updated_at " +
            "from kb_daily_digest where user_id = #{userId} and digest_date = #{digestDate}")
    DailyDigest findByDate(@Param("userId") Long userId, @Param("digestDate") LocalDate digestDate);
}
