# Day 9 · Spring Boot 入门

## 学习目标

启动 HTTP 服务，找到入口和配置文件。先掌握启动流程，接口细节留到 Day 10。

## 知识点优先级

- 必须掌握 · 运行 main、识别启动成功日志、修改 application.yml、区分打包和启动。
- 理解即可 · starter、自动配置、内置 Tomcat、Spring 容器。
- 后续学习 · 路由参数、依赖注入原理、环境配置切换。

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

目前在 Day 9 第一节，调用链为 main → SpringApplication.run → 内置服务器监听 → 浏览器访问接口。环境配置切换后续继续。

## 参考资料

- [Spring Boot 3.5 文档](https://docs.spring.io/spring-boot/3.5/)
- [Spring 官方 REST 服务入门](https://spring.io/guides/gs/rest-service)
