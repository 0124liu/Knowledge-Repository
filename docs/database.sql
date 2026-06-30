CREATE DATABASE IF NOT EXISTS sharedsaasdb
    DEFAULT CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE sharedsaasdb;

CREATE TABLE IF NOT EXISTS platform_user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '用户ID',
    email VARCHAR(128) NOT NULL COMMENT '邮箱',
    phone VARCHAR(32) DEFAULT NULL COMMENT '手机号',
    password_hash VARCHAR(255) NOT NULL COMMENT '密码',
    status VARCHAR(32) NOT NULL DEFAULT 'active' COMMENT '状态',
    last_login_time DATETIME DEFAULT NULL COMMENT '最后登录时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_platform_user_email (email),
    UNIQUE KEY uk_platform_user_phone (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='平台用户表';

CREATE TABLE IF NOT EXISTS operate_log (
    id INT UNSIGNED PRIMARY KEY AUTO_INCREMENT COMMENT '日志ID',
    operate_user_id INT UNSIGNED DEFAULT NULL COMMENT '操作用户ID',
    operate_time DATETIME DEFAULT NULL COMMENT '操作时间',
    class_name VARCHAR(100) DEFAULT NULL COMMENT '类名',
    method_name VARCHAR(100) DEFAULT NULL COMMENT '方法名',
    method_params VARCHAR(2000) DEFAULT NULL COMMENT '方法参数',
    return_value VARCHAR(2000) DEFAULT NULL COMMENT '返回值',
    cost_time BIGINT UNSIGNED DEFAULT NULL COMMENT '耗时，单位毫秒',
    KEY idx_operate_time (operate_time),
    KEY idx_operate_user (operate_user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志表';

CREATE TABLE IF NOT EXISTS kb_category (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '分类ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    name VARCHAR(50) NOT NULL COMMENT '分类名称',
    sort INT NOT NULL DEFAULT 0 COMMENT '排序值',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_category_user_name (user_id, name),
    KEY idx_category_user_sort (user_id, sort, id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识分类表';

CREATE TABLE IF NOT EXISTS kb_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '标签ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    name VARCHAR(50) NOT NULL COMMENT '标签名称',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_tag_user_name (user_id, name),
    KEY idx_tag_user_created_at (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识标签表';

CREATE TABLE IF NOT EXISTS kb_article (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '所属用户ID',
    category_id BIGINT DEFAULT NULL COMMENT '分类ID',
    title VARCHAR(200) NOT NULL COMMENT '文章标题',
    summary VARCHAR(500) DEFAULT NULL COMMENT '文章摘要',
    content LONGTEXT NOT NULL COMMENT '文章正文',
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态：DRAFT、PUBLISHED',
    view_count BIGINT NOT NULL DEFAULT 0 COMMENT '浏览次数',
    published_at DATETIME DEFAULT NULL COMMENT '发布时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    deleted TINYINT NOT NULL DEFAULT 0 COMMENT '逻辑删除：0否，1是',
    KEY idx_article_user_status_created (user_id, status, deleted, created_at),
    KEY idx_article_user_category (user_id, category_id, deleted),
    KEY idx_article_user_updated (user_id, deleted, updated_at),
    KEY idx_article_user_view_count (user_id, deleted, view_count),
    KEY idx_article_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='知识文章表';

CREATE TABLE IF NOT EXISTS kb_article_tag (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    tag_id BIGINT NOT NULL COMMENT '标签ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    UNIQUE KEY uk_article_tag (article_id, tag_id),
    KEY idx_tag_article (tag_id, article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章标签关系表';

CREATE TABLE IF NOT EXISTS kb_favorite (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '收藏ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    UNIQUE KEY uk_favorite_user_article (user_id, article_id),
    KEY idx_favorite_user_created (user_id, created_at),
    KEY idx_favorite_article (article_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章收藏表';

CREATE TABLE IF NOT EXISTS kb_article_status_log (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    article_id BIGINT NOT NULL COMMENT '文章ID',
    user_id BIGINT NOT NULL COMMENT '操作用户ID',
    old_status VARCHAR(20) NOT NULL COMMENT '原状态',
    new_status VARCHAR(20) NOT NULL COMMENT '新状态',
    remark VARCHAR(255) DEFAULT NULL COMMENT '备注',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    KEY idx_status_log_article_created (article_id, created_at),
    KEY idx_status_log_user_created (user_id, created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='文章状态变更记录表';

CREATE TABLE IF NOT EXISTS kb_daily_digest (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '摘要ID',
    user_id BIGINT NOT NULL COMMENT '用户ID',
    digest_date DATE NOT NULL COMMENT '摘要日期',
    new_article_count INT NOT NULL DEFAULT 0 COMMENT '新增文章数',
    updated_article_count INT NOT NULL DEFAULT 0 COMMENT '更新文章数',
    published_article_count INT NOT NULL DEFAULT 0 COMMENT '发布文章数',
    favorite_count INT NOT NULL DEFAULT 0 COMMENT '收藏文章数',
    content TEXT NOT NULL COMMENT '摘要内容',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_digest_user_date (user_id, digest_date),
    KEY idx_digest_user_date (user_id, digest_date)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='每日知识摘要表';

CREATE TABLE IF NOT EXISTS kb_message_record (
    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '主键ID',
    message_key VARCHAR(100) NOT NULL COMMENT '消息唯一标识',
    topic VARCHAR(100) NOT NULL COMMENT '消息Topic',
    tag VARCHAR(100) DEFAULT NULL COMMENT '消息Tag',
    consumer_group VARCHAR(100) NOT NULL COMMENT '消费者组',
    status VARCHAR(20) NOT NULL COMMENT 'PROCESSING、SUCCESS、FAILED',
    retry_count INT NOT NULL DEFAULT 0 COMMENT '重试次数',
    message_body TEXT DEFAULT NULL COMMENT '消息内容',
    error_message VARCHAR(1000) DEFAULT NULL COMMENT '异常信息',
    consumed_at DATETIME DEFAULT NULL COMMENT '消费成功时间',
    created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    UNIQUE KEY uk_message_consumer (message_key, consumer_group),
    KEY idx_message_topic_status (topic, status),
    KEY idx_message_created_at (created_at)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='MQ消息消费记录表';

INSERT INTO platform_user (email, password_hash, status)
VALUES ('admin@example.com', '123456', 'active')
ON DUPLICATE KEY UPDATE password_hash = VALUES(password_hash), status = VALUES(status);
