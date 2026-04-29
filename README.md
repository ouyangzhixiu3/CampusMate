# CampusMate 校园搭子

CampusMate 是一个面向大学生的校园搭子微信小程序本地开发项目。用户可以发布学习、吃饭、运动、项目、游戏等搭子活动，其他用户可以申请加入，发布人审核后形成完整的轻社交闭环。

当前项目定位是 **0 元本地运行版**，适合课程设计、毕业设计原型、本地演示和二次开发。

## 项目结构

```text
campus/
├── campus-mate-backend       # Java 17 + Spring Boot 3 后端
└── campus-mate-miniprogram   # 微信小程序原生前端
```

## 技术栈

后端：

- Java 17
- Spring Boot 3.x
- Maven
- MyBatis-Plus
- MySQL 8.x
- Lombok
- Spring MVC HandlerInterceptor

小程序：

- 微信小程序原生开发
- WXML
- WXSS
- JavaScript
- wx.request

本地开发工具：

- IntelliJ IDEA
- MySQL Workbench
- 微信开发者工具
- Apifox

## 当前功能

V1.3 已完成：

- Token 登录
- 当前用户上下文
- 用户资料完善
- 发布搭子
- 首页列表、分类筛选、关键词搜索
- 搭子详情
- 申请加入
- 发布人审核通过 / 拒绝
- 满员自动关闭申请
- 待审核撤回
- 已通过成员退出
- 退出后重新申请
- 发布人取消 / 结束活动
- 活动成员列表
- 我的发布
- 我的加入
- 我的申请
- 通知中心
- 设置页退出登录

## 不包含的内容

当前版本不接入：

- 正式微信登录 code2Session
- Spring Security
- Redis
- Docker
- Nginx
- 微信支付
- 短信验证码
- 对象存储
- 图片上传
- 后台管理系统
- 线上部署配置

## 数据库初始化

数据库名：

```text
campus_mate
```

使用 MySQL Workbench 依次执行：

```text
D:\campus\campus-mate-backend\sql\init.sql
D:\campus\campus-mate-backend\sql\v1.2.1_update.sql
D:\campus\campus-mate-backend\sql\v1.3_update.sql
```

说明：

- `init.sql`：创建基础数据库、基础表、测试数据。
- `v1.2.1_update.sql`：增加活动结束时间、报名截止时间、进行中状态等。
- `v1.3_update.sql`：增加登录相关字段和 `user_token` 表。

如果是全新数据库，按上面顺序执行即可。  
如果已经执行过前两个脚本，只需要补执行 `v1.3_update.sql`。

## 后端运行

进入后端目录：

```text
D:\campus\campus-mate-backend
```

确认 `src/main/resources/application.yml` 中数据库账号密码正确：

```yaml
spring:
  datasource:
    url: jdbc:mysql://localhost:3306/campus_mate?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Shanghai&allowPublicKeyRetrieval=true&useSSL=false
    username: root
    password: root
```

在 IntelliJ IDEA 中运行：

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

也可以在后端目录运行：

```powershell
.\run-backend.ps1
```

## 小程序运行

微信开发者工具打开目录：

```text
D:\campus\campus-mate-miniprogram
```

不要打开 `D:\campus`，也不要打开后端目录。

本地调试阶段需要关闭：

```text
不校验合法域名、web-view、TLS 版本以及 HTTPS 证书
```

小程序接口配置在：

```text
campus-mate-miniprogram/utils/config.js
```

默认：

```js
baseUrl: 'http://localhost:8080/api'
```

## V1.3 登录实现

当前“微信一键登录”是本地 mock 实现，适合本地开发，不是真实微信登录。

当前流程：

```text
小程序 wx.login()
↓
拿到 code
↓
POST /api/auth/wx-login
↓
后端 campusmate.auth.mode = mock
↓
后端不请求微信服务器
↓
根据 code 生成模拟 openid
↓
查 user / 创建 user
↓
生成 UUID token
↓
保存到 user_token 表
↓
返回 token + userInfo
```

登录成功后，小程序会把 token 存到本地 storage。后续请求会自动带上：

```text
Authorization: Bearer <token>
```

后端通过 `TokenInterceptor` 校验 token，并通过 `LoginUserHolder` 保存当前用户 ID。

## 本地测试账号

登录页提供三个本地测试账号：

```text
欧阳同学
林一同学
程曦同学
```

它们会分别使用 mock code：

```text
dev_ouyang
dev_linyi
dev_chengxi
```

后端会映射到：

```text
mock_ouyang
mock_linyi
mock_chengxi
```

这样可以在本地验证：

- A 用户发布活动
- B 用户申请加入
- A 用户审核通过 / 拒绝
- B 用户退出 / 撤回
- 通知中心变化

## 正式微信登录应该怎么做

正式上线时，不能继续使用 mock openid。

真实开发流程应该是：

```text
小程序 wx.login()
↓
拿到 code
↓
POST /api/auth/wx-login
↓
后端使用 appid + appsecret + code 请求微信 code2Session 接口
↓
微信返回 openid / session_key / unionid
↓
后端用 openid 查 user / 创建 user
↓
后端生成自己系统的 token
↓
小程序保存 token
↓
后续接口带 Authorization
```

当前项目已经预留：

```yaml
campusmate:
  auth:
    mode: mock
```

以后可以改成：

```yaml
campusmate:
  auth:
    mode: wechat
```

然后在后端 `AuthServiceImpl` 中实现真实 `code2Session` 调用。

正式上线还需要：

- 注册微信小程序并获取真实 `appid`
- 在微信公众平台获取 `appsecret`
- 后端部署到公网服务器
- 配置 HTTPS 域名
- 在微信公众平台配置合法请求域名
- 小程序端开启合法域名校验
- 保护 `appsecret`，不要写到小程序前端

## 核心业务规则

### 帖子人数

`partner_post.current_people` 包含发布人。

发布帖子时：

```text
current_people = 1
```

发布人不写入 `partner_join`。

成员列表由两部分组成：

```text
发布人：partner_post.user_id
普通成员：partner_join.status = 2
```

### 帖子状态

```text
1 招募中
2 已满员
3 已结束
4 已取消
5 进行中
```

### 申请状态

```text
1 待审核
2 已通过
3 已拒绝
4 已退出
5 已取消
```

### 时间规则

- 活动必须有开始时间和结束时间。
- 结束时间必须晚于开始时间。
- 报名截止时间默认等于开始时间。
- 活动开始后不能申请。
- 活动开始后不能审核通过。
- 活动开始后普通成员不能在线退出。
- 达到开始时间后帖子自动变为进行中。
- 达到结束时间后帖子自动变为已结束。

### 申请和审核

- 申请加入只创建 `partner_join.status = 1`，不增加人数。
- 发布人通过后，`status = 2`，帖子 `current_people + 1`。
- 满员后，帖子 `status = 2`，其他待审核申请自动变为 `status = 5`。
- 被拒绝后默认不能重复申请。
- 已退出或已取消后，如果活动仍可申请，可以重新申请，但必须重新审核。

## API 测试

Apifox 测试清单：

```text
campus-mate-backend/API_TESTS.md
```

V1.3 中，除帖子列表和帖子详情外，大部分业务接口都需要：

```text
Authorization: Bearer <token>
```

先调用：

```text
POST /api/auth/wx-login
```

拿到 token 后再测试其他接口。

## GitHub 上传建议

建议上传：

```text
campus-mate-backend/src
campus-mate-backend/sql
campus-mate-backend/pom.xml
campus-mate-backend/API_TESTS.md
campus-mate-backend/README.md
campus-mate-miniprogram
README.md
```

不要上传：

```text
campus-mate-backend/target
campus-mate-backend/.idea
campus-mate-miniprogram/project.private.config.json
```

可以在根目录添加 `.gitignore`，忽略编译产物和本地 IDE 配置。
