# 抽奖系统

一个支持**管理员后台 + 普通用户端**双角色的抽奖平台。管理员可以创建邀请制 / 公开制活动、管理奖品、审核报名、发起抽奖；普通用户注册登录后可以报名公开活动，等待审核通过后参与抽奖。抽奖结果通过短信和邮件通知中奖者。

## 功能

- **双角色**：管理员（ADMIN）与普通用户（NORMAL），接口级权限隔离
- **两类活动**：邀请制（管理员圈选人员）与公开制（用户自主报名 + 管理员审核）
- **报名审核**：报名记录与参与名单分表管理，审核通过才进入抽奖候选池
- **异步抽奖**：抽奖接口只投递消息，消费端完成校验、状态扭转、落库与通知
- **奖品图片上传**：本地目录存储，通过 `/pic/**` 映射访问
- **短信验证码**：注册与验证码登录均走阿里云短信认证
- **中奖通知**：短信 + 邮件（QQ 邮箱 SMTP）

## 技术栈

| 技术 | 版本 | 用途 |
|---|---|---|
| Java | 17 | 运行环境 |
| Spring Boot | 4.1.2 | Web、容器、自动装配 |
| MyBatis-Plus | 3.5.18 | ORM、LambdaQuery |
| MySQL | 8.0 | 业务数据 |
| Redis | — | 活动详情缓存、短信验证码 |
| RabbitMQ | — | 抽奖异步解耦 |
| JJWT | 0.11.5 | 无状态令牌 |
| Hutool | 5.8.48 | AES 加解密、验证码生成 |
| 阿里云 dypnsapi | 2.0.0 | 短信认证 |
| Spring Mail | 随 Boot | 中奖邮件 |

## 架构

```
表现层  静态页面 → Controller → LoginInterceptor（JWT + @RequireAdmin）
业务层  ActivityService / DrawPrizeService / UserService
数据层  Mapper（MyBatis-Plus）、RedisUtil、JWT/AES 工具
外部    MySQL / Redis / RabbitMQ / 阿里云短信 / SMTP
```

设计要点：

- `activity_enrollment`（报名申请单）与 `activity_user`（参与名单）分离，抽奖模块只读后者
- 活动详情走 Cache-Aside，缓存异常只降级不阻断业务
- 抽奖链路：校验参与人数 → 前端随机取 N 人 → 投递 MQ → 消费端落库并并发通知

## 目录结构

```
src/main/java/org/example/lotterysystem/
├── common/          工具类、错误码、拦截器、登录上下文、自定义注解
├── controller/      接口层（param 入参 / result 出参 / handler 全局异常）
├── dao/             dataobject、mapper、加密 TypeHandler
└── service/         业务接口与实现、dto、enums、mq 消费者
src/main/resources/
├── static/          14 个前端页面
├── logback-spring.xml
└── application*.yaml
db/schema.sql        数据库结构（仅建表，不含数据）
docs/面试准备.md      项目技术要点与面试题整理
```

## 快速开始

### 1. 准备中间件

需要本机或可访问的 **MySQL 8**、**Redis**、**RabbitMQ**。

RabbitMQ 若使用自定义账号，记得授权 vhost，否则会报 `reply-code=530 NOT_ALLOWED`：

```bash
rabbitmqctl add_user your_mq_user your_mq_password
rabbitmqctl set_permissions -p / your_mq_user ".*" ".*" ".*"
```

### 2. 建库建表

```bash
mysql -u root -p < db/schema.sql
```

脚本会创建 `lottery_system` 库和 7 张表。

### 3. 填写配置

复制模板并替换占位值：

```bash
cp src/main/resources/application-test-example.yaml src/main/resources/application-test.yaml
```

需要替换的项：

| 配置 | 说明 |
|---|---|
| `spring.datasource.*` | 数据库地址、账号、密码 |
| `spring.data.redis.*` | Redis 地址（有密码要取消注释） |
| `spring.rabbitmq.*` | MQ 地址与账号 |
| `spring.mail.*` | 发件邮箱与授权码 |
| `sms.*` | 阿里云短信签名、AccessKey |
| `pic.local-path` | 奖品图片目录，需提前创建且有写权限 |
| `jwt.secret` | **令牌签名密钥，至少 32 字节**，用 `openssl rand -hex 32` 生成 |
| `encrypt.aes-key` | 敏感字段 AES 密钥（16/24/32 字节），必须与库中已有密文匹配 |

> 本仓库不包含任何真实配置。`application-dev.yaml` / `application-test.yaml` 已被 `.gitignore` 排除。

### 4. 启动

```bash
mvn clean package -DskipTests
java -jar target/lotterysystem-0.0.1-SNAPSHOT.jar
```

默认使用 `application.yaml` 中 `spring.profiles.active` 指定的 profile（当前为 `test`）。
也可以运行时覆盖：

```bash
java -jar target/lotterysystem-0.0.1-SNAPSHOT.jar --spring.profiles.active=dev
```

浏览器访问：

- 管理员登录：`http://localhost:8080/blogin.html`
- 用户登录：`http://localhost:8080/user-blogin.html`
- 用户注册：`http://localhost:8080/user-register.html`

## 初始化管理员

出于安全考虑，**接口不允许匿名创建管理员账号**（`/register` 匿名只能注册普通用户）。

首次使用请先通过用户端注册一个账号，再把它提升为管理员：

```sql
UPDATE `user` SET identity = 'ADMIN' ORDER BY id DESC LIMIT 1;
```

或者指定手机号对应的记录（注意 `phone_number` 是密文，不能直接用明文匹配）：

```sql
SELECT id, user_name, identity FROM `user`;
UPDATE `user` SET identity = 'ADMIN' WHERE id = <上一步查到的主键>;
```

> ⚠️ 不要手工往 `user` 表插明文手机号。`phone_number` 由 `EncryptTypeHandler` 做 AES 加密存储，写入明文会导致登录时解密失败。

## 主要接口

| 模块 | 接口 | 权限 |
|---|---|---|
| 用户 | `POST /register` | 公开（创建 ADMIN 需管理员 token） |
| | `POST /password/login`、`POST /message/login` | 公开 |
| | `GET /verification-code/send` | 公开 |
| | `GET /base-user/find-list` | 管理员 |
| 活动 | `POST /activity/create` | 管理员 |
| | `GET /activity/find-list`、`GET /activity-detail/find` | 登录 |
| | `POST /activity/enroll` | 登录 |
| | `GET /activity/enrollment/my` | 登录 |
| | `GET /activity/enrollment/list` | 管理员 |
| | `POST /activity/enrollment/review` | 管理员 |
| 奖品 | `POST /prize/create`、`POST /pic/upload` | 管理员 |
| | `GET /prize/find-list` | 登录 |
| 抽奖 | `POST /draw-prize` | 管理员 |
| | `POST /winning-records/show` | 公开 |

鉴权方式：请求头带 `user_token`，值为登录返回的 JWT。

## 已知限制

这是一个学习性质的项目，以下问题在生产环境中需要处理：

- **`jwt.secret` 未配置时会退化为代码内置的默认密钥**，而该默认值在仓库里是公开的，等于没有签名保护。部署时务必配置
- `encrypt.aes-key` 同理，虽然可配置，但默认值与历史密文绑定，轮换需要先做数据迁移
- 密码使用 SHA-256 无盐存储，应改为 BCrypt / Argon2
- 缓存只靠 TTL 兜底，写操作不主动失效；MQ 无死信队列与消费幂等
- 短信验证码无发送频控，使用后未立即失效
- 抽奖为纯异步，接口返回成功不代表抽奖完成，结果需查询中奖名单
- 缺少单元测试

## 文档

- [面试准备与技术要点](docs/面试准备.md)
