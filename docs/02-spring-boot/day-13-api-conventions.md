# Day 13 · 接口规范

## 预习导航与当天安排

1. 先看廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复习请求对象和 JSON 响应。
2. 参数校验补充阅读 [Spring MVC 参数校验](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)，先看 @Valid 对 @RequestBody 对象的校验。廖雪峰上述章节不是 Bean Validation 的逐项教程，本节通过当前项目演示。

当天依次学习参数校验、统一响应、全局异常处理。目前第一节，只处理校验。完成目标是解释规则写在哪、何时触发、校验失败后业务方法是否执行。统一响应与错误信息整理留到后续小节。

## 学习目标与知识点优先级

- 必须掌握 · 请求类上的 @NotBlank、@Size，Controller 参数上的 @Valid，以及 HTTP 400 的含义。
- 理解即可 · Jakarta Bean Validation 负责约束规范，Hibernate Validator 是本工程采用的实现；MVC 在参数解析阶段触发校验。
- 后续学习 · 全局异常处理、统一响应、分组校验与自定义约束。

## 工程与实际业务场景

沿用 [Day 11 layered-demo](../../examples/day-11/layered-demo/pom.xml)，不新增另一个服务项目。原 Controller、Service、User、UserResponse 关系继续使用，默认地址为 127.0.0.1:8095。Day 12 的控制台容器示例独立保留。

示例昵称要求非空白，且提交的原始字符串长度不超过 30。长度按 Java String.length 的 UTF-16 代码单元计算，某些表情会占两个代码单元，不能直接等同于用户看到的字符个数。@Size 在 Service 的 strip 之前生效，因此首尾空白也参与长度判断。这是教学示例规则，业务上线前应明确实际计数与规范化方式。

## 前端知识对照

NestJS 中常在请求 DTO 上使用 class-validator 的 @IsNotEmpty、@MaxLength，并由 ValidationPipe 触发。Java 本例使用约束注解和 @Valid 触发。@NotBlank 还会拒绝全空白字符串，不与 @IsNotEmpty 完全等价。

| 位置 | Java 本例 | 职责 |
|---|---|---|
| 请求类字段 | @NotBlank、@Size | 声明参数规则 |
| Controller 参数 | @Valid @RequestBody | 在接收 JSON 对象时触发校验 |
| Maven 依赖 | spring-boot-starter-validation | 提供校验所需能力 |

Spring 校验流程不是前端表单校验的替代入口，前端可提示用户，后端仍需要验证实际请求。Java 类型声明本身不会自动拒绝空白字符串。

## 工程配置与完整代码

在已有 pom.xml 的 dependencies 中增加以下依赖，保留原 Web starter。版本由 Spring Boot 父配置管理。

~~~xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-validation</artifactId>
</dependency>
~~~

Spring Boot 3 使用 jakarta.validation 包。IDEA 重新加载 Maven 后再启动，以加载新增依赖。

### CreateUserRequest.java

~~~java
package com.hong.learning;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class CreateUserRequest {
    @NotBlank(message = "昵称不能为空或全为空白")
    @Size(max = 30, message = "昵称不能超过30个字符")
    private String nickname;

    public CreateUserRequest() {
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
~~~

### UserController.java

~~~java
package com.hong.learning;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable("id") Long id) {
        User user = userService.getUser(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return toResponse(user);
    }

    @GetMapping
    public List<UserResponse> listUsers(
            @RequestParam(name = "nickname", defaultValue = "") String nickname) {
        return userService.listUsers(nickname).stream()
                .map(this::toResponse)
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            User user = userService.createUser(request.getNickname());
            return toResponse(user);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getNickname());
    }
}
~~~

未修改的其他完整文件见 [UserService](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/UserService.java)、[User](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/User.java)、[UserResponse](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/UserResponse.java)、[启动类](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/LayeredDemoApplication.java)。

## 请求执行顺序

~~~text
POST JSON
    → Jackson 创建并填充 CreateUserRequest
    → @Valid 触发字段约束校验
        → 不通过，默认返回 HTTP 400，不进入 createUser 方法体
        → 通过，Controller 调用 UserService
    → Service 创建并保存用户
    → Controller 转为 UserResponse
    → JSON 响应，HTTP 201
~~~

@NotBlank 拒绝 null、空字符串和全空白。@Size 约束长度，但它本身不拒绝 null，所以这里配合 @NotBlank。注解上的 message 是约束错误信息，默认响应不保证将它直接发给前端；下一节通过异常处理明确响应格式，避免提前声称浏览器一定能看到该消息。

Service 保留原有空白检查，方便其他调用入口复用时保护业务。请求格式和简单字段约束可在 API 边界校验，业务规则仍可在 Service 执行。Controller 中现有 try/catch 发生在方法体内部，因此捕获不到进入方法体前的请求对象校验失败。

## 运行示例与观察

在 IDEA 重新加载 layered-demo 的 Maven 配置，再重新运行 LayeredDemoApplication。默认端口 8095，若已有启动参数覆盖，以日志为准。

~~~sh
curl -i -X POST http://127.0.0.1:8095/api/users \
  -H 'Content-Type: application/json' \
  -d '{"nickname":"小明"}'
~~~

正常请求返回 HTTP 201 和新用户。以响应里的实际 id 查询该用户。

~~~sh
curl -i -X POST http://127.0.0.1:8095/api/users \
  -H 'Content-Type: application/json' \
  -d '{"nickname":"   "}'
~~~

空白请求返回 400。缺少 nickname、值为 null、空字符串或超过 30 个 ASCII 字符也应返回 400。当前先看状态与是否写入数据，下一节再整理错误响应。

## 常见错误与注意事项

- 只写约束注解，不保证校验自动执行，本例需要依赖和 @Valid 配合。
- @Valid 触发校验，不是每次调用普通 Java 方法就自动校验。这里使用的是 Spring MVC 请求参数处理机制。
- 不把请求 DTO 标为 @Service；它由消息转换器按请求创建。
- 原始非法请求必须在数据保存前失败，不能先生成并保存用户再补校验。
- 目前数据仍为内存 Map，重启会恢复初始记录。

## 实战练习与学习验收

[练习说明](../../exercises/day-13/README.md) · 自己提交正常、缺省、空白和过长昵称，观察状态，思考哪类请求会进入 Controller 方法体。导师验证不计为个人完成。

## 本节小结

规则写在请求字段，@Valid 在请求对象解析后触发校验，失败则阻止当前 Controller 方法体执行。下一节定义稳定的响应结构与异常处理。

## 参考资料

- [廖雪峰 · 使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)
- [Spring MVC 参数校验](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)
- [Spring Boot 校验支持](https://docs.spring.io/spring-boot/3.5/reference/io/validation.html)
