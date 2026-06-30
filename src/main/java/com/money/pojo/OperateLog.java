package com.money.pojo;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;

import java.time.LocalDateTime;



/*  create table operate_log(
        id int unsigned primary key auto_increment comment 'ID',
        operate_user_id int unsigned comment '操作人ID',
        operate_time datetime comment '操作时间',
        class_name varchar(100) comment '操作的类名',
        method_name varchar(100) comment '操作的方法名',
        method_params varchar(2000) comment '方法参数',
        return_value varchar(2000) comment '返回值',
        cost_time bigint unsigned comment '方法执行耗时, 单位:ms'
    ) comment '操作日志表';*/


@Data
@AllArgsConstructor
@NoArgsConstructor
public class OperateLog {
    private Integer id;
    private Integer operateUserId;
    private LocalDateTime operateTime;
    private String className;
    private String methodName;
    private String methodParams;
    private String returnValue;
    private Long costTime;
}
