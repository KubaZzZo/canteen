# 校园食堂微信小程序后端接口

## 项目简介

为校园食堂场景下的微信小程序提供后端接口服务，支持微信授权登录、帖子评论点赞收藏、实时评论推送、高并发处理、管理员权限控制等功能。

## 技术栈

- **框架**: Spring Boot 2.6.13
- **数据库**: MySQL 8.0+
- **缓存**: Redis 6.0+
- **ORM**: MyBatis-Plus 3.5.12
- **认证**: JWT
- **文档**: Swagger3 + Knife4j
- **实时通信**: WebSocket
- **其他**: Lombok、FastJSON

## 功能特性

### 用户功能
- 微信小程序登录
- 用户信息管理
- 学号绑定
- 个人帖子/评论/点赞/收藏管理

### 帖子功能
- 帖子发布/浏览
- 帖子点赞/收藏
- 帖子搜索（关键词、标签）
- 置顶帖子展示
- 帖子举报

### 评论功能
- 评论发布/浏览
- 评论回复（支持多级回复）
- 评论点赞/取消点赞
- 实时评论推送（WebSocket）
- 评论限流控制

### 店铺功能
- 店铺列表/详情
- 店铺评论
- 店铺搜索

### 管理功能
- 帖子管理（置顶/删除）
- 评论管理（删除）
- 权限控制（管理员/超级管理员）

## 快速开始

### 环境要求

- JDK 1.8+
- MySQL 8.0+
- Redis 6.0+
- Maven 3.6+

### 安装步骤

1. **克隆项目**
   ```bash
   git clone <repository-url>
   cd canteen
   ```

2. **创建数据库**
   ```bash
   # 执行数据库初始化脚本
   mysql -u root -p < src/main/resources/sql/init.sql
   ```

3. **配置文件**
   
   修改 `src/main/resources/application.yml` 中的配置：
   ```yaml
   spring:
     datasource:
       url: jdbc:mysql://localhost:3306/canteen?useUnicode=true&characterEncoding=utf8&useSSL=false&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true
       username: your_username
       password: your_password
     redis:
       host: localhost
       port: 6379
       password: your_redis_password
   
   wechat:
     mini-program:
       app-id: your_wechat_app_id
       app-secret: your_wechat_app_secret
   ```

4. **启动项目**
   ```bash
   mvn spring-boot:run
   ```

5. **访问接口文档**
   
   启动成功后访问：http://localhost:8080/api/doc.html

## API 接口说明

### 用户接口 (/api/user)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/user/wxlogin` | POST | 微信登录 | 否 |
| `/user/bind-student-number` | POST | 绑定学号 | 是 |
| `/user/info` | GET | 获取用户信息 | 是 |
| `/user/info` | PUT | 更新用户信息 | 是 |
| `/user/posts` | GET | 我发布的帖子 | 是 |
| `/user/comments` | GET | 我发布的评论 | 是 |
| `/user/likes` | GET | 我点赞的帖子 | 是 |
| `/user/collects` | GET | 我收藏的帖子 | 是 |

### 店铺接口 (/api/stores)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/stores` | GET | 获取店铺列表 | 否 |
| `/stores/{id}` | GET | 获取店铺详情 | 否 |
| `/stores/{id}/comments` | GET | 获取店铺评论 | 否 |
| `/stores/{id}/comments` | POST | 添加店铺评论 | 是 |

### 帖子接口 (/api/posts)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/posts` | GET | 获取帖子列表 | 否 |
| `/posts` | POST | 发布帖子 | 是 |
| `/posts/pinned` | GET | 获取置顶帖子 | 否 |
| `/posts/{id}` | GET | 获取帖子详情 | 否 |
| `/posts/{id}/like` | POST | 点赞帖子 | 是 |
| `/posts/{id}/like` | DELETE | 取消点赞 | 是 |
| `/posts/{id}/collect` | POST | 收藏帖子 | 是 |
| `/posts/{id}/collect` | DELETE | 取消收藏 | 是 |
| `/posts/{id}/comments` | GET | 获取帖子评论 | 否 |
| `/posts/{id}/comments` | POST | 发表评论 | 是 |
| `/posts/{id}/report` | POST | 举报帖子 | 是 |

### 评论操作接口 (/api/comments)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/comments/{id}/like` | POST | 点赞评论 | 是 |
| `/comments/{id}/like` | DELETE | 取消点赞评论 | 是 |

### 文件上传接口 (/api/upload)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/upload/image` | POST | 上传单张图片 | 是 |
| `/upload/images` | POST | 批量上传图片 | 是 |
| `/upload/image` | DELETE | 删除图片 | 是 |

### 测试接口 (/api/test)

| 接口 | 方法 | 说明 | 是否需要登录 |
|------|------|------|-------------|
| `/test/hello` | GET | 服务健康检查 | 否 |
| `/test/info` | GET | 获取系统信息 | 否 |
| `/test/mock-login` | POST | 模拟登录获取Token | 否 |
| `/test/wechat-login` | POST | 微信登录测试 | 否 |
| `/test/database-status` | GET | 数据库状态检查 | 否 |
| `/test/init-data` | POST | 初始化测试数据 | 否 |
| `/test/clear-data` | POST | 清理测试数据 | 否 |

### 管理员接口 (/api/admin)

| 接口 | 方法 | 说明 | 权限要求 |
|------|------|------|----------|
| `/admin/posts/{id}/pin` | POST | 置顶帖子 | 管理员 |
| `/admin/posts/{id}/pin` | DELETE | 取消置顶 | 管理员 |
| `/admin/posts/{id}` | DELETE | 删除帖子 | 管理员 |
| `/admin/comments/{id}` | DELETE | 删除评论 | 管理员 |

## WebSocket 实时推送

### 连接地址
```
ws://localhost:8080/api/ws/comments/{postId}
```

### 消息格式
```json
{
  "type": "NEW_COMMENT",
  "postId": 1,
  "commentId": 123,
  "userId": 456,
  "username": "用户昵称",
  "avatar": "用户头像URL",
  "content": "评论内容",
  "parentId": null,
  "createTime": "2024-01-01T12:00:00"
}
```

## 数据库设计

项目包含9张核心数据表：

1. `user` - 用户表
2. `store` - 店铺表
3. `store_comment` - 店铺评论表
4. `post` - 帖子表
5. `post_comment` - 帖子评论表
6. `post_like` - 帖子点赞表
7. `post_collect` - 帖子收藏表
8. `post_report` - 帖子举报表
9. `comment_like` - 评论点赞表

详细的表结构请参考：
- `src/main/resources/sql/init.sql` - 初始建表脚本
- `src/main/resources/sql/update.sql` - 更新脚本（新增评论点赞表）

## 部署说明

### 开发环境
```bash
mvn spring-boot:run
```

### 生产环境
```bash
# 打包
mvn clean package -DskipTests

# 运行
java -jar target/canteen-0.0.1-SNAPSHOT.jar
```

### Docker 部署
```dockerfile
FROM openjdk:8-jre-alpine
COPY target/canteen-0.0.1-SNAPSHOT.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 注意事项

1. **微信配置**: 需要在微信公众平台配置小程序的 AppID 和 AppSecret
2. **Redis配置**: 用于JWT Token缓存和限流控制
3. **文件上传**: 需要配置文件上传路径和允许的文件类型
4. **HTTPS**: 生产环境建议使用HTTPS，微信小程序要求HTTPS
5. **跨域**: 已配置CORS支持，可根据需要调整
6. **监控**: 已集成Spring Boot Actuator，可通过 `/actuator` 访问监控端点
7. **缓存**: 支持热门帖子、店铺信息等业务数据缓存

## 开发规范

- 使用统一的响应格式 `ResponseResult<T>`
- 异常统一通过 `GlobalExceptionHandler` 处理
- 使用 `@LoginUser` 注解获取当前登录用户
- 使用 `@RequireRole` 注解进行权限控制
- 数据库操作使用 MyBatis-Plus
- 缓存操作使用封装的 `RedisUtils`

## 联系方式

如有问题，请联系开发团队：dev@campus.edu
