# CampusMate Apifox 测试清单

基础地址：`http://localhost:8080`

## V1.3 登录说明

除帖子列表和帖子详情外，V1.3 的业务接口都需要请求头：

```text
Authorization: Bearer <token>
```

先调用 `POST /api/auth/wx-login` 获取 token。Apifox 中可把 token 保存为环境变量，再在需要登录的接口 Header 中引用。

兼容保留的 `/api/users/{userId}/...` 个人接口要求 `{userId}` 必须等于当前 token 的用户 ID；小程序端推荐统一使用 `/api/me/*`。

## V1.3 新增接口

## A1. 微信登录（本地 mock）

- 方法：`POST`
- URL：`/api/auth/wx-login`
- 请求体：

```json
{
  "code": "dev_ouyang"
}
```

- 预期：`code=200`，返回 `token` 和 `userInfo`。
- 说明：本地测试账号 code 可用 `dev_ouyang`、`dev_linyi`、`dev_chengxi`。

## A2. 当前登录用户

- 方法：`GET`
- URL：`/api/auth/me`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回当前 token 对应的用户信息。

## A3. 退出登录

- 方法：`POST`
- URL：`/api/auth/logout`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，当前 token 失效。

## A4. 完善或修改当前用户资料

- 方法：`PUT`
- URL：`/api/users/profile`
- Header：`Authorization: Bearer <token>`
- 请求体：

```json
{
  "nickname": "欧阳同学",
  "avatarUrl": "",
  "school": "深圳技术大学",
  "college": "计算机学院",
  "grade": "2023级",
  "gender": 1,
  "bio": "喜欢刷算法、跑步和做项目",
  "tags": "学习,跑步,项目"
}
```

- 预期：`code=200`，返回更新后的用户信息；必填资料完整时 `profileCompleted=1`。

## A5. 当前用户我的发布

- 方法：`GET`
- URL：`/api/me/posts`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回当前用户发布的帖子。

## A6. 当前用户我的加入

- 方法：`GET`
- URL：`/api/me/joins`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回当前用户参与的帖子，包含自己发布和已通过加入的活动。

## A7. 当前用户我的申请

- 方法：`GET`
- URL：`/api/me/applications`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回当前用户所有申请记录。

## A8. 当前用户通知

- 方法：`GET`
- URL：`/api/me/notifications`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回当前用户通知列表。

## A9. 当前用户全部通知已读

- 方法：`PUT`
- URL：`/api/me/notifications/read-all`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，当前用户通知全部已读。

## 1. 模拟登录

- 方法：`POST`
- URL：`/api/users/mock-login`
- 说明：旧接口保留用于兼容测试，V1.3 小程序不再使用。
- 请求体：

```json
{
  "nickname": "欧阳同学"
}
```

- 预期：`code=200`，返回用户 `id`、`nickname`、`school`。

## 2. 获取当前用户信息

- 方法：`GET`
- URL：`/api/users/1`
- 预期：`code=200`，返回用户信息。

## 3. 获取帖子列表

- 方法：`GET`
- URL：`/api/posts?category=学习&keyword=算法`
- 说明：`category`、`keyword` 都可省略。
- 预期：`code=200`，返回按创建时间倒序的帖子数组。

## 4. 获取帖子详情

- 方法：`GET`
- URL：`/api/posts/1`
- 预期：`code=200`，返回帖子完整信息，浏览量加 1。

## 5. 发布帖子

- 方法：`POST`
- URL：`/api/posts`
- Header：`Authorization: Bearer <token>`
- 请求体：

```json
{
  "title": "今晚图书馆刷算法题",
  "category": "学习",
  "description": "晚上八点到十点，图书馆三楼。",
  "location": "图书馆",
  "startTime": "2026-05-01 20:00:00",
  "endTime": "2026-05-01 22:00:00",
  "maxPeople": 2
}
```

- 预期：`code=200`，返回新帖子，`currentPeople=1`，`status=1`。
- 说明：`endTime` 必须晚于 `startTime`；`applyDeadline` 可不传，不传时默认等于 `startTime`。

## 6. 申请加入帖子

- 方法：`POST`
- URL：`/api/posts/1/join`
- Header：`Authorization: Bearer <token>`
- 请求体：

```json
{
  "message": "我也想一起学习"
}
```

- 预期：`code=200`，返回待审核申请记录；申请阶段不增加 `currentPeople`。
- 异常场景：帖子不存在、加入自己发布的帖子、重复加入、满员、已结束或已取消，返回 `code=400`。

## 7. 查询我的发布

- 方法：`GET`
- URL：`/api/users/1/posts`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回该用户发布的帖子数组。
- V1.3 推荐使用：`GET /api/me/posts`。

## 8. 查询我的加入

- 方法：`GET`
- URL：`/api/users/1/joins`
- Header：`Authorization: Bearer <token>`
- 预期：`code=200`，返回该用户参与的帖子数组，包含自己发布的活动和审核通过加入的活动。
- V1.3 推荐使用：`GET /api/me/joins`。

## V1.2 新增接口

## 9. 修改用户资料

- 方法：`PUT`
- URL：`/api/users/1`
- Header：`Authorization: Bearer <token>`
- 请求体：

```json
{
  "nickname": "欧阳同学",
  "avatarUrl": "",
  "school": "深圳技术大学",
  "college": "计算机科学与技术学院",
  "grade": "大三",
  "gender": 1,
  "bio": "喜欢刷算法、跑步和做项目",
  "tags": "学习,跑步,项目"
}
```

- 预期：`code=200`，返回更新后的用户资料。
- V1.3 推荐使用：`PUT /api/users/profile`。

## 10. 发布人查看申请列表

- 方法：`GET`
- URL：`/api/posts/2/applications`
- Header：`Authorization: Bearer <token>`
- 预期：只有发布人可查看，返回申请记录数组。

## 11. 通过申请

- 方法：`PUT`
- URL：`/api/joins/{joinId}/approve`
- Header：`Authorization: Bearer <token>`
- 预期：申请状态变为 `2 已通过`，帖子 `currentPeople + 1`，满员时帖子 `status=2`，其他待审核申请变为 `5 已取消` 并收到通知。

## 12. 拒绝申请

- 方法：`PUT`
- URL：`/api/joins/{joinId}/reject`
- Header：`Authorization: Bearer <token>`
- 预期：申请状态变为 `3 已拒绝`，申请人收到通知。

## 13. 退出搭子

- 方法：`PUT`
- URL：`/api/joins/{joinId}/quit`
- Header：`Authorization: Bearer <token>`
- 预期：仅申请人本人可在活动开始前退出已通过申请；申请状态变为 `4 已退出`，帖子人数减 1，发布人收到通知。

## 13.1 撤回申请

- 方法：`PUT`
- URL：`/api/joins/{joinId}/withdraw`
- Header：`Authorization: Bearer <token>`
- 预期：仅申请人本人可撤回待审核申请；申请状态变为 `5 已取消`，不影响帖子人数，发布人收到通知。

## 14. 取消活动

- 方法：`PUT`
- URL：`/api/posts/2/cancel`
- Header：`Authorization: Bearer <token>`
- 预期：仅发布人可取消；帖子 `status=4`，待审核申请改为 `5 已取消`，已通过成员收到通知。
  已通过成员的 `join.status=2` 保留，`currentPeople` 不变化。

## 15. 结束活动

- 方法：`PUT`
- URL：`/api/posts/2/finish`
- Header：`Authorization: Bearer <token>`
- 预期：仅发布人可结束；帖子 `status=3`，已通过成员收到通知。

## 16. 查看活动成员

- 方法：`GET`
- URL：`/api/posts/2/members`
- Header：`Authorization: Bearer <token>`
- 预期：返回发布人和已通过成员列表。

## 17. 我的申请记录

- 方法：`GET`
- URL：`/api/users/1/applications`
- Header：`Authorization: Bearer <token>`
- 预期：返回当前用户所有申请记录，包括待审核、已通过、已拒绝、已退出、已取消。
- V1.3 推荐使用：`GET /api/me/applications`。

## 18. 通知中心

- 方法：`GET`
- URL：`/api/users/1/notifications`
- Header：`Authorization: Bearer <token>`
- 预期：返回该用户通知列表，按时间倒序。
  通知使用 `postId` 和 `joinId` 指向相关帖子和申请，不再使用含义不清的 `relatedId`。
- V1.3 推荐使用：`GET /api/me/notifications`。

## 19. 标记通知已读

- 方法：`PUT`
- URL：`/api/notifications/{id}/read`
- Header：`Authorization: Bearer <token>`
- 预期：该通知 `isRead=1`。

## 20. 全部通知已读

- 方法：`PUT`
- URL：`/api/users/1/notifications/read-all`
- Header：`Authorization: Bearer <token>`
- 预期：该用户所有通知 `isRead=1`。
- V1.3 推荐使用：`PUT /api/me/notifications/read-all`。

## V1.2.1 状态补充

- 帖子状态：`1 招募中`、`2 已满员`、`3 已结束`、`4 已取消`、`5 进行中`。
- 查询列表、查询详情、申请、审核、退出、取消、结束前会刷新时间状态。
- 当前时间达到 `startTime` 后帖子变为 `进行中`，达到 `endTime` 后变为 `已结束`。
- 活动开始后不能申请、不能审核通过、不能退出。
- 已退出或已取消的申请可以重新申请，被拒绝后不能重复申请。
