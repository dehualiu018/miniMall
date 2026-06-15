# miniMall

简易商城项目。
<img width="1910" height="925" alt="51a0f6293a6d317d08489fbe84fe03b8" src="https://github.com/user-attachments/assets/e98fdf7d-5478-4655-b908-9b80c5e7015d" />
<img width="1910" height="925" alt="e277a2196887bbeba10bac935f2abd74" src="https://github.com/user-attachments/assets/640f709c-0a03-4a10-9673-5b38f2874810" />

## 项目功能

- 用户注册
- 手机号登录
- 商品列表和商品详情
- 创建订单
- 查询订单
- 商品详情 Redis 缓存
- 下单 Redis 分布式锁
- 下单成功后发送 RocketMQ 订单消息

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

## 用到的知识点

| --- | --- |
| MVC |`controller`、`service`、`mapper` 分层，接口入口在 `UserController`、`ProductController`、`OrderController` |
| 依赖注入 | 使用Spring Bean管理对象，并通过Lombok的`@RequiredArgsConstructor`做构造器注入 |
| 事务 | `OrderService#createOrder` 使用 `@Transactional`，下单时扣库存、创建订单、创建订单明细在同一个事务中完成 |
| AOP | `ControllerLogAspect` 使用 `@Around` 统计 Controller 接口耗时 |
| 拦截器 | `UserContextInterceptor` 拦截 `/api/orders/**`，校验请求头`X-User-Id` |

| --- | --- |
| 基本SQL| 包含 `select`、`insert`、`update` 等 SQL |
| 索引 | `schema.sql` 中创建了手机号唯一索引、商品状态索引、订单用户索引、订单号唯一索引 |
| 事务概念 | 下单流程使用数据库事务保证库存、订单、订单明细数据一致 |

| --- | --- |
| Redis 数据结构 | 使用String类型保存商品详情缓存和分布式锁key |
| 分布式锁 | `RedisLockService`使用`setIfAbsent`实现下单锁，避免同一用户对同一商品重复并发下单 |

| --- | --- |
| MQ | 使用Topic、Tag、Producer、Consumer完成订单消息流转 |
| 生产者 | `OrderEventProducer`在订单创建成功后发送订单创建消息 |
| 消费者 | `OrderEventConsumer`监听订单消息并打印处理日志 |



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
└─ src/main/resources
   ├─ db/schema.sql 数据库建表和初始化数据
   └─ mapper        MyBatis XML SQL
```

## 说明

登录功能采用手机号登录，没有加入密码加密、JWT、权限系统等内容。项目重点放在了Spring Boot分层开发、数据库事务、Redis 缓存和锁、RocketMQ消息发送消费这些地方上。
