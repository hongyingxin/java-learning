# Day 13 · 接口规范

## 预习导航与当天安排

1. 先看廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复习请求对象和 JSON 响应。
2. 参数校验补充阅读 [Spring MVC 参数校验](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-validation.html)，先看 @Valid 对 @RequestBody 对象的校验。廖雪峰上述章节不是 Bean Validation 的逐项教程，本节通过当前项目演示。

当天依次学习参数校验、统一响应、全局异常处理。参数校验和成功响应已讲解，目前第三节学习全局异常处理，集中返回已知错误的响应。当前目标是看懂异常如何进入处理方法，随后串起完整请求流程。

## 学习目标与知识点优先级

- 必须掌握 · 请求类上的 @NotBlank、@Size，Controller 参数上的 @Valid，以及 HTTP 400 的含义。
- 理解即可 · Jakarta Bean Validation 负责约束规范，Hibernate Validator 是本工程采用的实现；MVC 在参数解析阶段触发校验。
- 必须掌握 · ApiResponse<T> 的结构、单对象和列表的包装、业务 code 与 HTTP 状态的区别。
- 必须掌握 · @RestControllerAdvice、@ExceptionHandler 与错误 HTTP 状态。
- 后续学习 · 分组校验、自定义约束，以及更完整的错误体系。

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

以下为当前完整控制器，包含成功响应和第三节使用的公开错误原因。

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
    public ApiResponse<UserResponse> getUser(@PathVariable("id") Long id) {
        User user = userService.getUser(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        UserResponse response = toResponse(user);
        return new ApiResponse<>(0, "成功", response);
    }

    @GetMapping
    public ApiResponse<List<UserResponse>> listUsers(
            @RequestParam(name = "nickname", defaultValue = "") String nickname) {
        List<UserResponse> responses = userService.listUsers(nickname).stream()
                .map(this::toResponse)
                .toList();
        return new ApiResponse<>(0, "成功", responses);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            User user = userService.createUser(request.getNickname());
            UserResponse response = toResponse(user);
            return new ApiResponse<>(0, "成功", response);
        } catch (IllegalArgumentException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "昵称不能为空");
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


## 第二节 · 统一成功响应

### 间隔后的回顾

当前使用 examples/day-11/layered-demo，IDEA 运行 LayeredDemoApplication，默认端口 8095。

- CreateUserRequest 接收输入，@Valid 触发字段校验。
- UserController 处理 HTTP 请求，调用构造方法传入的 UserService。
- UserService 校验业务、操作内存数据，并返回 User。
- Controller 将 User 转为 UserResponse，决定返回字段。

目前 Service 数据仍为内存 Map，没有数据库。本节保留这些逻辑，只为成功返回的数据添加共同外层结构。

### 从前端使用方式理解

我们约定成功返回以下结构。code=0 代表本示例的业务成功标记，是项目约定。

~~~json
{
  "code": 0,
  "message": "成功",
  "data": { "id": 1001, "nickname": "hong" }
}
~~~

前端读取单用户响应时，原先的 body.nickname 改为 body.data.nickname。列表接口的 data 是数组，空列表为 data: []。这属于接口响应结构调整，调用方需要同步适配。

### 完整 ApiResponse.java

~~~java
package com.hong.learning;

public class ApiResponse<T> {
    private final int code;
    private final String message;
    private final T data;

    public ApiResponse(int code, String message, T data) {
        this.code = code;
        this.message = message;
        this.data = data;
    }

    public int getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }

    public T getData() {
        return data;
    }
}
~~~

T 指 data 的具体类型。ApiResponse<UserResponse> 的 data 为单个用户响应对象，ApiResponse<List<UserResponse>> 的 data 为用户响应列表。泛型保持编译期类型关联，避免用 Object 后反复转换。

Controller 中先准备 UserResponse，再包装。

~~~java
UserResponse response = toResponse(user);
return new ApiResponse<>(0, "成功", response);
~~~

ApiResponse 也是一个普通的响应数据类，不是 Service 或容器 Bean。Jackson 按 getter 读取 code、message、data 并输出 JSON。<> 由上下文推断类型。

### HTTP 状态与业务状态

GET 成功仍为 HTTP 200，POST 新增成功仍为 HTTP 201。JSON 的 code=0 是我们自己的成功约定，不是 HTTP 状态码。校验失败仍为 HTTP 400，未找到用户仍为 HTTP 404。

第二节先统一成功返回，第三节继续添加已知错误的处理方法。不需要为本节增加自动包装拦截器。

### 运行与验收

保存后在 IDEA 重启 LayeredDemoApplication，访问 http://127.0.0.1:8095/api/users/1001，再访问 /api/users?nickname=nobody，观察 data 从对象变为空数组。POST 的原 JSON 请求体不变，响应中的用户移到 data 内。沿用第一节的校验练习，失败状态不变。

对应廖雪峰 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html) 中的对象响应。code/message/data 格式是当前项目选择，不要求所有 REST 服务采用。主要目标是看懂统一外层与业务数据各自的职责，随后继续错误响应处理。


## 第三节 · 全局异常处理

### 学习范围与前端对照

继续对应廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复习返回对象。异常处理注解补充查阅 [Spring MVC 异常处理](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-exceptionhandler.html)，重点看 @ExceptionHandler 与 @ControllerAdvice。它们不是廖雪峰本章逐项介绍的内容，本节用项目讲清调用关系。

NestJS 常通过 Exception Filter 集中处理异常。Spring MVC 本节用 @RestControllerAdvice 注册跨控制器的处理类，用 @ExceptionHandler 将异常类型对应到处理方法，处理结果再序列化为 JSON。

### 完整处理类

新增 GlobalExceptionHandler.java，和启动类同在 com.hong.learning 包下，可被组件扫描发现。不要手动在 Controller 中创建它或调用它的方法。

~~~java
package com.hong.learning;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.server.ResponseStatusException;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleValidation(MethodArgumentNotValidException exception) {
        FieldError error = exception.getBindingResult().getFieldError();
        String message = error == null ? "参数校验失败" : error.getDefaultMessage();
        return new ApiResponse<>(400, message, null);
    }

    @ExceptionHandler(ResponseStatusException.class)
    public ResponseEntity<ApiResponse<Void>> handleStatus(ResponseStatusException exception) {
        String message = exception.getReason();
        if (message == null) {
            message = "请求处理失败";
        }
        ApiResponse<Void> body = new ApiResponse<>(exception.getStatusCode().value(), message, null);
        return ResponseEntity.status(exception.getStatusCode()).body(body);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleUnreadableBody() {
        return new ApiResponse<>(400, "请求体缺失或JSON格式不正确", null);
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    public ApiResponse<Void> handleTypeMismatch() {
        return new ApiResponse<>(400, "参数类型不正确", null);
    }
}
~~~

### 先看校验失败的过程

~~~text
POST JSON → CreateUserRequest → @Valid 校验失败
    → Spring MVC 得到 MethodArgumentNotValidException
    → 选择 handleValidation
    → 读取字段约束的 message
    → HTTP 400 与 ApiResponse JSON
~~~

handleValidation 的参数由 Spring MVC 传入。getBindingResult() 取得校验结果，getFieldError() 取得一条字段错误，getDefaultMessage() 读取对应约束消息。如果有多条错误，本例只展示其中一条，不保证错误的先后顺序。

ApiResponse<Void> 中 Void 表示没有业务数据，本例的 data 为 null。@ResponseStatus 指定 HTTP 400，而构造方法中的 400 是本项目约定的业务错误码，目前选择与对应 HTTP 状态相同。成功码仍为 0。

空白昵称返回示例如下。

~~~json
{"code":400,"message":"昵称不能为空或全为空白","data":null}
~~~

### 用户不存在的过程

Controller 显式抛出带公开原因的异常。

~~~java
throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
~~~

Spring MVC 选择 handleStatus，ResponseEntity 同时指定 HTTP 状态与响应体。GET /api/users/9999 的结果为 HTTP 404，并返回以下 JSON。

~~~json
{"code":404,"message":"用户不存在","data":null}
~~~

这里只返回我们明确提供的公开 reason，不直接将 exception.getMessage() 或堆栈发给前端。原 Controller 的非法昵称 catch 仍暂时转换为 ResponseStatusException，再由统一处理类输出；@Valid 的失败发生在进入方法体之前，所以不经过那个 catch。自定义业务异常后续按需求演进。

### 本例覆盖哪些错误

| 场景 | 异常或来源 | 响应 |
|---|---|---|
| 字段约束失败 | MethodArgumentNotValidException | 400，约束消息 |
| 用户不存在 | Controller 抛 ResponseStatusException | 404，用户不存在 |
| 请求体缺失或无法转换 | HttpMessageNotReadableException | 400，请求体缺失或JSON格式不正确 |
| 路径 id 无法转为 Long | MethodArgumentTypeMismatchException | 400，参数类型不正确 |

本节集中处理上述已知错误，不声称所有错误都已覆盖。其他路由问题、媒体类型错误及意外服务端错误可能仍由框架默认处理。进一步完善统一错误体系时，应保留适当状态和服务端日志，避免把所有异常都当作客户端错误。

### 运行与学习验收

重启同一个 LayeredDemoApplication，默认端口仍为 8095。POST 空白昵称、31 个 ASCII 字符昵称，GET 不存在的 ID 和非数字 ID，观察 HTTP 状态以及 code/message/data。正常新增仍为 HTTP 201，正常查询仍为 200。

在 handleValidation 首行打断点，发送非法昵称，看 Spring 自动进入处理方法；同一次请求不会再进入原 createUser 方法体。先自行操作再反馈，不将导师验证记为个人完成。

本节收束 Day 13 的讲解，下一步结合已有接口做综合练习。具体项目数据仍在内存，数据库按路线后续接入。
