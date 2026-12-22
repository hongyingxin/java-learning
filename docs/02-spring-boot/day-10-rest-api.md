# Day 10 · HTTP 接口开发

## 预习导航与学习安排

先看廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，重点看 @RestController、GET/POST 映射与 JSON。需要背景时再看 [使用Spring MVC](https://liaoxuefeng.com/books/java/spring/web/mvc/index.html)，本阶段暂缓页面模板和视图渲染。

今天依次学习路径参数、查询参数、JSON 响应、POST 请求体。路径参数和查询参数已讲解，学习者明确表示理解列表筛选逻辑，目前进入第三节 POST 请求体。目标是能从 URL 找到 Controller 方法，理解参数转换和对象响应。本节完成新增用户的请求与响应链路，后续 Day 11 学习分层。预告不计为已讲解。

## 学习目标与知识点优先级

- 必须掌握 · @RestController、路由映射、@PathVariable、@RequestParam、@RequestBody、对象与 JSON 的转换。
- 理解即可 · Spring MVC 处理请求、Jackson 序列化对象，404 与 400 的含义。
- 后续学习 · Bean Validation、分层与统一异常处理。

## 核心概念与前端对照

目标请求为 GET http://127.0.0.1:8093/api/users/1001。

~~~typescript
import { Controller, Get, Param } from '@nestjs/common';

@Controller('api/users')
export class UserController {
  @Get(':id')
  getUser(@Param('id') id: string) {
    // NestJS 默认取得字符串，数字转换可使用 ParseIntPipe 等方式。
    return { id: Number(id), nickname: 'hong' };
  }
}
~~~

以上是路由和响应的近似对照，Java 示例还会查询固定数据并处理不存在的用户。

| Java 注解 | 本例职责 |
|---|---|
| @RestController | 将类注册为控制器，将返回值写入 HTTP 响应 |
| @RequestMapping("/api/users") | 为类中的映射设置公共路径 |
| @GetMapping("/{id}") | 将 GET 请求映射到这个方法 |
| @PathVariable("id") Long id | 取出路径中的 id，并尝试转换为 Long |

## Java 语法与完整可运行示例

独立示例在 [rest-demo](../../examples/day-10/rest-demo/pom.xml)，沿用 Day 9 的 JDK 21、Spring Boot 3.5.16 和 Web starter。监听本机 8093，与 Day 9 区分。以下文件均位于 src/main/java/com/hong/learning。

### RestDemoApplication.java

~~~java
package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class RestDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(RestDemoApplication.class, args);
    }
}
~~~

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

### UserController.java

以下为当前完整控制器，包含列表查询、单个查询与第三节的新增接口。

~~~java
package com.hong.learning;

import java.util.Map;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private static final Map<Long, User> USERS =
            new ConcurrentHashMap<>(Map.of(1001L, new User(1001L, "hong")));
    private static final AtomicLong NEXT_ID = new AtomicLong(1001L);

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public User createUser(@RequestBody CreateUserRequest request) {
        String nickname = request.getNickname();
        if (nickname == null || nickname.isBlank()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
        }

        Long id = NEXT_ID.incrementAndGet();
        User user = new User(id, nickname.strip());
        USERS.put(id, user);
        return user;
    }

    @GetMapping
    public List<User> listUsers(
            @RequestParam(name = "nickname", defaultValue = "") String nickname) {
        return USERS.values().stream()
                .filter(user -> nickname.isBlank() || user.getNickname().equals(nickname))
                .toList();
    }

    @GetMapping("/{id}")
    public User getUser(@PathVariable("id") Long id) {
        User user = USERS.get(id);
        if (user == null) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND);
        }
        return user;
    }
}
~~~

### application.yml

位于 src/main/resources。

~~~yaml
server:
  address: 127.0.0.1
  port: 8093
~~~

## 调用链与实际应用

浏览器发送 GET /api/users/1001，Spring MVC 匹配路径，将 1001 转换为 Long 后调用 getUser。方法从 Map 查出 User 并返回，配置好的 Jackson 消息转换器读取公开 getter，把对象序列化成 JSON，再写入 HTTP 响应。

~~~json
{"id":1001,"nickname":"hong"}
~~~

getId() 对应 JSON 的 id，getNickname() 对应 nickname。这里借助 Jackson 的默认属性识别规则，不是 Java 语言自动把对象变成 JSON。

Map<Long, User> 表示键为 Long、值为 User。第一节使用 Map.of 保存固定数据。第三节将其复制到可写的 ConcurrentHashMap，初始化时包含一条用户记录，新增请求可继续写入。目前没有数据库，重启后新增记录消失，分层和数据库按路线学习。

真实用户接口同样先匹配路由和参数，再查询业务数据，只是查询工作通常交给 Service 和数据访问层。

## 运行与常见错误

在 IDEA 将本目录 pom.xml 添加为 Maven 项目，等待加载完成，运行 RestDemoApplication.main。新示例无需设置 dev 参数，程序实参和环境变量可先留空。日志确认端口为 8093，访问 http://127.0.0.1:8093/api/users/1001。

终端从仓库根目录执行以下命令。

~~~sh
cd examples/day-10/rest-demo
./mvn-local.sh package
java -jar target/rest-demo-1.0.0-SNAPSHOT.jar
~~~

- /api/users/1001 应返回 HTTP 200 和用户 JSON。
- /api/users/9999 应返回 HTTP 404，固定数据里没有这个用户。ResponseStatusException 在本例指定响应状态，统一异常处理留到 Day 13。
- /api/users/abc 应返回 HTTP 400，路径匹配但 abc 无法转换成 Long，方法体不会执行。
- 地址必须包含类级和方法级路径，本例合并为 /api/users/{id}。
- 同一端口只启动一个实例。若运行配置沿用旧端口参数，要以日志确认实际端口。

## 实战练习与学习验收

[练习说明](../../exercises/day-10/README.md) · 自己添加一条固定用户数据并访问对应 ID。能说明路径如何合并、id 如何进入参数、对象如何成为 JSON 即达到本节目标。导师运行结果不计为学习者练习完成。

## 本节小结

请求路径 → 匹配映射 → 参数转换 → Controller 方法 → User → JSON。下一节学习查询参数，再继续 POST。

## 参考资料

- [廖雪峰 · 使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)
- [Spring MVC · REST Controllers](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-methods/responsebody.html)
- [Spring MVC · URI Patterns](https://docs.spring.io/spring-framework/reference/web/webmvc/mvc-controller/ann-requestmapping.html)


## 第二节 · 查询参数与列表响应

对应廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html) 和 [使用Spring MVC](https://liaoxuefeng.com/books/java/spring/web/mvc/index.html)。本节必须掌握 @RequestParam 与 @PathVariable 的区别，以及 List 返回 JSON 数组。下一节再学 POST 请求体。

### URL 如何携带参数

| 请求 | 参数来源 | Java 注解 |
|---|---|---|
| GET /api/users/1001 | 路径中的 1001 | @PathVariable("id") |
| GET /api/users?nickname=hong | 问号后的 nickname=hong | @RequestParam(name = "nickname", defaultValue = "") |

类级路径为 /api/users，方法上只写 @GetMapping，因此列表接口的地址就是 /api/users。它与 /{id} 的单用户查询同时存在。

### 完整新增方法

该方法放在 UserController 中，完整类和导入见本章前面的示例。

~~~java
@GetMapping
public List<User> listUsers(
        @RequestParam(name = "nickname", defaultValue = "") String nickname) {
    return USERS.values().stream()
            .filter(user -> nickname.isBlank() || user.getNickname().equals(nickname))
            .toList();
}
~~~

@RequestParam 从查询字符串取 nickname。defaultValue 指定参数缺省或空字符串时使用的值，所以本例不传参数也能调用。@RequestParam 默认通常要求参数存在，设置 defaultValue 后它变成可选。

USERS.values() 取得 Map 中的所有 User。stream/filter/toList 复用 Day 6 的写法，昵称为空白时不筛选，否则按昵称精确匹配，最终返回 List<User>。Spring 将列表中的对象序列化，得到 JSON 数组。

~~~json
[{"id":1001,"nickname":"hong"}]
~~~

前端请求可以写成 fetch('/api/users?nickname=hong')。NestJS 对应在控制器方法使用 @Query('nickname') 获取参数；Java 本例通过 defaultValue 表达默认值。

### 运行和边界

保存后在 IDEA 停止并重新运行 RestDemoApplication，启动日志确认实际端口。默认配置为 8093，之前的运行参数可能覆盖它。

- /api/users 返回全部固定用户。
- /api/users?nickname=hong 返回匹配的用户列表。
- /api/users?nickname=nobody 返回 HTTP 200 和空数组 []。列表查询没有匹配结果是正常结果，与按 ID 查找单个用户的 404 区分。
- 查询参数中文或特殊字符需要 URL 编码，前端可使用 URLSearchParams。

本节不接数据库，也未实现分页。在真实业务里，列表可按昵称、状态等过滤，数据量增大后通常由数据库执行筛选和分页。

### 动手与验收

先预测上述三个地址的返回结果，再在浏览器中调用。能区分路径参数和查询参数，理解为什么本节返回数组即可。个人新增数据的练习继续保留，导师只补必要示例。


## 第三节 · POST 与 JSON 请求体

继续对应廖雪峰的 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)。必须掌握 @PostMapping 与 @RequestBody，理解请求对象和响应对象可以不同。本节目标是提交昵称创建用户，再通过 GET 查到它。

### 完整请求对象

新增文件 CreateUserRequest.java，与 UserController 放在同一个包下。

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

本例提供无参构造方法与 setter，Jackson 可据此创建对象并设置 nickname。这是当前示例使用的绑定方式，其他项目也可采用带注解的构造方法或 record 等方式，不要求所有请求对象都照此实现。

### 方法完整实现

完整控制器与所有导入见本章前面。新增的方法如下。

~~~java
@PostMapping
@ResponseStatus(HttpStatus.CREATED)
public User createUser(@RequestBody CreateUserRequest request) {
    String nickname = request.getNickname();
    if (nickname == null || nickname.isBlank()) {
        throw new ResponseStatusException(HttpStatus.BAD_REQUEST);
    }

    Long id = NEXT_ID.incrementAndGet();
    User user = new User(id, nickname.strip());
    USERS.put(id, user);
    return user;
}
~~~

- @PostMapping 配合类级路径，处理 POST /api/users；同一路径的 GET 仍由列表方法处理。
- @RequestBody 让消息转换器读取 JSON 并转换为 CreateUserRequest。近似 NestJS 的 @Body()，Java 本例会创建实际请求对象。
- @ResponseStatus(HttpStatus.CREATED) 将成功状态设为 201。
- id 由服务端生成，请求只需要 nickname。传给本方法的请求类型是 CreateUserRequest，返回类型是 User。
- null 和全空白昵称返回 400，校验通过后去除首尾空白再保存。统一校验机制留到 Day 13。

### 存储方式的变化

Map.of 创建的 Map 不支持 put，因此控制器将初始数据复制到 ConcurrentHashMap 中。它可写，并支持并发请求下的基本读写。NEXT_ID 是 AtomicLong，初始值为 1001，incrementAndGet 以原子操作先加一再返回，首次新增 ID 为 1002。先理解为适合这个单进程示例的编号器，并发原理后续再学。

所有数据保存在当前进程内存，重启回到初始记录，多个应用实例也不会共享这份数据。正式业务将改用数据库及合适的 ID 生成方式。列表结果顺序没有保证，当前不实现分页。

### 实际请求

保存代码后在 IDEA 重新运行 RestDemoApplication。普通浏览器地址栏发 GET，需要用 Apifox、前端 fetch 或 curl 发 POST。以下 fetch 可放到同源页面的浏览器控制台中，在 http://127.0.0.1:8093/api/users 页面执行。

~~~javascript
const response = await fetch('/api/users', {
  method: 'POST',
  headers: { 'Content-Type': 'application/json' },
  body: JSON.stringify({ nickname: '小明' })
});
console.log(response.status); // 201
console.log(await response.json());
~~~

服务刚启动且无其他新增请求时，响应示例如下。

~~~json
{"id":1002,"nickname":"小明"}
~~~

再访问 /api/users/1002 即可查询到。实际操作以新增响应里的 id 为准。

终端也可运行以下完整请求。

~~~sh
curl -i -X POST http://127.0.0.1:8093/api/users \
  -H 'Content-Type: application/json' \
  -d '{"nickname":"小明"}'
~~~

JSON 格式错误或空请求体通常返回 400；请求 Content-Type 应为 application/json。有效 JSON 中缺少 nickname 时，本例按 null 处理并返回 400。新增成功后的 GET 复用原接口，不需要新增查询代码。

### 学习验收与下一步

先自己提交昵称，记录实际 id，再查询它。比较 JSON 请求体、Java 请求对象、Java 响应对象与 JSON 响应之间的关系。完成情况按学习者反馈记录，导师运行不代替个人练习。

下一步整理请求完整调用链，再进入 Day 11 的 Controller、Service 等分层，数据库仍按后续路线学习。
