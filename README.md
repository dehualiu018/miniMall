# miniMall

一个用于入职前练手的简易商城项目。项目不追求业务复杂度，主要目的是用一个完整但较小的流程覆盖 Spring Boot、MySQL、Redis、RocketMQ 等基础知识点。

## 项目功能

- 用户注册
- 手机号登录
- 商品列表和商品详情
- 创建订单
- 查询订单
- 商品详情 Redis 缓存
- 下单 Redis 分布式锁
- 下单成功后发送 RocketMQ 订单消息
- Vue 前端本地演示页面
- Knife4j 接口文档

## 技术栈

后端：

- JDK 21
- Spring Boot 3.3.6
- Spring MVC
- MyBatis
- MySQL
- Redis
- RocketMQ
- Lombok
- Knife4j

前端：

- Vue 3
- Vite
- Axios
- Element Plus

## 知识点覆盖说明

### 1. Spring Boot 相关

| 要求 | 项目中的体现 |
| --- | --- |
| MVC | `controller`、`service`、`mapper` 分层，接口入口在 `UserController`、`ProductController`、`OrderController` |
| 依赖注入 | 使用 Spring Bean 管理对象，并通过 Lombok 的 `@RequiredArgsConstructor` 做构造器注入 |
| 事务 | `OrderService#createOrder` 使用 `@Transactional`，下单时扣库存、创建订单、创建订单明细在同一个事务中完成 |
| AOP | `ControllerLogAspect` 使用 `@Around` 统计 Controller 接口耗时 |
| 拦截器 | `UserContextInterceptor` 拦截 `/api/orders/**`，校验请求头 `X-User-Id` |

### 2. 数据库相关

| 要求 | 项目中的体现 |
| --- | --- |
| 基本 SQL | MyBatis XML 中包含 `select`、`insert`、`update` 等 SQL |
| 索引 | `schema.sql` 中创建了手机号唯一索引、商品状态索引、订单用户索引、订单号唯一索引 |
| 事务概念 | 下单流程使用数据库事务保证库存、订单、订单明细数据一致 |

主要 SQL 文件：

```text
src/main/resources/db/schema.sql
```

主要 Mapper：

```text
src/main/resources/mapper/
```

### 3. Redis 相关

| 要求 | 项目中的体现 |
| --- | --- |
| 核心概念 | 使用 Redis 保存热点商品详情缓存 |
| Redis 数据结构 | 使用 String 类型保存商品详情缓存和分布式锁 key |
| 分布式锁 | `RedisLockService` 使用 `setIfAbsent` 实现下单锁，避免同一用户对同一商品重复并发下单 |

Redis 使用位置：

```text
src/main/java/com/example/minimall/service/ProductService.java
src/main/java/com/example/minimall/service/RedisLockService.java
src/main/java/com/example/minimall/service/OrderService.java
```

Redis key 示例：

```text
product:detail:{productId}
lock:order:{userId}:{productId}
```

### 4. RocketMQ 相关

| 要求 | 项目中的体现 |
| --- | --- |
| 核心概念 | 使用 Topic、Tag、Producer、Consumer 完成订单消息流转 |
| 生产者 | `OrderEventProducer` 在订单创建成功后发送订单创建消息 |
| 消费者 | `OrderEventConsumer` 监听订单消息并打印处理日志 |

RocketMQ 默认不强制启用，避免本机没有 RocketMQ 时项目无法启动。需要演示 RocketMQ 时，使用 `mq` profile 启动。

相关代码：

```text
src/main/java/com/example/minimall/mq/OrderEventProducer.java
src/main/java/com/example/minimall/mq/OrderEventConsumer.java
src/main/java/com/example/minimall/mq/OrderCreatedEvent.java
```

## 项目结构

```text
miniMall
├─ src/main/java/com/example/minimall
│  ├─ common        通用响应和异常处理
│  ├─ config        Redis、AOP、拦截器配置
│  ├─ controller    MVC 控制层
│  ├─ dto           请求和响应对象
│  ├─ entity        数据库实体
│  ├─ mapper        MyBatis Mapper
│  ├─ mq            RocketMQ 生产者和消费者
│  └─ service       业务逻辑
├─ src/main/resources
│  ├─ db/schema.sql 数据库建表和初始化数据
│  └─ mapper        MyBatis XML SQL
└─ mall-web         Vue 前端
```

## 环境要求

- JDK 21
- Maven 3.9+
- MySQL 8
- Redis
- Node.js 20+
- RocketMQ 5.x，可选

## 初始化数据库

先确认 MySQL 已启动，然后执行：

```sql
source D:/AAA_JavaLearning/code/IDEA/miniMall/src/main/resources/db/schema.sql;
```

如果 MySQL 用户名或密码不是 `root/root`，修改：

```text
src/main/resources/application.yml
```

## 启动后端

普通启动：

```bash
mvn spring-boot:run
```

启用 RocketMQ：

```powershell
$env:SPRING_PROFILES_ACTIVE="mq"
mvn spring-boot:run
```

后端地址：

```text
http://localhost:8080
```

Knife4j 地址：

```text
http://localhost:8080/doc.html
```

## 启动前端

```bash
cd mall-web
npm install
npm run dev
```

前端地址：

```text
http://127.0.0.1:5173
```

前端通过 Vite 代理访问后端接口：

```text
/api -> http://localhost:8080
```

## 接口示例

注册用户：

```bash
curl -X POST http://localhost:8080/api/users/register ^
  -H "Content-Type: application/json" ^
  -d "{\"username\":\"zhangsan\",\"phone\":\"13800000000\"}"
```

手机号登录：

```bash
curl -X POST http://localhost:8080/api/users/login ^
  -H "Content-Type: application/json" ^
  -d "{\"phone\":\"13800000000\"}"
```

查询商品：

```bash
curl http://localhost:8080/api/products
curl http://localhost:8080/api/products/1
```

创建订单：

```bash
curl -X POST http://localhost:8080/api/orders ^
  -H "Content-Type: application/json" ^
  -H "X-User-Id: 1" ^
  -d "{\"productId\":1,\"quantity\":1}"
```

查询订单：

```bash
curl -H "X-User-Id: 1" http://localhost:8080/api/orders/1
```

## 测试和构建

后端测试：

```bash
mvn test
```

前端构建：

```bash
cd mall-web
npm run build
```

## 说明

这是一个学习型小项目，所以登录功能采用手机号登录，没有加入密码加密、JWT、权限系统等复杂内容。项目重点放在 Spring Boot 分层开发、数据库事务、Redis 缓存和锁、RocketMQ 消息发送消费这些基础能力上。
