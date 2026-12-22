# Day 12 · Spring 容器与依赖注入

## 预习导航与学习安排

先阅读廖雪峰的 [使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)，关注谁创建对象、谁保存对象、怎样取得依赖。教材的 XML 配置先理解概念，本项目使用 Spring Boot 注解配置。结合 [第一个Spring Boot应用](https://liaoxuefeng.com/books/java/springboot/first-webapp/index.html) 回看启动入口即可。

今天依次学习容器与 Bean、组件扫描和注入、常见注册方式，以及多个实现时怎样选择依赖。当前第一节只观察容器里保存的实例。完成目标是区分类、对象、Bean，解释 Controller 的 Service 由谁提供。后续章节按理解情况展开，不因预告记为已讲解。

## 学习目标与知识点优先级

- 必须掌握 · Bean 是 Spring 容器管理的对象，ApplicationContext 是访问容器的接口，组件扫描可注册 @Service 类。
- 理解即可 · 默认单例在同一容器中通常复用同一实例，getBean 按类型获取对象。
- 后续学习 · @Component、@Bean、@Configuration 的用法，多个实现时的 @Qualifier、@Primary。

## 核心概念与前端对照

UserService.java 定义一个类，new UserService() 创建该类的对象。把类交给 Spring 注册、由容器负责创建和管理的实例称为 Bean。不是所有用 new 创建的对象都会自动变成 Bean，例如之前的 UserResponse 是普通响应对象。

NestJS 的 DI 容器管理 providers，Spring 的 ApplicationContext 管理 Bean。@Service 配合扫描对应在 NestJS 中将 provider 注册给模块的部分职责，具体注册机制不同。

## 完整可运行示例

独立示例 [bean-demo](../../examples/day-12/bean-demo/pom.xml) 使用 JDK 21、Spring Boot 3.5.16，依赖 spring-boot-starter。本节用控制台直接观察容器，没有 Web starter，因此没有 HTTP 端口，执行完会退出。

### UserService.java

~~~java
package com.hong.learning;

import org.springframework.stereotype.Service;

@Service
public class UserService {
    public String getNickname() {
        return "hong";
    }
}
~~~

### BeanDemoApplication.java

~~~java
package com.hong.learning;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ConfigurableApplicationContext;

@SpringBootApplication
public class BeanDemoApplication {
    public static void main(String[] args) {
        try (ConfigurableApplicationContext context =
                SpringApplication.run(BeanDemoApplication.class, args)) {
            UserService first = context.getBean(UserService.class);
            UserService second = context.getBean(UserService.class);

            System.out.println("昵称：" + first.getNickname());
            System.out.println("两次获取是否为同一对象：" + (first == second));
        }
    }
}
~~~

## Java 语法和调用关系

SpringApplication.run 返回 ConfigurableApplicationContext，即当前应用上下文，它扩展 ApplicationContext，额外提供关闭等配置管理能力。变量 context 保存这个返回值。

context.getBean(UserService.class) 表示按 UserService 类型从容器获取实例。UserService.class 是表示这个类的 Class 对象，不是创建实例。此处两个变量取到同一容器默认单例实例，所以 first == second 为 true。这里用 == 判断对象身份，不是比较业务属性。

try-with-resources 在演示执行结束后关闭上下文，联系 Day 7 的自动关闭资源。本例将 main 的资源类型声明为可关闭的 ConfigurableApplicationContext。

@Service 让这个类成为组件扫描的候选，启动类默认扫描所在包 com.hong.learning 及子包。Spring 创建并管理对应实例。原 Day 11 的 Controller 需要 UserService 时，Spring 就将合适的 Bean 传给构造方法，不需要 Controller 自己调用 getBean。

## 运行与实际应用场景

在 IDEA 将 examples/day-12/bean-demo/pom.xml 添加为 Maven 项目，运行 BeanDemoApplication.main。该独立例子不需要 dev 或端口参数。

也可从仓库根目录执行以下命令。

~~~sh
cd examples/day-12/bean-demo
./mvn-local.sh package
java -jar target/bean-demo-1.0.0-SNAPSHOT.jar
~~~

关键输出如下。

~~~text
昵称：hong
两次获取是否为同一对象：true
~~~

实际业务继续采用构造方法注入。本节手动 getBean 用于看清容器管理的对象，不要求把原有业务改成到处查找依赖。

## 常见错误与注意事项

- @Service 标在类上，由扫描和注册配置使其进入容器；孤立地给未扫描的类加注解不能保证注册。
- 默认单例指同一容器对应 Bean 的实例复用，不是整个 JVM 只能创建一个这种类型的对象。
- Spring 单例不会自动让对象字段线程安全。
- DTO、VO 无需为了传输数据而添加 @Service。

## 实战练习与学习验收

[练习](../../exercises/day-12/README.md) · 运行并确认两个输出，回看 Day 11 的构造方法，区分谁提供依赖与谁调用业务方法。导师运行通过不计为学习者已掌握。

## 本节小结

Spring 容器创建并管理 Bean，依赖注入把需要的 Bean 交给另一个对象。分层规定职责位置，对象由容器组装。下一节再学习组件注册注解。

## 参考资料

- [廖雪峰 · 使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)
- [Spring · Bean 概述](https://docs.spring.io/spring-framework/reference/core/beans/introduction.html)
- [Spring · Bean 作用域](https://docs.spring.io/spring-framework/reference/core/beans/factory-scopes.html)
