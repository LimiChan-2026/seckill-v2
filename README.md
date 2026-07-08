# seckill

一个基于 Spring Boot 的秒杀系统练习项目，主要用于学习高并发场景下的库存扣减、订单生成、缓存、消息队列和接口限流等处理方式。

项目中保留了一些不同阶段的实现思路，当前主要使用 Redis 预减库存和 RabbitMQ 异步处理秒杀请求。

## 技术栈

- Java 8
- Spring Boot 2.5.4
- MyBatis-Plus
- Thymeleaf
- MySQL
- Redis
- RabbitMQ
- Maven

## 主要功能

- 用户登录和 Cookie/Redis 会话
- 商品列表页和详情页缓存
- 秒杀商品库存预热
- Redis 预减库存
- 防重复下单
- RabbitMQ 异步下单
- 动态秒杀地址
- 验证码校验
- 接口限流
- 订单查询

## 运行环境

本地需要准备：

- JDK 8
- MySQL
- Redis
- RabbitMQ

数据库需要提前创建 `seckill` 库和相关业务表。表结构可以参考 `src/main/resources/mapper` 下的 Mapper 配置和 `src/main/java/com/hspedu/seckill/pojo` 下的实体类。

## 配置

项目配置在 `src/main/resources/application.yml` 中，敏感信息通过环境变量传入。常用变量如下：

- `MYSQL_URL`
- `MYSQL_USERNAME`
- `MYSQL_PASSWORD`
- `REDIS_HOST`
- `REDIS_PORT`
- `REDIS_DATABASE`
- `RABBITMQ_HOST`
- `RABBITMQ_PORT`
- `RABBITMQ_USERNAME`
- `RABBITMQ_PASSWORD`
- `RABBITMQ_VIRTUAL_HOST`

PowerShell 示例：

```powershell
$env:MYSQL_URL="jdbc:mysql://localhost:3306/seckill?useUnicode=true&characterEncoding=utf-8&useSSL=false&serverTimezone=Asia/Shanghai"
$env:MYSQL_USERNAME="root"
$env:MYSQL_PASSWORD="your_password"
$env:REDIS_HOST="localhost"
$env:RABBITMQ_HOST="localhost"
$env:RABBITMQ_USERNAME="guest"
$env:RABBITMQ_PASSWORD="guest"
```

## 启动

Windows：

```powershell
.\mvnw.cmd spring-boot:run
```

macOS/Linux：

```bash
./mvnw spring-boot:run
```

启动后访问：

```text
http://localhost:8080/login/toLogin
```

## 测试用户

`src/main/java/com/hspedu/seckill/util/UserUtil.java` 可以用于生成测试用户和压测配置。它使用下面的环境变量连接测试数据库：

- `SECKILL_TEST_DB_URL`
- `SECKILL_TEST_DB_USERNAME`
- `SECKILL_TEST_DB_PASSWORD`

使用前请确认数据库表结构已经准备好，避免误写入本地不想修改的数据库。

## 说明

这是一个学习项目，重点放在秒杀流程和常见优化手段上。生产环境还需要补充更完整的配置隔离、数据库脚本、日志、监控、异常处理和安全策略。

## 许可证

MIT License
