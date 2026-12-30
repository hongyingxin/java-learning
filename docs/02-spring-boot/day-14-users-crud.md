# Day 14 · 用户接口综合练习

## 预习导航与当天安排

先看廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复习 HTTP 方法和资源路径，再回顾本仓库 [Day 13](day-13-api-conventions.md) 的校验、统一响应和异常处理。教程与本例的字段和实现不同，本节重点是把已学内容接起来。

今天依次完成修改昵称、删除用户，再自行串起创建、查询、修改、删除的流程。修改接口已讲解，目前第二节学习删除，再串起完整调用流程。目标是从请求独立追踪到存储变化，并确认错误请求不会修改数据。

## 学习目标与优先级

- 必须掌握 · @PutMapping、同一方法中同时接收路径参数与请求体、复用校验与错误响应。
- 理解即可 · 本例采用 PUT 更新用户全部可编辑字段，computeIfPresent 原子更新单条 Map 记录。
- 必须掌握 · @DeleteMapping、按 ID 删除与删除后的查询结果。
- 后续学习 · 数据库持久化、局部修改及并发版本控制。

## 核心概念与前端对照

当前接口已有 GET 和 POST，继续使用同一个 layered-demo 项目，默认本机端口 8095。

| HTTP 请求 | 用途 |
|---|---|
| GET /api/users/1001 | 查询用户 |
| POST /api/users | 创建用户 |
| PUT /api/users/1001 | 用请求中的值替换用户可编辑字段，本例只有 nickname |

NestJS 的路由可近似对应 @Put(':id')，参数分别通过 @Param('id')、@Body() 接收。PUT 通常表达替换资源状态，PATCH 通常表达局部修改；本例唯一可编辑字段是 nickname，且它必填。以后字段增加时要重新明确更新契约，不将所有更新一律写为 PUT。

## 请求与响应

~~~http
PUT /api/users/1001
Content-Type: application/json
~~~

~~~json
{"nickname":"新昵称"}
~~~

成功返回 HTTP 200。

~~~json
{"code":0,"message":"成功","data":{"id":1001,"nickname":"新昵称"}}
~~~

id 从路径中获取，昵称从请求体获取。本例不允许请求体改变 id。请求只允许修改该功能支持的字段，未来接入鉴权时还需要验证调用者是否有权操作这个用户，当前未实现身份认证。

## Java 语法与完整代码

### UpdateUserRequest.java

~~~java
package com.hong.learning;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class UpdateUserRequest {
    @NotBlank(message = "昵称不能为空或全为空白")
    @Size(max = 30, message = "昵称不能超过30个字符")
    private String nickname;

    public UpdateUserRequest() {
    }

    public String getNickname() {
        return nickname;
    }

    public void setNickname(String nickname) {
        this.nickname = nickname;
    }
}
~~~

新增与修改现在碰巧有相同字段，但分别定义请求类，使未来可分别调整规则。它们都是普通 DTO，没有 @Service。当前 max=30 的计数方式与 Day 13 相同。

### UserController.java

以下为当前完整控制器，包含第二节的删除接口。

~~~java
package com.hong.learning;

import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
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

    @PutMapping("/{id}")
    public ApiResponse<UserResponse> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.updateUser(id, request.getNickname());
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        UserResponse response = toResponse(user);
        return new ApiResponse<>(0, "成功", response);
    }

    @DeleteMapping("/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable("id") Long id) {
        boolean deleted = userService.deleteUser(id);
        if (!deleted) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
        }
        return new ApiResponse<>(0, "删除成功", null);
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(user.getId(), user.getNickname());
    }
}
~~~

@PutMapping 与类级 /api/users 合并成 PUT /api/users/{id}。Spring 分别解析路径和 JSON，再对 UpdateUserRequest 校验，通过后执行方法体。找不到用户时抛出的异常仍由已有 GlobalExceptionHandler 输出 404。

### UserService.java

~~~java
package com.hong.learning;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Service;

@Service
public class UserService {
    private final Map<Long, User> users =
            new ConcurrentHashMap<>(Map.of(1001L, new User(1001L, "hong")));
    private final AtomicLong nextId = new AtomicLong(1001L);

    public User getUser(Long id) {
        return users.get(id);
    }

    public List<User> listUsers(String nickname) {
        return users.values().stream()
                .filter(user -> nickname.isBlank() || user.getNickname().equals(nickname))
                .toList();
    }

    public User createUser(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }

        Long id = nextId.incrementAndGet();
        User user = new User(id, nickname.strip());
        users.put(id, user);
        return user;
    }

    public User updateUser(Long id, String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }

        return users.computeIfPresent(id,
                (key, oldUser) -> new User(key, nickname.strip()));
    }

    public boolean deleteUser(Long id) {
        User removedUser = users.remove(id);
        return removedUser != null;
    }
}
~~~

computeIfPresent 的逻辑是该键存在时调用函数，并用函数返回值替换旧记录；不存在则不执行函数，返回 null。本例由 ConcurrentHashMap 实现，针对该键的更新是原子的，避免先判断存在再 put 的操作间隙。这里只需要理解读写效果，不展开并发源码。

Lambda 的 key 是当前 id，oldUser 是旧用户。当前只保留 id、替换 nickname，所以没有使用 oldUser。未来增加字段时必须明确哪些保留，不能直接照抄此处而丢失其他数据。

User 的 nickname 为 final，没有 setter，因此这里创建新的 User 替换 Map 中的值。旧 User 对象不会被就地修改，Map 中 id 对应的引用变成新对象，之后查询读取新值。

## 调用链与错误路径

~~~text
PUT 请求
  → 路径 id 转为 Long
  → JSON 转为 UpdateUserRequest
  → @Valid 校验
  → Controller.updateUser
  → Service.updateUser
  → 更新 Map 或返回 null
  → Controller 转换 UserResponse 并包装 ApiResponse
  → JSON 响应
~~~

| 情况 | 结果 |
|---|---|
| 有效 id 与昵称 | HTTP 200，更新后的用户 |
| 不存在的 id | HTTP 404，用户不存在，不新建记录 |
| 空白、缺省、null 或超长昵称 | HTTP 400，校验提示，不执行更新 |
| 路径 id 非数字 | HTTP 400，参数类型不正确 |

同样的 PUT 重复执行不会生成新 id，也不应新增记录，这体现本例的幂等效果。它不解决用户间授权、多个更新的业务冲突或数据库事务。

## 运行示例

沿用 examples/day-11/layered-demo，在 IDEA 运行 LayeredDemoApplication；若服务正在运行，先重新启动加载修改。通过 Apifox 或以下终端请求调用，普通浏览器地址栏只会发 GET。

~~~sh
curl -i -X PUT http://127.0.0.1:8095/api/users/1001 \
  -H 'Content-Type: application/json' \
  -d '{"nickname":"新昵称"}'
~~~

然后查询 http://127.0.0.1:8095/api/users/1001，应看到相同 id 与新昵称。已有端口覆盖参数时以日志为准。

其他完整类型与启动配置沿用 [Day 13](day-13-api-conventions.md) 和 [当前工程](../../examples/day-11/layered-demo/pom.xml)。原 Day 13 教材保留当时控制器版本，当前完整控制器以本章及源码为准。

## 实战练习与验收

[练习说明](../../exercises/day-14/README.md) · 自己选择昵称修改后重新查询，比较修改前后数据。再提交一次非法更新，检查合法数据仍保留。尚未反馈前不标记完成。

## 本节小结与后续安排

一个方法可以同时接收路径参数与 JSON 请求体。校验、业务调用、响应与全局异常处理沿用原结构，新增更新逻辑即可。下一节继续 DELETE，最后串起完整业务流程。当前仍使用内存，重启数据恢复初始值。

## 参考资料

- [廖雪峰 · 使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)
- [Spring MVC · Request Mapping](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html)
- [Java ConcurrentHashMap](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/concurrent/ConcurrentHashMap.html)


## 第二节 · 删除用户

本节继续对应廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复用当前项目，必须掌握 DELETE 路由与数据移除过程。数据库和逻辑删除后续结合实际业务再讲。

### Controller 中完整新增方法

~~~java
@DeleteMapping("/{id}")
public ApiResponse<Void> deleteUser(@PathVariable("id") Long id) {
    boolean deleted = userService.deleteUser(id);
    if (!deleted) {
        throw new ResponseStatusException(HttpStatus.NOT_FOUND, "用户不存在");
    }
    return new ApiResponse<>(0, "删除成功", null);
}
~~~

类级 /api/users 与方法级 /{id} 合并，所以 DELETE /api/users/1001 会将 1001 转为 Long，传给 Service。此请求不需要 JSON 请求体。返回类型 ApiResponse<Void> 表示没有业务数据，data 为 null。NestJS 可对照 @Delete(':id') 与 @Param('id')。

### Service 中完整新增方法

~~~java
public boolean deleteUser(Long id) {
    User removedUser = users.remove(id);
    return removedUser != null;
}
~~~

Map.remove(key) 移除对应记录，返回被移除的值。此 Map 不存 null，因此返回 User 就表示删到了记录，返回 null 表示不存在。方法最后将结果转换为 boolean。ConcurrentHashMap 的此单条删除操作是原子的，无需先 containsKey 再 remove。

调用顺序为 Controller.deleteUser → Service.deleteUser → Map.remove → boolean → Controller 返回响应或抛出404。已存在的全局异常处理仍然生效。

### 实际请求与响应

重启同一个 LayeredDemoApplication，默认端口 8095。建议先创建一个练习用户，以新增响应中的 id 替换下面地址中的 1001。

~~~sh
curl -i -X DELETE http://127.0.0.1:8095/api/users/1001
~~~

第一次删除存在用户，返回 HTTP 200 和以下 JSON。

~~~json
{"code":0,"message":"删除成功","data":null}
~~~

因为我们选择返回 JSON，本例用200。另一种常见约定是成功返回204且不含响应体，两种需按团队接口契约选择，不可在204中夹带JSON。

再 GET 同一用户得到 HTTP 404；再次 DELETE 同一用户也返回404。状态变化符合已不存在这一结果，重复删除没有额外的数据副作用，DELETE 的幂等性不要求每次响应状态完全一样。

### 真实业务边界

当前删除仅移除内存记录，重启服务恢复初始用户。没有数据库、鉴权、关联聊天室成员或审计记录，不能直接作为生产删除流程。真实业务需要明确权限、关联数据以及是否保留历史。本节不提前实现这些模块。

### 综合练习和学习验收

自己使用 POST 创建用户，记录 id，再依次 GET → PUT → GET → DELETE → GET。检查状态、data 中的字段与错误消息，跟踪 Controller 与 Service 的调用。不因导师验证通过自动标记整天完成。

本节补齐内存用户 CRUD 的教学示例，随后进入数据库阶段，解决数据重启丢失的问题。当前工程导航见 [Day 14 源码入口](../../examples/day-14/README.md)。
