# Day 14 示例入口

本章继续修改 [Day 11 的 layered-demo](../day-11/layered-demo/README.md)，当前已提供 PUT 修改昵称和 DELETE 删除用户。这里按 Day 提供对应源码导航。

| 本章内容 | 完整源码 |
|---|---|
| 修改请求对象 | [UpdateUserRequest.java](../day-11/layered-demo/src/main/java/com/hong/learning/UpdateUserRequest.java) |
| PUT/DELETE 接口及 toResponse 方法 | [UserController.java](../day-11/layered-demo/src/main/java/com/hong/learning/UserController.java) |
| 修改和删除的业务逻辑 | [UserService.java](../day-11/layered-demo/src/main/java/com/hong/learning/UserService.java) |
| 用户对象 | [User.java](../day-11/layered-demo/src/main/java/com/hong/learning/User.java) |
| 返回用户对象 | [UserResponse.java](../day-11/layered-demo/src/main/java/com/hong/learning/UserResponse.java) |

运行同一个 LayeredDemoApplication，默认端口 8095。PUT /api/users/1001 接收昵称 JSON，随后 GET 同一路径观察修改。DELETE /api/users/{id} 删除后，GET 同一路径返回404。完整讲解见 [Day 14 教材](../../docs/02-spring-boot/day-14-users-crud.md)。
