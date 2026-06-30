package com.money.mapper;

import com.money.pojo.KnowledgeArticle;
import org.apache.ibatis.annotations.*;

import java.time.LocalDate;
import java.util.List;

@Mapper
public interface KnowledgeArticleMapper {

    @Insert("insert into kb_article(user_id, category_id, title, summary, content, status, view_count, deleted) " +
            "values(#{userId}, #{categoryId}, #{title}, #{summary}, #{content}, #{status}, 0, 0)")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(KnowledgeArticle article);

    @Select("select a.id, a.user_id, a.category_id, c.name category_name, a.title, a.summary, a.content, a.status, " +
            "a.view_count, a.published_at, a.created_at, a.updated_at, a.deleted from kb_article a " +
            "left join kb_category c on c.id = a.category_id where a.id = #{id} and a.user_id = #{userId} and a.deleted = 0")
    KnowledgeArticle findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select({
            "<script>",
            "select a.id, a.user_id, a.category_id, c.name category_name, a.title, a.summary, a.status,",
            "a.view_count, a.published_at, a.created_at, a.updated_at, a.deleted",
            "from kb_article a left join kb_category c on c.id = a.category_id",
            "<if test='tagId != null'>inner join kb_article_tag at on at.article_id = a.id</if>",
            "where a.user_id = #{userId} and a.deleted = 0",
            "<if test='keyword != null and keyword != \"\"'>and a.title like concat('%', #{keyword}, '%')</if>",
            "<if test='categoryId != null'>and a.category_id = #{categoryId}</if>",
            "<if test='tagId != null'>and at.tag_id = #{tagId}</if>",
            "<if test='status != null and status != \"\"'>and a.status = #{status}</if>",
            "<if test='orderBy == \"updated\"'>order by a.updated_at desc</if>",
            "<if test='orderBy == \"view\"'>order by a.view_count desc</if>",
            "<if test='orderBy == null or orderBy == \"\" or orderBy == \"created\"'>order by a.created_at desc</if>",
            "limit #{offset}, #{size}",
            "</script>"
    })
    List<KnowledgeArticle> findPage(@Param("userId") Long userId,
                                    @Param("keyword") String keyword,
                                    @Param("categoryId") Long categoryId,
                                    @Param("tagId") Long tagId,
                                    @Param("status") String status,
                                    @Param("orderBy") String orderBy,
                                    @Param("offset") Integer offset,
                                    @Param("size") Integer size);

    @Select({
            "<script>",
            "select count(*) from kb_article a",
            "<if test='tagId != null'>inner join kb_article_tag at on at.article_id = a.id</if>",
            "where a.user_id = #{userId} and a.deleted = 0",
            "<if test='keyword != null and keyword != \"\"'>and a.title like concat('%', #{keyword}, '%')</if>",
            "<if test='categoryId != null'>and a.category_id = #{categoryId}</if>",
            "<if test='tagId != null'>and at.tag_id = #{tagId}</if>",
            "<if test='status != null and status != \"\"'>and a.status = #{status}</if>",
            "</script>"
    })
    Long countPage(@Param("userId") Long userId,
                   @Param("keyword") String keyword,
                   @Param("categoryId") Long categoryId,
                   @Param("tagId") Long tagId,
                   @Param("status") String status);

    @Update("update kb_article set category_id = #{categoryId}, title = #{title}, summary = #{summary}, content = #{content} " +
            "where id = #{id} and user_id = #{userId} and deleted = 0")
    Integer update(KnowledgeArticle article);

    @Update("update kb_article set deleted = 1 where id = #{id} and user_id = #{userId} and deleted = 0")
    Integer delete(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update kb_article set view_count = view_count + 1 where id = #{id} and user_id = #{userId}")
    void increaseViewCount(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update kb_article set status = 'PUBLISHED', published_at = now() where id = #{id} and user_id = #{userId} and deleted = 0")
    Integer publish(@Param("id") Long id, @Param("userId") Long userId);

    @Update("update kb_article set status = 'DRAFT', published_at = null where id = #{id} and user_id = #{userId} and deleted = 0")
    Integer cancelPublish(@Param("id") Long id, @Param("userId") Long userId);

    @Select({
            "<script>",
            "select id, user_id, category_id, title, summary, status, view_count, published_at, created_at, updated_at, deleted",
            "from kb_article where user_id = #{userId} and deleted = 0 and status = 'PUBLISHED' and id in",
            "<foreach collection='articleIds' item='articleId' open='(' separator=',' close=')'>#{articleId}</foreach>",
            "</script>"
    })
    List<KnowledgeArticle> findPublishedByIds(@Param("userId") Long userId, @Param("articleIds") List<Long> articleIds);

    @Select("select count(*) from kb_article where user_id = #{userId} and date(created_at) = #{date} and deleted = 0")
    Integer countCreatedByDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Select("select count(*) from kb_article where user_id = #{userId} and date(updated_at) = #{date} and deleted = 0")
    Integer countUpdatedByDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Select("select count(*) from kb_article where user_id = #{userId} and date(published_at) = #{date} and status = 'PUBLISHED' and deleted = 0")
    Integer countPublishedByDate(@Param("userId") Long userId, @Param("date") LocalDate date);

    @Select("select title from kb_article where user_id = #{userId} and date(created_at) = #{date} and deleted = 0 order by created_at desc")
    List<String> findTitlesByDate(@Param("userId") Long userId, @Param("date") LocalDate date);
}
