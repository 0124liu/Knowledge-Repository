# 知识库项目代码说明

本文档说明分离后的 `knowledge-springboot-project` 中各类代码的作用。该项目只保留本次新增/改造的知识库业务，以及为了运行知识库接口所需的最小公共能力。

## 一、启动与配置

### `ProjectManagementApplication.java`

Spring Boot 启动类。

- `@SpringBootApplication`：启动 Spring Boot 自动配置。
- `@ServletComponentScan`：扫描 `@WebFilter`，让 `LoginFilter` 生效。

### `application.yml`

主要配置：

- `spring.datasource`：MySQL 连接。
- `spring.data.redis`：Redis 连接。
- `mybatis.mapper-locations`：MyBatis XML Mapper 路径。
- `rocketmq.name-server`：RocketMQ NameServer 地址。
- `knowledge.rocketmq.consumer-enabled`：是否启用 RocketMQ 消费者，默认启用。

项目默认启用 MQ 消费者。启动项目或执行 `mvn test` 前，请先启动 MySQL、Redis 和 RocketMQ。

## 二、登录与鉴权

### `controller/LoginController.java`

提供 `/login` 接口，根据邮箱和密码查询 `platform_user` 表，登录成功后返回 JWT。

### `filter/LoginFilter.java`

基于 Servlet Filter 做 JWT 校验。

- 放行 `/login`。
- 其他接口读取请求头 `token` 或 `X-Token`。
- 校验成功后将用户 ID 写入 `CurrentHolder`。
- 请求结束后清理 ThreadLocal。

### `utils/JwtUtils.java`

负责生成和解析 JWT。

### `utils/CurrentHolder.java`

使用 `ThreadLocal` 保存当前请求用户 ID，供 AOP 日志等代码使用。

### `utils/KnowledgeUserUtils.java`

知识库 Controller 使用的当前用户工具类，会从请求头解析 JWT 并返回用户 ID。

## 三、AOP 操作日志

### `anno/Log.java`

自定义操作日志注解。

### `aop/OperateLogAspect.java`

拦截带 `@Log` 的方法，记录：

- 当前用户 ID
- 调用类名
- 方法名
- 方法参数
- 返回值
- 执行耗时

日志写入 `operate_log` 表。

## 四、知识库核心业务

### 分类

相关文件：

- `controller/KnowledgeCategoryController.java`
- `service/KnowledgeCategoryService.java`
- `service/impl/KnowledgeCategoryServiceImpl.java`
- `mapper/KnowledgeCategoryMapper.java`
- `pojo/KnowledgeCategory.java`

能力：

- 新增分类
- 查询分类列表
- 修改分类
- 删除分类

删除前会判断分类下是否存在文章。

### 标签

相关文件：

- `controller/KnowledgeTagController.java`
- `service/KnowledgeTagService.java`
- `service/impl/KnowledgeTagServiceImpl.java`
- `mapper/KnowledgeTagMapper.java`
- `pojo/KnowledgeTag.java`

能力：

- 新增标签
- 查询标签列表
- 修改标签
- 删除标签

删除标签时会同时删除文章和标签的关联关系。

### 文章

相关文件：

- `controller/KnowledgeArticleController.java`
- `service/KnowledgeArticleService.java`
- `service/impl/KnowledgeArticleServiceImpl.java`
- `mapper/KnowledgeArticleMapper.java`
- `mapper/ArticleTagMapper.java`
- `mapper/ArticleStatusLogMapper.java`
- `pojo/KnowledgeArticle.java`
- `pojo/ArticleStatusLog.java`

能力：

- 新增文章
- 修改文章
- 逻辑删除文章
- 查询文章详情
- 分页查询文章
- 发布文章
- 取消发布
- 查询热门文章

事务落点：

- 新增文章时写入文章表和文章标签关系表。
- 修改文章时更新文章并重建标签关系。
- 删除文章时逻辑删除文章、删除标签关系、删除收藏记录。
- 发布文章时更新文章状态、写状态日志、清缓存、发送 MQ 消息。

## 五、Redis 使用

### `utils/RedisKeyUtils.java`

统一管理 Redis Key。

当前使用的 Key：

- `knowledge:article:detail:{articleId}`：文章详情缓存。
- `knowledge:user:favorite:{userId}`：用户收藏集合。
- `knowledge:article:stats:{articleId}`：文章统计 Hash。
- `knowledge:article:hot:{userId}`：热门文章 ZSet。
- `knowledge:lock:digest:{userId}:{date}`：每日摘要分布式锁。

### Redis 数据结构

| 数据结构 | 使用场景 |
| --- | --- |
| String | 文章详情缓存、分布式锁 |
| Set | 用户收藏文章集合 |
| Hash | 文章浏览/收藏统计 |
| ZSet | 热门文章排行 |

### 分布式锁

`DailyDigestServiceImpl` 使用：

```java
setIfAbsent(lockKey, lockValue, 30, TimeUnit.SECONDS)
```

释放锁时先比较 value，确认是当前线程持有的锁再删除，避免误删其他请求的锁。

## 六、RocketMQ 使用

### `constant/MqTopicConstants.java`

定义 Topic、Tag 和消费者组。

### `config/RocketMqClientConfig.java`

使用 RocketMQ 原生客户端配置：

- `DefaultMQProducer`
- `DefaultMQPushConsumer`

消费者是否启用由配置控制：

```yaml
knowledge:
  rocketmq:
    consumer-enabled: true
```

### `mq/KnowledgeArticleProducer.java`

文章发布后发送 MQ 消息。

### `mq/KnowledgeArticleConsumer.java`

消费文章发布消息。

主要流程：

1. 解析消息体。
2. 查询 `kb_message_record` 判断是否已成功消费。
3. 写入 PROCESSING 消费记录。
4. 初始化 Redis 文章统计 Hash。
5. 将文章加入热门文章 ZSet。
6. 更新消费记录为 SUCCESS。
7. 异常时更新为 FAILED 并抛出异常，让 MQ 重试。

## 七、数据库脚本

建表脚本位于：

```text
docs/database.sql
```

包含：

- `platform_user`
- `operate_log`
- `kb_category`
- `kb_tag`
- `kb_article`
- `kb_article_tag`
- `kb_favorite`
- `kb_article_status_log`
- `kb_daily_digest`
- `kb_message_record`

脚本中包含默认登录账号：

```text
admin@example.com / 123456
```

## 八、接口入口

常用接口：

- `POST /login`
- `GET /api/categories`
- `POST /api/categories`
- `GET /api/tags`
- `POST /api/tags`
- `GET /api/articles`
- `POST /api/articles`
- `GET /api/articles/{id}`
- `POST /api/articles/{id}/publish`
- `POST /api/articles/{id}/cancel-publish`
- `POST /api/articles/{articleId}/favorite`
- `POST /api/digests/generate`
- `GET /api/message-records`
