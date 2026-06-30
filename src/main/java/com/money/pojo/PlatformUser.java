package com.money.pojo;



/*  CREATE TABLE platform_user (
        id BIGINT PRIMARY KEY auto_increment COMMENT '全局用户ID',
        email VARCHAR(128) UNIQUE COMMENT '邮箱（登录名）',
        phone VARCHAR(32) UNIQUE COMMENT '手机号',
        password_hash VARCHAR(255) COMMENT '密码哈希值',
        status VARCHAR(32) DEFAULT 'active' COMMENT '账号状态: active, disabled, pending',
        last_login_time DATETIME COMMENT '最后登录时间',
        created_at DATETIME COMMENT '注册时间'
    ) COMMENT='平台用户表（身份中心）';*/


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PlatformUser {
    private Long id;
    private String email;
    private String phone;
    private String passwordHash;
    private String status;
    private LocalDateTime lastLoginTime;
    private LocalDateTime createdAt;
}

