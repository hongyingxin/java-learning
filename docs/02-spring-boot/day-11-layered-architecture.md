# Day 11 · 分层架构

工程演进说明 · 本文保留 Day 11 的分层讲解。当前 layered-demo 已在 [Day 13](day-13-api-conventions.md) 加入请求参数校验，当前完整请求类与控制器见该章，启动类和端口继续沿用。

## 廖雪峰预习导航与当天安排

1. 先看 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，复习 Controller 如何接收请求和返回 JSON。
2. 再看 [使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)，关注对象由容器创建、依赖通过构造方法传入。XML 示例先理解概念即可，我们使用 Spring Boot 注解方式。

廖雪峰没有与本项目 Day 11 完全一致的分层章节。今天通过实际代码学习 Controller/Service，再认识 Mapper、Entity、DTO、VO 的职责。第一节已讲 Controller 和 Service，当前进入第二节请求与响应对象，数据库分层先认识职责。IoC 原理留到 Day 12，数据库访问后续按路线学习。

## 学习目标与优先级

- 必须掌握 · Controller/Service 职责、构造方法注入、请求与响应对象的边界。
- 理解即可 · @Service、单例，以及 DTO、VO、Entity、Mapper 的常见含义。
- 后续学习 · Mapper 和数据库实现、Day 12 IoC/DI 工作原理。

## 核心概念与前端对照

Day 10 将路由、校验和内存数据操作集中在 Controller。业务变多后，提取业务方法可供多个入口调用，也方便分别理解 HTTP 处理和业务规则。

| NestJS | Spring Boot |
|---|---|
| @Controller | @RestController |
| @Injectable 注册到模块 providers | @Service 配合组件扫描 |
| 构造方法注入 UserService | 构造方法注入 UserService |

本例保留原 GET/POST 接口，把昵称校验、编号生成与内存数据操作移到 UserService。Controller 负责参数接收和 HTTP 状态。没有新增数据库。

## Java 语法与完整可运行示例

独立项目 [layered-demo](../../examples/day-11/layered-demo/pom.xml) 沿用 JDK 21、Spring Boot 3.5.16，默认监听本机 8095。以下为当前完整源文件，均位于 src/main/java/com/hong/learning。

### User.java

~~~java
package com.hong.learning;

public class User {
    private final Long id;
    private final String nickname;

    public User(Long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }
}
~~~

### CreateUserRequest.java

~~~java
package com.hong.learning;

public class CreateUserRequest {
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
}
~~~

### UserController.java

第二节加入专用响应对象，以下为当前完整控制器。

~~~java
package com.hong.learning;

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
    public UserResponse createUser(@RequestBody CreateUserRequest request) {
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

### UserResponse.java

~~~java
package com.hong.learning;

public class UserResponse {
    private final Long id;
    private final String nickname;

    public UserResponse(Long id, String nickname) {
        this.id = id;
        this.nickname = nickname;
    }

    public Long getId() {
        return id;
    }

    public String getNickname() {
        return nickname;
    }
}
~~~

### LayeredDemoApplication.java

~~~java
package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class LayeredDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(LayeredDemoApplication.class, args);
    }
}
~~~

### 配置与运行

src/main/resources/application.yml 的完整内容如下。

~~~yaml
server:
  address: 127.0.0.1
  port: 8095
~~~

IDEA 添加本目录 pom.xml 为 Maven 项目，用 JDK 21 运行 LayeredDemoApplication.main。确认程序实参和环境变量没有沿用旧端口覆盖值。访问 http://127.0.0.1:8095/api/users/1001，得到 id=1001、nickname=hong 的 JSON。GET 列表和 POST 新增的请求方式沿用 Day 10，将地址改为 8095。

终端从仓库根目录执行以下命令。

~~~sh
cd examples/day-11/layered-demo
./mvn-local.sh package
java -jar target/layered-demo-1.0.0-SNAPSHOT.jar
~~~

## 构造方法注入怎样连接两个类

UserController 的构造方法声明需要 UserService。@Service 使 UserService 可被启动类所在包的组件扫描发现，Spring 创建它，再调用 UserController 的构造方法传入这个实例。当前 Controller 只有一个构造方法，可以省略 @Autowired。

以下代码仅用于理解对象关系，不要加入启动代码，实际由 Spring 负责管理。

~~~java
UserService service = new UserService();
UserController controller = new UserController(service);
~~~

private final UserService userService 保存的是实例引用。final 限制字段重新赋值，不会冻结 Service 的内部数据。Service 默认是 Spring 容器内的单例，同一个实例可处理多次请求。本例不再依靠 static 保存数据，数据跟随 Service 实例生命周期，重启仍会丢失。

## 请求调用链和实际项目用途

GET /api/users/1001 → Spring MVC 转换路径参数 → UserController.getUser → UserService.getUser → 内存 Map → User → Controller 转为 UserResponse → Jackson 转 JSON。

POST 进入 Controller 后转交 Service，Service 校验昵称并保存。非法昵称抛出 IllegalArgumentException，Controller 暂时捕获并转换为 HTTP 400。未找到用户时由 Controller 返回 404。统一异常处理留到 Day 13。

将来 HTTP 接口、定时任务等入口可复用 Service。接数据库后，数据访问还会继续移到 Mapper 等组件，目前先理解这一层调用关系。

## 常见错误与注意事项

- 不要在每次 HTTP 请求中 new UserService，否则每次会获得全新的内存数据。
- @Service 需要位于默认组件扫描范围。本例启动类和其他类同在 com.hong.learning 下。
- Service 默认单例并不意味着字段自动线程安全。本例继续用 ConcurrentHashMap 与 AtomicLong 处理基本并发读写和编号生成，多步骤业务一致性另行设计。
- 这里没有规定每个 Service 必须先写接口，当前直接注入具体类即可。
- 这是教学用内存存储，生产场景需持久化，统一异常和校验按后续路线展开。

## 实战练习与学习验收

[练习](../../exercises/day-11/README.md) · 从 Controller 的调用点跳转到 Service，按一次请求顺序阅读，解释构造方法参数的来源。导师拆分示例不计为学习者已完成练习。

## 本节小结与后续安排

Controller 调用 Service，Spring 通过构造方法把两者连接起来。下一节认识 DTO、VO、Entity 和 Mapper 如何分工，IoC 原理在 Day 12 继续。

## 参考资料

- [廖雪峰 · 使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)
- [Spring · Component Scanning](https://docs.spring.io/spring-framework/reference/core/beans/classpath-scanning.html)
- [Spring · Constructor-based Dependency Injection](https://docs.spring.io/spring-framework/reference/core/beans/dependencies/factory-collaborators.html)


## 第一节补充 · 分层与依赖注入

分层决定职责放在哪个类，依赖注入决定一个对象需要的其他对象由外部怎样提供。普通 Java 中通过构造方法传入对象也是依赖注入，Spring 可自动完成组装。

学习者询问了面试频率。本知识点自然对应 Spring 经典问题「IoC 与 DI 有什么关系」。IoC 强调对象创建和组装等控制权交给容器，DI 是实现这种管理的方式。先结合当前构造方法理解，注入方式与多实现选择留到 Day 12，不安排单独背题或验收。

## 第二节 · 请求 DTO 与响应对象

### 先认识现有三个类

| 类 | 在本例中的角色 | 当前字段 |
|---|---|---|
| CreateUserRequest | 请求 DTO，接收前端提交 | nickname |
| User | 业务内部使用并保存在内存的对象 | id、nickname |
| UserResponse | 专用响应对象，控制返回给前端的内容 | id、nickname |

DTO 是 Data Transfer Object，表示数据传输对象，请求和响应都可以属于 DTO。国内项目有时用 VO（View Object）指接口展示对象，所以 UserResponse 承担一些项目中 UserVO 的角色。VO 在领域建模资料中也可能指 Value Object，阅读项目时应以其实际定义为准。这些名字属于设计约定，没有 Java 语法规定必须以 DTO 或 VO 结尾。

### 为什么目前字段一样还分开

本节用最小例子展示 API 边界。UserResponse 的字段与 User 当前相同，所以浏览器看到的 JSON 保持一致。之后即使 User 添加数据库字段或内部状态，也可以独立决定是否加入响应对象。需要保持接口稳定或限制输出字段时，这种设计更有价值。简单项目可根据实际需求选择，无需为每个类机械复制多份对象。

这里有实际项目中的常见风险。未来若内部对象增加凭据等字段，并暴露可序列化 getter，直接把内部对象返回可能泄漏信息。专用响应对象配合明确字段映射可以缩小输出范围。当前示例没有增加这些字段。

### POST 链路

~~~text
JSON 请求 {"nickname":"小明"}
  → Jackson 创建 CreateUserRequest
  → Controller 读取 nickname，调用 Service
  → Service 返回业务对象 User
  → Controller 显式转换为 UserResponse
  → Jackson 输出 JSON {"id":1002,"nickname":"小明"}
~~~

转换方法的完整代码如下，已加入 Controller。

~~~java
private UserResponse toResponse(User user) {
    return new UserResponse(user.getId(), user.getNickname());
}
~~~

这一步只是读取 User 的值并创建一个新对象，Spring 不会自动判断业务模型中哪些字段应该对外输出。完整 UserResponse 和更新后的控制器见本章前面的代码。

列表接口调用 .map(this::toResponse)，等价于 .map(user -> this.toResponse(user))，把 List<User> 中每个对象转换为 UserResponse，再收集为 List<UserResponse>。

### Entity 和 Mapper 放在哪

Entity 常用于表达与数据库表映射的实体，Mapper 在 MyBatis 中通常声明数据查询和写入方法。本例 User 暂时是内存业务对象，尚未配置数据库映射，不能仅凭类名就认为它已是持久化实体。

未来接 MyBatis 后，一种常见调用链是 Controller → Service → Mapper → 数据库。请求 DTO、实体、响应 DTO 在合适边界转换。Mapper 在其他场景也可指对象转换器，应结合框架与项目代码确认。

当前没有数据库，不生成空壳 Mapper 或伪造 SQL 调用。数据库示例随数据库章节继续。下一步进入 Day 12，详细学习 Spring 容器、Bean 和注入规则。

### 运行与学习验收

在 IDEA 重启 LayeredDemoApplication，默认端口 8095。GET/POST 请求与响应 JSON 和上一节相同，区别在 Java 的方法返回类型与内部调用链。先自己指出 CreateUserRequest、User、UserResponse 分别在哪里被创建和使用；实际反馈后记录理解情况。
