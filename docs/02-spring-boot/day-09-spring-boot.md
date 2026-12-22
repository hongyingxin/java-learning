# Day 9 · Spring Boot 入门

## 廖雪峰教材预习导航

按下面顺序阅读，先看启动和配置相关内容。链接及标题已根据教程目录核对。

| 顺序 | 对应章节 | 本次阅读范围 |
|---|---|---|
| 1 | [第一个Spring Boot应用](https://liaoxuefeng.com/books/java/springboot/first-webapp/index.html) | 重点看 Maven 依赖、启动类与应用启动流程，页面模板相关内容先浏览即可 |
| 2 | [打包Spring Boot应用](https://liaoxuefeng.com/books/java/springboot/package/index.html) | 理解 Boot 插件、可执行 JAR 与 java -jar，衔接 Day 8 |
| 3 | [使用Profiles](https://liaoxuefeng.com/books/java/springboot/profiles/index.html) | 预习开发环境配置与环境切换 |
| 4 | [加载配置文件](https://liaoxuefeng.com/books/java/springboot/configuration/index.html) | 先看配置来源和覆盖的基本用途，复杂细节遇到时再查 |

当前浏览的「Spring → IoC容器 → 使用IoC容器」主要对应 Day 12，可先建立概念。我们的路线先跑通 Spring Boot，再结合业务代码学习 IoC，因此无需先读完整个 Spring 章节。

## 当前进度与接下来学习的内容

- 已验证 · 学习者在 IDEA 启动应用成功，GET /api/ping 实际返回 HTTP 200 和 pong。
- 当前环节 · 第二节，认识 application.yml 和 Profiles，用 dev 配置演示环境切换，学习者操作待反馈。
- 下一步 · 读懂启动日志中的环境与端口，再进入 Day 10 的接口开发。
- Day 9 目标 · 能自己启动和停止服务、找到配置、切换运行环境，并区分源码运行和 JAR 运行。配置练习尚未验收。
- Day 10 预告 · 编写用户查询与新增接口，学习 Controller、GET/POST、路径参数、查询参数、JSON 请求和响应。

Day 10 可提前阅读 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)，重点看 @RestController、路由映射和 JSON；需要补充背景时再浏览 [使用Spring MVC](https://liaoxuefeng.com/books/java/spring/web/mvc/index.html)。页面模板与视图渲染暂缓，当前项目以供前端调用的 HTTP API 为主。

## 学习目标

启动 HTTP 服务，找到入口和配置文件。先掌握启动流程，接口细节留到 Day 10。

## 知识点优先级

- 必须掌握 · 运行 main、识别启动成功日志、修改 application.yml、区分打包和启动。
- 理解即可 · starter、自动配置、内置 Tomcat、Spring 容器。
- 后续学习 · 路由参数、依赖注入原理。

## 核心概念与前端知识对照

Spring 提供容器、依赖注入等能力。Spring Boot 基于 Spring 提供自动配置、starter 和启动打包支持，方便创建应用。

| NestJS | 本例 Spring Boot |
|---|---|
| main.ts 中的 bootstrap | BootDemoApplication.main |
| NestFactory.create(AppModule) | SpringApplication.run 的部分职责 |
| app.listen(port) | 内置服务器根据配置启动监听 |
| Controller 路由装饰器 | @RestController、@GetMapping |
| 项目配置 | application.yml |

## Java 语法与完整可运行示例

示例在 [boot-demo](../../examples/day-09/boot-demo/pom.xml)。沿用路线的 JDK 21 与 Spring Boot 3.x，固定使用 3.5.16，已从 Maven Central 获取并构建验证，此处不作为最新版本推荐。

### 启动入口

~~~java
package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

@SpringBootApplication
public class BootDemoApplication {
    public static void main(String[] args) {
        SpringApplication.run(BootDemoApplication.class, args);
    }
}
~~~

main 仍然是程序入口。@SpringBootApplication 标记启动配置类，启用自动配置，默认从当前包向下扫描组件。SpringApplication.run 创建 Spring 应用上下文，本例包含 Web 依赖，因此还会启动内置 Tomcat。BootDemoApplication.class 是这个类的 Class 对象，联系 Day 7 的反射知识。

### 用来确认启动的接口

~~~java
package com.hong.learning;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class PingController {
    @GetMapping("/api/ping")
    public String ping() {
        return "pong";
    }
}
~~~

@RestController 使类成为 Spring 管理的 Web 控制器，方法返回值写入 HTTP 响应。@GetMapping 将 GET /api/ping 对应到 ping 方法。今天先用它确认服务可访问，Day 10 展开路由。

### 配置文件

路径为 src/main/resources/application.yml。

~~~yaml
server:
  address: 127.0.0.1
  port: 8090
~~~

server.port 决定端口，server.address 限制监听本机地址。创建示例时 8080 已被其他程序占用，因此选择 8090。YAML 使用空格缩进，避免 Tab。修改后在 IDEA 重新运行。运行打包后的 JAR 时，需重新打包以包含修改。

### POM 中的关键配置

完整配置见示例 pom.xml。

- spring-boot-starter-parent 提供依赖版本管理和构建默认配置，parent 用于继承 Maven 项目配置。
- spring-boot-starter-web 引入 Spring MVC、内置 Tomcat 等依赖。
- starter 省略 version，是因为父配置管理了相应版本。
- spring-boot-maven-plugin 把普通 JAR 重新打包成包含所需依赖的可执行 Spring Boot JAR。

## 本机运行

在 IDEA 右键示例 pom.xml，添加为 Maven 项目并重新加载，使用 JDK 21。打开 BootDemoApplication.java，运行 main 旁的绿色三角。日志出现 Started BootDemoApplication 和 Tomcat started on port 8090 后，访问 http://127.0.0.1:8090/api/ping，应得到 pong。根路径 / 未定义接口，返回 404。

也可从仓库根目录执行以下命令。

~~~sh
cd examples/day-09/boot-demo
./mvn-local.sh package
java -jar target/boot-demo-1.0.0-SNAPSHOT.jar
~~~

本机脚本复用 IDEA 内置 Maven，临时选择 JDK 21。启动进程会持续运行，IDEA 点击停止，终端按 Ctrl+C。避免同时启动两份占用相同端口的实例。

## 实际项目应用场景

后续用户、聊天室接口会运行在 HTTP 服务里。本节是启动示例，业务项目仍在 project/social-server。

## 常见错误与注意事项

- package 完成后，需运行 main 或 java -jar 才能启动服务。
- 端口占用时检查来源或调整端口。
- 启动类在 com.hong.learning，控制器也位于这个包下，默认扫描可找到。
- 按学习者要求暂缓测试专题，本例没有测试依赖和测试代码。
- 本节 Boot 插件生成的可执行 JAR 包含依赖，与 Day 8 普通 JAR 的结构有差别。

## 实战练习与学习验收

[练习说明](../../exercises/day-09/README.md) · 自己在 IDEA 启动，看到 pong 后修改端口并重新运行。能找到入口与配置文件，区分打包和启动即可。导师运行通过不等于学习者完成练习。

## 本章小结

启动调用链为 main → SpringApplication.run → 内置服务器监听 → 浏览器访问接口。第二节继续用配置文件调整服务运行环境。

## 参考资料

- [Spring Boot 3.5 文档](https://docs.spring.io/spring-boot/3.5/)
- [Spring 官方 REST 服务入门](https://spring.io/guides/gs/rest-service)

## 第二节 · application.yml 与 Profiles

本节对应廖雪峰的 [使用Profiles](https://liaoxuefeng.com/books/java/springboot/profiles/index.html)。必须掌握如何选择配置并在日志中确认生效，复杂配置优先级理解即可。

### 默认配置与开发配置

当前完整 application.yml 如下。

```yaml
server:
  address: 127.0.0.1
  port: 8090
```

对照 JS 对象，它表达的是 `{ server: { address: "127.0.0.1", port: 8090 } }`。Spring Boot 自动读取这个约定名称的配置文件，server.port 是它认识的配置项。自定义业务配置如何读取，后续再讲。

新增的完整 [application-dev.yml](../../examples/day-09/boot-demo/src/main/resources/application-dev.yml) 如下。

```yaml
server:
  port: 8091
```

激活 dev 后，Spring Boot 仍然加载 application.yml，再加载 application-dev.yml。同名配置采用 dev 文件的值，未覆盖的配置继续使用基础文件的值。因此最终地址为 127.0.0.1，端口为 8091。dev 是我们选择的环境名称，文件名符合 application-{profile}.yml 约定即可。

前端可近似对照 Vite 的 `.env`、`.env.development` 与 `--mode development`，但 Spring 的配置还涉及更多来源，具体规则以 Spring Boot 为准。

### 在 IDEA 激活 dev

1. 点击顶部 BootDemoApplication 运行配置旁的下拉菜单，进入编辑配置（Edit Configurations）。
2. 找到程序实参（Program arguments），填写 `--spring.profiles.active=dev`。看不到该字段时，通过修改选项（Modify options）显示它。
3. 保存并重新运行。已有实例可先停止，再运行。
4. 日志中应包含 `The following 1 profile is active: "dev"` 和 `Tomcat started on port 8091`。
5. 访问 http://127.0.0.1:8091/api/ping，应得到 pong。

程序实参传给 main 的 String[] args，再由 SpringApplication.run 解析。清空该参数并重启，会回到默认配置的 8090。环境切换不需要修改 Java 代码。

### 可执行 JAR 的等价运行方式

在示例目录重新打包，以包含新增文件，再启动。

```sh
./mvn-local.sh package
java -jar target/boot-demo-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev
```

命令行也可直接覆盖端口，例如追加 `--server.port=8092`。在本例的配置来源中，命令行参数优先于文件中的端口。这里无需背完整优先级列表。

### 业务用途和注意事项

实际项目可用不同 Profile 选择开发环境和生产环境的数据库地址、日志级别等。本节只演示端口，尚未接入数据库。生产密码通过环境变量或部署平台提供，避免写入仓库。

YAML 用空格缩进。修改文件后需要重启才能让本例重新读取配置。若日志显示端口占用，检查已有实例或选择其他端口。Profile 的名称本身不会自动限制网络访问，实际效果由配置决定。

动手部分见 [Day 9 练习](../../exercises/day-09/README.md)。能解释为什么 dev 文件只写端口也能保留基础配置的 address，即达到本节理解目标。

## 第三节 · 启动参数与环境变量

本节对应廖雪峰的 [加载配置文件](https://liaoxuefeng.com/books/java/springboot/configuration/index.html)。必须掌握如何在运行时覆盖端口，完整配置优先级理解即可。

### 同一份应用，在运行时选择配置

配置已经包含在 JAR 中时，可以通过启动参数覆盖设置。在 boot-demo 目录运行已有的 JAR。

```sh
java -jar target/boot-demo-1.0.0-SNAPSHOT.jar --spring.profiles.active=dev --server.port=8092
```

此时 dev 已激活，但端口为 8092，因为命令行参数覆盖了 application-dev.yml 的 8091。只更换启动参数时无需重新打包。修改源码或希望更新打包进去的配置文件时，才需重新构建 JAR。

### 用环境变量表达同样的设置

Node.js 常通过 process.env.PORT 读取端口。Spring Boot 也能读取环境变量，并把约定名称映射到配置项。

| Spring 配置项 | 环境变量 |
|---|---|
| spring.profiles.active | SPRING_PROFILES_ACTIVE |
| server.port | SERVER_PORT |

macOS 的终端可执行以下命令。前面的赋值只作用于本次启动的进程，不修改全局环境。

```sh
SPRING_PROFILES_ACTIVE=dev SERVER_PORT=8092 java -jar target/boot-demo-1.0.0-SNAPSHOT.jar
```

与命令行参数的区别在于传递位置。程序实参进入 main 的 args，环境变量由进程环境提供，框架会分别读取。

### 在 IDEA 中配置

编辑 BootDemoApplication 的运行配置，两种方式选一种即可。

- 程序实参填写 `--spring.profiles.active=dev --server.port=8092`。
- 或清空相关程序实参，在环境变量（Environment variables）编辑器中分别添加 SPRING_PROFILES_ACTIVE=dev 和 SERVER_PORT=8092。字段未显示时通过修改选项显示。

重启后看日志里的端口，访问 http://127.0.0.1:8092/api/ping。避免同时填了参数和环境变量后忘记哪一处生效。本例只涉及以下来源，优先顺序为命令行参数 → 操作系统环境变量 → application-dev.yml → application.yml；这不是 Spring Boot 全部配置来源的清单。

### 日常开发的使用方式

开发机可通过 IDEA 配置环境变量，服务器和容器由部署平台注入值。Spring Boot 默认不会像部分 Node.js 工具那样自动读取项目里的 .env 文件，需使用实际环境变量或明确配置加载方式。

Day 9 的讲解范围到此覆盖启动、配置、Profile 和运行时覆盖。学习者切换练习仍待反馈。下一步 Day 10 进入 Controller、GET/POST、参数接收与 JSON，可提前看 [使用REST](https://liaoxuefeng.com/books/java/spring/web/rest/index.html)。
