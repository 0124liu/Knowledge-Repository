package com.money.mapper;

import com.money.pojo.OperateLog;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface OperateLogMapper {

    @Insert("insert into operate_log(id, operate_user_id, operate_time, class_name, method_name, method_params, return_value, cost_time) \n" +
            "values (#{id}, #{operateUserId} , #{operateTime} , #{className} , #{methodName} , #{methodParams} , #{returnValue} , #{costTime} )")
    public void insert(OperateLog operateLog);

    @Select("select id, operate_user_id, operate_time, class_name, method_name, method_params, return_value, cost_time " +
            "from operate_log order by operate_time desc limit #{offset}, #{size}")
    List<OperateLog> findPage(@Param("offset") Integer offset, @Param("size") Integer size);

    @Select("select count(*) from operate_log")
    Long countPage();
}
