package com.money.mapper;

import com.money.pojo.KnowledgeCategory;
import org.apache.ibatis.annotations.*;

import java.util.List;

@Mapper
public interface KnowledgeCategoryMapper {

    @Insert("insert into kb_category(user_id, name, sort) values(#{userId}, #{name}, #{sort})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    void insert(KnowledgeCategory category);

    @Select("select c.id, c.user_id, c.name, c.sort, c.created_at, c.updated_at, count(a.id) article_count " +
            "from kb_category c left join kb_article a on a.category_id = c.id and a.deleted = 0 " +
            "where c.user_id = #{userId} group by c.id, c.user_id, c.name, c.sort, c.created_at, c.updated_at " +
            "order by c.sort asc, c.id asc")
    List<KnowledgeCategory> findAll(Long userId);

    @Select("select id, user_id, name, sort, created_at, updated_at from kb_category where id = #{id} and user_id = #{userId}")
    KnowledgeCategory findByIdAndUserId(@Param("id") Long id, @Param("userId") Long userId);

    @Select("select count(*) from kb_category where user_id = #{userId} and name = #{name} and (#{id} is null or id != #{id})")
    Integer countByName(@Param("userId") Long userId, @Param("name") String name, @Param("id") Long id);

    @Update("update kb_category set name = #{name}, sort = #{sort} where id = #{id} and user_id = #{userId}")
    Integer update(KnowledgeCategory category);

    @Select("select count(*) from kb_article where category_id = #{id} and user_id = #{userId} and deleted = 0")
    Integer countArticle(@Param("id") Long id, @Param("userId") Long userId);

    @Delete("delete from kb_category where id = #{id} and user_id = #{userId}")
    Integer delete(@Param("id") Long id, @Param("userId") Long userId);
}
