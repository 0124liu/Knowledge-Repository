# RocketMQ 调试经验总结

## 一、问题现象

前端点击发布文章后，页面显示文章已经发布，`kb_article` 表中的文章状态也变成了 `PUBLISHED`，但是 RocketMQ 消费记录表 `kb_message_record` 一直没有数据。

这说明文章发布的数据库业务已经执行成功，但不能证明 RocketMQ 消息发送和消费成功。

## 二、正确排查顺序

### 1. 检查基础服务状态

先确认 Docker 容器是否真正运行：

```powershell
docker ps
```

需要看到：

```text
rmqnamesrv
rmqbroker
redis1
```

再检查端口：

```powershell
Test-NetConnection localhost -Port 9876
Test-NetConnection localhost -Port 10911
Test-NetConnection localhost -Port 6379
```

期望结果：

```text
TcpTestSucceeded : True
```

其中：

```text
9876  -> RocketMQ NameServer
10911 -> RocketMQ Broker
6379  -> Redis
```

### 2. 检查项目配置

`application.yml` 中需要开启消费者：

```yaml
knowledge:
  rocketmq:
    consumer-enabled: true
```

同时 RocketMQ NameServer 地址需要正确：

```yaml
rocketmq:
  name-server: localhost:9876
```

### 3. 检查文章发布结果

```sql
select id, user_id, title, status, published_at, updated_at
from kb_article
order by id desc
limit 10;
```

如果文章状态是 `PUBLISHED`，只说明文章发布业务成功。

### 4. 检查 MQ 消费记录

```sql
select message_key, topic, tag, consumer_group, status, retry_count, consumed_at, error_message
from kb_message_record
order by id desc
limit 10;
```

成功时应该看到：

```text
topic  = knowledge-article-topic
tag    = ARTICLE_PUBLISHED
status = SUCCESS
```

### 5. 检查 RocketMQ Topic

```powershell
docker exec rmqbroker sh -c "cat /home/rocketmq/store/config/topics.json"
```

成功发送后，应该能看到业务 Topic：

```text
knowledge-article-topic
```

## 三、本次踩到的坑

### 1. 容器存在不等于服务运行

一开始 RocketMQ 容器虽然创建了，但状态是：

```text
Exited
```

这种情况下端口一定不通，项目也无法连接 RocketMQ。

### 2. NameServer 通不代表 Broker 可用

`9876` 是 NameServer 端口，项目发送消息时最终还要连接 Broker。

所以只验证：

```powershell
Test-NetConnection localhost -Port 9876
```

是不够的，还要验证：

```powershell
Test-NetConnection localhost -Port 10911
```

### 3. 文章发布成功不等于 MQ 成功

项目中的发布逻辑是：

```text
更新文章状态 -> 写状态日志 -> 清缓存 -> 发送 RocketMQ 消息
```

其中 RocketMQ 发送失败时，代码只是记录日志，并不会让发布接口失败。

所以前端仍然可能显示：

```text
已发布
```

但 MQ 其实没有成功。

### 4. RocketMQ 客户端和服务端版本不匹配

原项目使用：

```xml
<artifactId>rocketmq-spring-boot-starter</artifactId>
<version>2.3.6</version>
```

该版本实际引入：

```text
rocketmq-client:5.3.2
```

而 Docker 中的 RocketMQ 是：

```text
RocketMQ 4.6.0
```

客户端和服务端版本差距较大，发送消息时出现：

```text
sendDefaultImpl call timeout
```

### 5. 降 starter 版本后又遇到 Spring Boot 兼容问题

将依赖改成：

```xml
<artifactId>rocketmq-spring-boot-starter</artifactId>
<version>2.1.0</version>
```

后，RocketMQ 客户端版本确实变成了：

```text
rocketmq-client:4.6.0
```

但 `rocketmq-spring-boot-starter:2.1.0` 比较老，和当前项目的 Spring Boot 4 自动配置不兼容，导致：

```text
RocketMQTemplate 未启用，跳过文章发布消息
```

也就是说，依赖版本对齐了，但自动配置没有生效。

### 6. Docker Broker 默认注册容器内 IP

Broker 默认向 NameServer 注册的是容器内部地址，例如：

```text
172.18.0.3:10911
```

宿主机上的 Java 项目通过 NameServer 拿到这个地址后，可能连接异常或发送超时。

最终通过配置：

```properties
brokerIP1=127.0.0.1
```

让 Broker 向 NameServer 注册宿主机可访问的地址，解决发送超时问题。

## 四、最终有效方案

### 1. 项目依赖版本

`pom.xml` 中 RocketMQ starter 使用：

```xml
<dependency>
    <groupId>org.apache.rocketmq</groupId>
    <artifactId>rocketmq-spring-boot-starter</artifactId>
    <version>2.1.0</version>
</dependency>
```

这样可以让 RocketMQ Java 客户端版本和 Docker 中的 RocketMQ 4.6.0 对齐。

### 2. 不再依赖 RocketMQTemplate 自动配置

由于 `rocketmq-spring-boot-starter:2.1.0` 和 Spring Boot 4 自动配置不兼容，项目改为使用 RocketMQ 原生客户端：

```text
DefaultMQProducer
DefaultMQPushConsumer
```

相关文件：

```text
project-management/src/main/java/com/money/config/RocketMqClientConfig.java
project-management/src/main/java/com/money/mq/KnowledgeArticleProducer.java
project-management/src/main/java/com/money/mq/KnowledgeArticleConsumer.java
```

关键配置：

```java
producer.setVipChannelEnabled(false);
consumer.setVipChannelEnabled(false);
producer.setNamesrvAddr(nameServer);
consumer.setNamesrvAddr(nameServer);
```

### 3. Broker 配置文件

项目根目录新增：

```text
rocketmq-broker.conf
```

内容：

```properties
brokerClusterName=DefaultCluster
brokerName=broker-a
brokerId=0
listenPort=10911
brokerIP1=127.0.0.1
autoCreateTopicEnable=true
autoCreateSubscriptionGroup=true
namesrvAddr=rmqnamesrv:9876
```

其中最关键的是：

```properties
brokerIP1=127.0.0.1
```

它决定 Broker 注册给 NameServer 的地址。

### 4. Broker 启动命令

不需要修改 Docker 镜像版本，仍然使用当前镜像：

```powershell
docker rm -f rmqbroker

docker run -d --name rmqbroker --network rocketmq-net `
  -p 10909:10909 -p 10911:10911 -p 10912:10912 `
  -e NAMESRV_ADDR=rmqnamesrv:9876 `
  -v "C:\Users\苦酒\Desktop\money\JavaWeb\WebCode\java-web-project\rocketmq-broker.conf:/home/rocketmq/broker.conf" `
  apacherocketmq/rocketmq:latest sh mqbroker -c /home/rocketmq/broker.conf
```

启动后查看日志：

```powershell
docker logs rmqbroker --tail 80
```

期望看到：

```text
The broker[broker-a, 127.0.0.1:10911] boot success
```

## 五、最终验证结果

### 1. 发送日志

成功发送时，后端日志会出现：

```text
文章发布消息发送成功 SendResult [sendStatus=SEND_OK]
```

### 2. 数据库记录

```sql
select id, message_key, topic, tag, consumer_group, status, retry_count, consumed_at, error_message, created_at
from kb_message_record
order by id desc
limit 5;
```

成功结果示例：

```text
topic          = knowledge-article-topic
tag            = ARTICLE_PUBLISHED
consumer_group = knowledge-article-published-consumer-group
status         = SUCCESS
error_message  = NULL
```

### 3. Redis 结果

```powershell
docker exec redis1 redis-cli HGETALL knowledge:article:stats:<文章ID>
```

成功结果：

```text
viewCount
0
favoriteCount
0
```

热榜：

```powershell
docker exec redis1 redis-cli ZREVRANGE knowledge:article:hot:<用户ID> 0 -1 WITHSCORES
```

成功时能看到文章 ID 和分数。

## 六、经验总结

这次问题不是单点错误，而是多个因素叠加：

```text
Docker 容器启动方式
+ RocketMQ 客户端/服务端版本差异
+ Spring Boot 自动配置兼容性
+ Broker 在 Docker 中注册了容器内 IP
+ 业务代码吞掉了 MQ 发送异常
```

以后排查 MQ 问题时，不要只看前端状态，要按下面顺序看：

```text
容器是否运行
端口是否可达
后端是否真正初始化 producer/consumer
发送日志是否 SEND_OK
RocketMQ 是否出现业务 Topic
消费表是否有 SUCCESS
Redis/业务副作用是否生效
```

其中最有价值的判断点是：

```text
文章表 PUBLISHED，只说明业务发布成功；
kb_message_record SUCCESS，才说明 MQ 发送和消费链路成功。
```
