# CampusMate Backend

这是 CampusMate 校园搭子小程序的本地开发后端。

## 技术栈

- Java 17
- Spring Boot 3.x
- Maven
- MyBatis-Plus
- MySQL 8.x
- Lombok
- Spring MVC HandlerInterceptor

## 本地运行

1. 使用 MySQL Workbench 依次执行：

```text
sql/init.sql
sql/v1.2.1_update.sql
sql/v1.3_update.sql
```

2. 修改 `src/main/resources/application.yml` 中的数据库配置：

```yaml
spring:
  datasource:
    username: root
    password: root
```

3. 在 IntelliJ IDEA 中运行：

```text
com.campusmate.CampusMateApplication
```

后端地址：

```text
http://localhost:8080
```

接口基础地址：

```text
http://localhost:8080/api
```

## V1.3 登录体系

当前版本已经从“模拟登录 + 前端传 userId”升级为：

```text
Token 登录 + 当前用户上下文
```

核心接口：

```text
POST /api/auth/wx-login
GET  /api/auth/me
POST /api/auth/logout
PUT  /api/users/profile
```

登录成功后，后端返回：

```json
{
  "token": "uuid-token",
  "userInfo": {}
}
```

后续请求需要携带：

```text
Authorization: Bearer <token>
```

后端通过 `TokenInterceptor` 校验 token，并通过 `LoginUserHolder` 获取当前用户 ID。

## Mock 微信登录

当前 `application.yml` 默认：

```yaml
campusmate:
  auth:
    mode: mock
    token-expire-days: 7
```

`mock` 模式不会请求微信服务器，而是根据 code 生成模拟 openid。

本地测试 code：

```text
dev_ouyang  -> mock_ouyang
dev_linyi   -> mock_linyi
dev_chengxi -> mock_chengxi
```

这个模式只能用于本地开发和演示，不能直接作为正式微信登录上线。

## 正式微信登录预留

正式开发时，登录流程应该是：

```text
小程序 wx.login()
↓
前端把 code 发给后端
↓
后端用 appid + appsecret + code 请求微信 code2Session
↓
微信返回 openid / session_key / unionid
↓
后端用 openid 查 user / 创建 user
↓
后端生成系统 token
↓
小程序保存 token 并在后续请求中携带
```

正式上线需要：

- 微信小程序真实 `appid`
- 微信小程序 `appsecret`
- 公网服务器
- HTTPS 域名
- 微信公众平台合法请求域名配置
- 在后端保护 `appsecret`，不能放到小程序前端

## 数据库脚本

```text
sql/init.sql
```

创建数据库、基础表和测试数据。

```text
sql/v1.2.1_update.sql
```

增加活动结束时间、报名截止时间、进行中状态、申请更新时间等。

```text
sql/v1.3_update.sql
```

增加登录相关字段和 `user_token` 表。

## 主要表

```text
user              用户表
partner_post      搭子帖子表
partner_join      报名 / 申请 / 成员关系表
notification      通知表
user_token        登录 token 表
```

## 接口测试

Apifox 测试清单见：

```text
API_TESTS.md
```

V1.3 之后，除公开帖子列表和帖子详情外，大部分接口都需要先登录拿 token。
