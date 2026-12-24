# Day 12 · Spring 容器与依赖注入

## 预习导航与学习安排

先阅读廖雪峰的 [使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)，关注谁创建对象、谁保存对象、怎样取得依赖。教材的 XML 配置先理解概念，本项目使用 Spring Boot 注解配置。结合 [第一个Spring Boot应用](https://liaoxuefeng.com/books/java/springboot/first-webapp/index.html) 回看启动入口即可。

今天依次学习容器与 Bean、组件扫描和注入、常见注册方式，以及多个实现时怎样选择依赖。当前进入第四节，理解同类型多个 Bean 的默认选择与明确选择。完成目标是解释 Controller 的 Service 由谁提供。后续章节按理解情况展开，不因预告记为已讲解。

## 学习目标与知识点优先级

- 必须掌握 · Bean 是 Spring 容器管理的对象，ApplicationContext 是访问容器的接口，组件扫描可注册 @Service 类。
- 理解即可 · 默认单例在同一容器中通常复用同一实例，getBean 按类型获取对象。
- 必须掌握 · @Service、@RestController 配合组件扫描和构造方法注入的用法。
- 必须掌握 · @Configuration 配置类与 @Bean 方法注册的基本用法。
- 必须掌握 · 阅读 @Qualifier 指定依赖的代码。
- 理解即可 · @Primary 的默认候选作用，多个同类型 Bean 的选择。

## 核心概念与前端对照

UserService.java 定义一个类，new UserService() 创建该类的对象。把类交给 Spring 注册、由容器负责创建和管理的实例称为 Bean。不是所有用 new 创建的对象都会自动变成 Bean，例如之前的 UserResponse 是普通响应对象。

NestJS 的 DI 容器管理 providers，Spring 的 ApplicationContext 管理 Bean。@Service 配合扫描对应在 NestJS 中将 provider 注册给模块的部分职责，具体注册机制不同。

## 完整可运行示例

**版本提示** · 本章按学习顺序保留早期代码。当前完整工程已扩展到第四节，直接运行仓库当前源码即可；不要把早期类定义与第四节代码混用。

独立示例 [bean-demo](../../examples/day-12/bean-demo/pom.xml) 使用 JDK 21、Spring Boot 3.5.16，依赖 spring-boot-starter。本节用控制台直接观察容器，没有 Web starter，因此没有 HTTP 端口，执行完会退出。

### UserService.java（第一节版本）

下面保留第一节使用 @Service 的写法便于对照。仓库中的当前文件已在第三节改为由 AppConfig 的 @Bean 方法创建，请按第三节完整代码运行。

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


## 第二节 · Spring 怎样找到需要注入的对象

本节继续对应廖雪峰的 [使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)，用现有 Day 11 注解版代码理解，XML 配置暂缓。必须掌握扫描、注册与构造方法注入的关系。

### 先把容器和控制器分清

ApplicationContext 是访问 Spring 容器的接口，getBean 是其提供的获取 Bean 的方法。UserController 是处理 HTTP 请求的类，本身也由容器管理。业务中通常使用构造方法注入，无需反复调用 getBean。

### 直接阅读可运行的用户接口

沿用现有 [layered-demo 完整工程](../../examples/day-11/layered-demo/pom.xml)，这次没有新增 Java 文件或改变接口。完整定义分别见 [启动类](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/LayeredDemoApplication.java)、[UserService](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/UserService.java)、[UserController](../../examples/day-11/layered-demo/src/main/java/com/hong/learning/UserController.java)。运行 LayeredDemoApplication，默认访问 http://127.0.0.1:8095/api/users/1001。

启动类位于 com.hong.learning 包，@SpringBootApplication 默认启动对该包及其子包的组件扫描。UserService 与 UserController 都在此范围。

| 注解 | 用途 |
|---|---|
| @Component | 通用的组件标记，配合扫描注册 Bean |
| @Service | 业务组件标记，是 @Component 的特化 |
| @RestController | Web 控制器标记，既参与组件注册，又支持将方法返回值写入响应体 |

这些注解不是 Java 关键字，框架读取注解后执行相应注册和处理流程。@Service 本身不负责生成 SQL、执行事务，也不会自动保证业务正确。

Controller 构造方法中的完整注入片段如下，其余方法见上述完整文件。

~~~java
private final UserService userService;

public UserController(UserService userService) {
    this.userService = userService;
}
~~~

Spring 发现这个构造方法需要 UserService 类型的实例，找到对应 Bean 后传入，再保存到字段。字段和参数是两个变量，赋值后引用同一个对象。当前只有一个构造方法，因此可以省略 @Autowired。

概念上可以分成两段执行过程。

~~~text
启动时
扫描组件 → 注册 Bean 定义 → 创建所需实例 → 构造方法注入

请求时
匹配路由 → Controller 使用已保存的 userService → 执行业务方法
~~~

这是概念上的简化顺序，框架会根据依赖关系安排实际初始化。请求时无需重新执行整个启动过程。

### 为什么注入失败

如果 UserService 不在扫描范围，或者没有通过注解、@Bean 等方式注册，当前必需的构造方法依赖就无法提供，应用通常在启动时报告缺少 Bean。单独写一个普通类或同包可直接引用，并不等于它已注册进容器。

NestJS 中需要将 provider 注册到模块，Spring Boot 此例通过注解加组件扫描注册。两者都需要让容器知道有哪些组件可以提供。

### 本节验收和后续安排

指出启动类、Service 和 Controller 的包名，找到两个组件注解和构造方法，按启动与请求两段解释。无需新增业务代码。下一节学习 @Configuration 与 @Bean，了解如何注册由方法创建的对象。


## 第三节 · @Configuration 与 @Bean

沿用本章预习的 [使用IoC容器](https://liaoxuefeng.com/books/java/spring/ioc/basic/index.html)，这一节用 Spring Boot 的 Java 配置方式实现对象注册。必须掌握注解分别放在类上还是方法上，理解谁执行创建方法。

### 同一个 Service，换一种注册方式

第一节在 UserService 上加 @Service，让 Spring 扫描并创建。第三节去掉它，改为在配置类的方法中显式创建，再将返回对象注册为 Bean。BeanDemoApplication 不需要修改，getBean 和默认实例复用结果仍保持一致。

[当前完整 UserService.java](../../examples/day-12/bean-demo/src/main/java/com/hong/learning/UserService.java) 如下。

~~~java
package com.hong.learning;

public class UserService {
    public String getNickname() {
        return "hong";
    }
}
~~~

新增的 [完整 AppConfig.java](../../examples/day-12/bean-demo/src/main/java/com/hong/learning/AppConfig.java) 如下。

~~~java
package com.hong.learning;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AppConfig {
    @Bean
    public UserService userService() {
        return new UserService();
    }
}
~~~

@Configuration 标记配置类，它位于启动类扫描范围内。@Bean 标在方法上，声明由这个方法提供容器管理的对象。Spring 根据注册信息调用 userService()，把返回的 UserService 实例交给容器管理。方法名默认是 Bean 名称，返回类型说明它提供的对象类型。

return new UserService() 是实际创建对象的代码。普通方法中 new 出来的对象不会自动注册，当前对象能成为 Bean，是因为该方法被 Spring 作为 @Bean 工厂方法管理和调用。

### 为什么没有人手动调用这个方法

~~~text
Spring 扫描到 AppConfig
    → 识别其中的 @Bean 方法
    → 根据需要调用 userService()
    → 管理它返回的实例
    → 需要 UserService 的构造方法可以接收该实例
~~~

在当前默认配置下，启动时创建这个单例 Bean。不是每次 getBean 或每个 HTTP 请求都调用一次方法再 new 对象。Day 11 的用户接口仍使用 @Service 方式，本次仅改 Day 12 的独立演示工程。

### 实战用途与 NestJS 对照

自己写的业务类常用 @Service。引入第三方客户端、SDK 等类时，通常无法编辑其源码加组件注解，也可能需要在创建时传入参数，这时可以通过 @Bean 方法声明创建过程。NestJS 中的 useFactory 自定义 provider 与此近似，工厂函数提供由容器管理的实例。

当前用已有 UserService 演示，是为了集中看清注册机制，不表示每个 Service 都要从 @Service 改成 @Bean。

| 方式 | 注解位置 | 创建过程 |
|---|---|---|
| @Service | 类上 | Spring 扫描注册并创建实例 |
| @Bean | 配置类的方法上 | Spring 调用工厂方法，管理返回实例 |

两种方式都可提供可注入的 Bean。这个演示只选择 @Bean 注册 UserService，因此已移除原 @Service，避免额外注册同类型实例导致选择歧义。普通 UserResponse 等传输对象继续按需 new，不需注册为 Bean。

### 运行与学习验收

在 IDEA 重新运行 BeanDemoApplication，预期仍输出昵称 hong 和两次获取同一对象为 true。启动类和 Maven 运行命令沿用第一节，不启动 HTTP 服务。

解释 @Configuration、@Bean 分别标记什么，以及哪一行实际创建对象。理解后再讨论多个同类型 Bean 如何选择，暂不引入其他第三方依赖。


## 第四节 · 同类型多个 Bean 的选择

继续使用当前 bean-demo，理解即可。学习者已将 @Bean 注册联系到 NestJS provider。本节再看容器中同类型有两个实例时怎样表达选择。为了延续已有例子，这里将 UserService 构造方法增加昵称参数，分别创建普通与访客实例，仅演示选择机制，不要求真实项目因此创建两个用户业务服务。更常见的实际场景包括两个同类型第三方客户端连接不同服务地址，或一个接口的多个实现。

### 当前完整源码

以下为第四节全部 Java 文件，均在 com.hong.learning 包中。第三节的无参 UserService 已更新，运行时以这些完整定义为准。

### UserService.java

~~~java
package com.hong.learning;

public class UserService {
    private final String nickname;

    public UserService(String nickname) {
        this.nickname = nickname;
    }

    public String getNickname() {
        return nickname;
    }
}
~~~

### AppConfig.java

~~~java
package com.hong.learning;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

@Configuration
public class AppConfig {
    @Bean
    @Primary
    public UserService userService() {
        return new UserService("hong");
    }

    @Bean
    public UserService guestUserService() {
        return new UserService("游客");
    }
}
~~~

### WelcomeService.java

~~~java
package com.hong.learning;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class WelcomeService {
    private final UserService userService;

    public WelcomeService(@Qualifier("guestUserService") UserService userService) {
        this.userService = userService;
    }

    public String welcome() {
        return "欢迎，" + userService.getNickname();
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

            WelcomeService welcomeService = context.getBean(WelcomeService.class);
            System.out.println(welcomeService.welcome());
        }
    }
}
~~~

### 两个对象如何选择

@Bean 方法名默认作为 Bean 名称。此例有两个不同实例，它们的类型都是 UserService。

| Bean 名称 | 创建方式 | 提供的昵称 |
|---|---|---|
| userService | new UserService("hong") | hong |
| guestUserService | new UserService("游客") | 游客 |

@Primary 标在 userService 的工厂方法上，表示按 UserService 类型寻找单个依赖、没有更具体限定时优先选它。因此启动类按类型 getBean 得到 hong 对应实例。

WelcomeService 的构造方法写了 @Qualifier("guestUserService")，明确限定候选为访客 Bean，因此注入的字段调用 getNickname 得到游客。字段名仍叫 userService，但选择依据是显式限定符；本例以 Bean 名称进行匹配。

@Qualifier 是在符合所需类型的候选中进一步限定，不是给每次请求动态切换实现。依赖在 WelcomeService 创建时确定。@Primary 也不会删除另一个 Bean，更不会将两个实例变成同一个对象。

对照 NestJS，可以近似理解为注册两个带不同 token 的 provider，使用 @Inject('GUEST_USER_SERVICE') 明确选择。Spring 本例先按 Java 类型识别候选，再用限定信息选择，规则与 NestJS token 并不完全一致。

### 运行与常见问题

运行 BeanDemoApplication，不启动 HTTP 服务。关键输出如下。

~~~text
昵称：hong
两次获取是否为同一对象：true
欢迎，游客
~~~

前两次获取的是默认 userService Bean，仍然是同一个实例；WelcomeService 使用的是另一个 guestUserService Bean。默认单例针对每个 Bean 定义，不是每种 Java 类型只能有一个实例。

同类型有多个候选却没有足够选择信息时，单个依赖可能出现不唯一错误。Spring 还存在按依赖名称等选择规则，这里不依赖隐含匹配，优先使用清晰的 @Qualifier 或合适的 @Primary。无需背完整规则。

### 学习验收与后续安排

先自己预测 WelcomeService 去掉 @Qualifier 后会得到哪个实例，再运行观察，最后恢复代码。不增加第三个实现。下一步收束 Day 12，随后 Day 13 学参数校验、统一响应和全局异常处理，预告不计为已讲解。

参考 [Spring · Qualifiers](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-qualifiers.html) 和 [Spring · Primary](https://docs.spring.io/spring-framework/reference/core/beans/annotation-config/autowired-primary.html)。
