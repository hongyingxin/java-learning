# Day 13 示例入口

本章继续修改 [Day 11 的 layered-demo](../day-11/layered-demo/README.md)，代码已经保存在该项目中。这里按 Day 提供导航，方便找到对应源码。

| 本章内容 | 完整源码 |
|---|---|
| 参数校验 | [CreateUserRequest.java](../day-11/layered-demo/src/main/java/com/hong/learning/CreateUserRequest.java) |
| 统一响应 | [ApiResponse.java](../day-11/layered-demo/src/main/java/com/hong/learning/ApiResponse.java) |
| 全局异常处理 | [GlobalExceptionHandler.java](../day-11/layered-demo/src/main/java/com/hong/learning/GlobalExceptionHandler.java) |
| 接口调用与返回 | [UserController.java](../day-11/layered-demo/src/main/java/com/hong/learning/UserController.java) |
| 校验依赖 | [pom.xml](../day-11/layered-demo/pom.xml) |

在 IDEA 导入上述 pom.xml，运行 LayeredDemoApplication，默认端口 8095。当前源码已包含 Day 14 的修改接口，属于持续迭代版本。分章讲解见 [Day 13 教材](../../docs/02-spring-boot/day-13-api-conventions.md)。
