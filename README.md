# Knowledge Spring Boot Project

基于 Spring Boot 的个人知识库后端项目，包含用户登录、知识文章、分类、标签、收藏、每日摘要、操作日志和 RocketMQ 消息消费记录等功能。

项目默认启用 RocketMQ。首次从 GitHub 拉取后，请先启动 MySQL、Redis、RocketMQ，再启动后端应用。

## 技术栈

| 类型 | 技术 |
| --- | --- |
| 后端框架 | Spring Boot 4.0.5、Spring MVC |
| 数据访问 | MyBatis、MySQL 8 |
| 缓存 | Redis |
| 消息队列 | RocketMQ |
| 认证 | JWT、Servlet Filter |
| 日志增强 | Spring AOP、自定义 `@Log` |
| 构建工具 | Maven |

## 项目结构

```text
knowledge-springboot-project
├─ pom.xml
├─ README.md
├─ rocketmq-broker.conf
├─ docs/
│  ├─ database.sql
│  ├─ knowledge-code-explanation.md
│  └─ rocketmq-debug-summary.md
└─ src/
   ├─ main/
   │  ├─ java/com/money/
   │  │  ├─ controller/
   │  │  ├─ service/
   │  │  ├─ service/impl/
   │  │  ├─ mapper/
   │  │  ├─ pojo/
   │  │  ├─ aop/
   │  │  ├─ filter/
   │  │  ├─ mq/
   │  │  ├─ config/
   │  │  └─ utils/
   │  └─ resources/
   └─ test/
```

## 环境要求

| 软件 | 建议版本 | 说明 |
| --- | --- | --- |
| JDK | 25 | `pom.xml` 中 `java.version` 为 25 |
| Maven | 3.9+ | 用于构建和启动项目 |
| MySQL | 8.x | 默认库名 `sharedsaasdb` |
| Redis | 6.x / 7.x | 默认连接 `localhost:6379` |
| RocketMQ | 4.6.x | 项目使用 RocketMQ Java Client 4.6.x 兼容方案 |
| Docker | 可选 | 推荐用于快速启动 Redis 和 RocketMQ |

默认配置位于 `src/main/resources/application.yml`：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/sharedsaasdb
    username: root
    password: 123
  data:
    redis:
      host: localhost
      port: 6379

rocketmq:
  name-server: localhost:9876

knowledge:
  rocketmq:
    consumer-enabled: true
```

如果你的 MySQL 用户名或密码不同，请先修改 `application.yml`。

## 1. 克隆项目

```bash
git clone <你的仓库地址>
cd knowledge-springboot-project
```

## 2. 启动基础服务

### 2.1 启动 MySQL

可以使用本机 MySQL，也可以使用 Docker：

```bash
docker run -d --name knowledge-mysql \
  -p 3306:3306 \
  -e MYSQL_ROOT_PASSWORD=123 \
  -e MYSQL_DATABASE=sharedsaasdb \
  mysql:8.0
```

等待 MySQL 启动后，导入初始化脚本：

```bash
mysql -h127.0.0.1 -P3306 -uroot -p123 < docs/database.sql
```

脚本会创建数据库、业务表和默认账号。

默认登录账号：

```text
admin@example.com / 123456
```

### 2.2 启动 Redis

```bash
docker run -d --name knowledge-redis \
  -p 6379:6379 \
  redis:7
```

### 2.3 启动 RocketMQ

项目默认启用 MQ 消费者，因此本地启动应用前需要先启动 RocketMQ NameServer 和 Broker。

创建 Docker 网络：

```bash
docker network create rocketmq-net
```

启动 NameServer：

```bash
docker run -d --name rmqnamesrv \
  --network rocketmq-net \
  -p 9876:9876 \
  apacherocketmq/rocketmq:4.6.0 \
  sh mqnamesrv
```

启动 Broker：

```bash
docker run -d --name rmqbroker \
  --network rocketmq-net \
  -p 10909:10909 -p 10911:10911 -p 10912:10912 \
  -e NAMESRV_ADDR=rmqnamesrv:9876 \
  -v "$(pwd)/rocketmq-broker.conf:/home/rocketmq/broker.conf" \
  apacherocketmq/rocketmq:4.6.0 \
  sh mqbroker -c /home/rocketmq/broker.conf
```

Windows PowerShell 如果不支持 `$(pwd)` 的挂载写法，可以在项目根目录执行：

```powershell
docker run -d --name rmqbroker `
  --network rocketmq-net `
  -p 10909:10909 -p 10911:10911 -p 10912:10912 `
  -e NAMESRV_ADDR=rmqnamesrv:9876 `
  -v "${PWD}\rocketmq-broker.conf:/home/rocketmq/broker.conf" `
  apacherocketmq/rocketmq:4.6.0 `
  sh mqbroker -c /home/rocketmq/broker.conf
```

确认服务状态：

```bash
docker ps
```

至少应看到：

```text
knowledge-mysql
knowledge-redis
rmqnamesrv
rmqbroker
```

## 3. 启动后端项目

```bash
mvn spring-boot:run
```

启动成功后，服务地址为：

```text
http://localhost:8080
```

如需先执行测试：

```bash
mvn test
```

注意：当前测试会加载 Spring 上下文，默认配置下同样需要 MySQL、Redis、RocketMQ 已经启动。

## 4. 接口验证流程

下面使用 `curl` 演示最小可复现流程。

### 4.1 登录获取 token

```bash
curl -X POST http://localhost:8080/login \
  -H "Content-Type: application/json" \
  -d "{\"email\":\"admin@example.com\",\"passwordHash\":\"123456\"}"
```

返回结果中的 `data.token` 就是后续接口要使用的令牌。

除 `/login` 外，其他接口需要在请求头中携带：

```text
token: 登录接口返回的 token
```

也可以使用：

```text
X-Token: 登录接口返回的 token
```

### 4.2 创建分类

```bash
curl -X POST http://localhost:8080/api/categories \
  -H "Content-Type: application/json" \
  -H "token: <你的 token>" \
  -d "{\"name\":\"Java\",\"sort\":1}"
```

### 4.3 创建标签

```bash
curl -X POST http://localhost:8080/api/tags \
  -H "Content-Type: application/json" \
  -H "token: <你的 token>" \
  -d "{\"name\":\"Spring Boot\"}"
```

### 4.4 创建文章

```bash
curl -X POST http://localhost:8080/api/articles \
  -H "Content-Type: application/json" \
  -H "token: <你的 token>" \
  -d "{\"categoryId\":1,\"title\":\"第一篇知识文章\",\"summary\":\"项目启动验证\",\"content\":\"这是一篇用于验证项目功能的文章。\",\"tagIds\":[1]}"
```

记录返回结果中的文章 `id`。

### 4.5 发布文章并触发 MQ

```bash
curl -X POST http://localhost:8080/api/articles/1/publish \
  -H "token: <你的 token>"
```

发布成功后，项目会发送 RocketMQ 消息；消费者收到消息后会写入 `kb_message_record`，并初始化文章统计缓存。

### 4.6 查询 MQ 消费记录

```bash
curl "http://localhost:8080/api/message-records?page=1&size=10" \
  -H "token: <你的 token>"
```

正常情况下可以看到 `status` 为 `SUCCESS` 的消费记录。

也可以直接查数据库：

```sql
select message_key, topic, tag, consumer_group, status, retry_count, consumed_at, error_message
from kb_message_record
order by id desc
limit 10;
```

## 常用接口

| 功能 | 方法 | 地址 |
| --- | --- | --- |
| 登录 | POST | `/login` |
| 新增文章 | POST | `/api/articles` |
| 修改文章 | PUT | `/api/articles/{id}` |
| 删除文章 | DELETE | `/api/articles/{id}` |
| 文章详情 | GET | `/api/articles/{id}` |
| 文章分页 | GET | `/api/articles?page=1&size=10` |
| 发布文章 | POST | `/api/articles/{id}/publish` |
| 取消发布 | POST | `/api/articles/{id}/cancel-publish` |
| 热门文章 | GET | `/api/articles/hot?limit=10` |
| 新增分类 | POST | `/api/categories` |
| 分类列表 | GET | `/api/categories` |
| 修改分类 | PUT | `/api/categories/{id}` |
| 删除分类 | DELETE | `/api/categories/{id}` |
| 新增标签 | POST | `/api/tags` |
| 标签列表 | GET | `/api/tags` |
| 修改标签 | PUT | `/api/tags/{id}` |
| 删除标签 | DELETE | `/api/tags/{id}` |
| 收藏文章 | POST | `/api/articles/{articleId}/favorite` |
| 取消收藏 | DELETE | `/api/articles/{articleId}/favorite` |
| 收藏列表 | GET | `/api/favorites?page=1&size=10` |
| 生成每日摘要 | POST | `/api/digests/generate` |
| 每日摘要列表 | GET | `/api/digests?page=1&size=10` |
| 每日摘要详情 | GET | `/api/digests/{id}` |
| MQ 消费记录 | GET | `/api/message-records?page=1&size=10` |
| 操作日志 | GET | `/api/operation-logs?page=1&size=10` |

## RocketMQ 说明

本项目的文章发布流程会使用 RocketMQ：

```text
发布文章 -> 写文章状态日志 -> 清理缓存 -> 发送 RocketMQ 消息 -> 消费者写入 MQ 消费记录并初始化 Redis 统计数据
```

相关代码：

| 文件 | 作用 |
| --- | --- |
| `src/main/java/com/money/config/RocketMqClientConfig.java` | 配置 `DefaultMQProducer` 和 `DefaultMQPushConsumer` |
| `src/main/java/com/money/mq/KnowledgeArticleProducer.java` | 发送文章发布消息 |
| `src/main/java/com/money/mq/KnowledgeArticleConsumer.java` | 消费文章发布消息 |
| `src/main/java/com/money/constant/MqTopicConstants.java` | 维护 Topic、Tag、Consumer Group 常量 |
| `rocketmq-broker.conf` | Docker Broker 本地访问配置 |

默认 Topic 和消费者组：

```text
topic: knowledge-article-topic
tag: ARTICLE_PUBLISHED
consumerGroup: knowledge-article-published-consumer-group
```

如果需要临时关闭 MQ 消费者，可以修改 `application.yml`：

```yaml
knowledge:
  rocketmq:
    consumer-enabled: false
```

但默认提交配置应保持为 `true`，方便复现完整 MQ 链路。

## 常见问题

### 1. 启动时报 RocketMQ 连接失败

先确认 RocketMQ 容器已经启动：

```bash
docker ps
```

再查看 Broker 日志：

```bash
docker logs rmqbroker --tail 80
```

正常应能看到 Broker 启动成功，并注册到 `127.0.0.1:10911`。

### 2. 发布文章成功，但没有 MQ 消费记录

依次检查：

```text
1. `knowledge.rocketmq.consumer-enabled` 是否为 `true`
2. RocketMQ NameServer 的 `9876` 端口是否可访问
3. RocketMQ Broker 的 `10911` 端口是否可访问
4. `kb_message_record` 表是否存在
5. 后端日志中是否出现消息发送成功日志
```

### 3. MySQL 连接失败

检查 `application.yml` 中的账号密码是否和本机 MySQL 一致：

```yaml
spring:
  datasource:
    username: root
    password: 123
```

### 4. 接口返回 401

除 `/login` 外，请求头必须携带 `token` 或 `X-Token`。

## 提交 GitHub 说明

提交仓库时保留当前项目目录即可，建议提交：

```text
pom.xml
README.md
rocketmq-broker.conf
docs/
src/
```

不要提交：

```text
target/
.idea/
*.iml
node_modules/
```
