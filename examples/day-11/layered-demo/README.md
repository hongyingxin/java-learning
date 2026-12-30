# 用户接口学习示例

本项目从 Day 11 开始持续迭代，Day 13、Day 14 的代码也保存在这里。

| 章节 | 主要源码 |
|---|---|
| Day 11 分层 | UserController、UserService、CreateUserRequest、User、UserResponse |
| Day 13 校验与响应 | CreateUserRequest、ApiResponse、GlobalExceptionHandler、UserController、pom.xml |
| Day 14 修改与删除 | UpdateUserRequest、UserController.updateUser/deleteUser、UserService.updateUser/deleteUser |

[Day 13 源码导航](../../day-13/README.md) · [Day 14 源码导航](../../day-14/README.md)

## 在 IDEA 启动

将本目录 pom.xml 添加为 Maven 项目，使用 JDK 21。运行 [LayeredDemoApplication.java](src/main/java/com/hong/learning/LayeredDemoApplication.java) 的 main，确认日志监听 8095。若运行配置中有端口覆盖参数，以日志实际端口为准。

源码位置为 src/main/java/com/hong/learning，配置位于 src/main/resources/application.yml。现有接口如下。

| 请求 | 功能 |
|---|---|
| GET /api/users/{id} | 查询单个用户 |
| GET /api/users?nickname=hong | 按昵称精确筛选 |
| POST /api/users | 新增用户 |
| PUT /api/users/{id} | 修改昵称 |
| DELETE /api/users/{id} | 删除用户，无请求体 |

POST 与 PUT 请求体均包含 nickname，不能为空白且原始长度不超过30个 UTF-16 代码单元。成功响应包含 code/message/data，已知校验及请求错误由 GlobalExceptionHandler 处理。数据保存在内存，重启恢复初始用户 hong。

toResponse 是 UserController 底部定义的私有方法，显式创建 UserResponse。Controller 内可直接调用它，也可写 this.toResponse(user)。
