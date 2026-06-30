package com.money.mapper;

import com.money.pojo.KnowledgeTag;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface KnowledgeTagMapper {

    @Insert("insert into kb_tag(user_id, name) values(#{userId}, #{name})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(KnowledgeTag tag);

    @Select("select t.id, t.user_id, t.name, t.created_at, t.updated_at, count(at.article_id) article_count " +
            "from kb_tag t left join kb_article_tag at on at.tag_id = t.id " +
            "left join kb_article a on a.id = at.article_id and a.deleted = 0 " +
            "where t.user_id = #{userId} group by t.id, t.user_id, t.name, t.created_at, t.updated_at " +
            "order by t.created_at desc, t.id desc")
    List<KnowledgeTag> findAll(Long userId);

    @Select("select id, user_id, name, created_at, updated_at from kb_tag where id = #{id} and user_id = #{userId}")
    KnowledgeTag findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select("select count(*) from kb_tag where user_id = #{userId} and name = #{name} and (#{id} is null or id != #{id})")
    Integer countByName(@Param("userId") Long userId, @Param("name") String name, @Param("id") Long id);

    @Select({
            "<script>",
            "select count(*) from kb_tag where user_id = #{userId} and id in",
            "<foreach collection='tagIds' item='tagId' open='(' separator=',' close=')'>#{tagId}</foreach>",
            "</script>"
    })
    Integer countByIds(@Param("userId") Long userId, @Param("tagIds") List<Long> tagIds);

    @Update("update kb_tag set name = #{name} where id = #{id} and user_id = #{userId}")
    Integer update(KnowledgeTag tag);

    @Delete("delete at from kb_article_tag at inner join kb_tag t on t.id = at.tag_id where t.id = #{id} and t.user_id = #{userId}")
    void deleteArticleTag(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("delete from kb_tag where id = #{id} and user_id = #{userId}")
    Integer delete(@Param("id") Long id, @Param("userId") Long userId);
}
