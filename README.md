# java-learning

面向拥有约 8 年 JavaScript、TypeScript、Vue 开发经验，并接触过 Node.js、NestJS 的开发者，利用 30 天、每天 2～3 小时，在 AI 辅助下建立 Java 后端业务开发能力。

目标是能够启动和理解 Java 后端项目，追踪请求到数据库的调用链，新增常规接口，编写 SQL，调试问题并审查 AI 生成的代码。学习重点是项目实践。

## 从这里开始

1. 阅读 [完整学习路线](ROADMAP.md)。
2. 发送“开始 Day 1”，再按当天教材完成学习和练习。
3. 发送“检查我的练习”获取代码 Review。
4. 发送“今天学习结束”，根据实际完成情况更新 [学习进度](PROGRESS.md)。

当前状态：Day 1 环境学习已完成，简单打印练习和面试口述按用户要求跳过；继续 Day 2 的 Java 与 TypeScript 类型差异。实战业务代码尚未生成。

Day 1 教材：[Java 运行链路与第一个程序](docs/01-java-basics/day-01-environment-and-hello-world.md)；[练习任务](exercises/day-01/README.md)。

## 学习方式

以在线教程、AI 对照讲解、代码练习和业务实战相结合。优先对比 Java 与 JavaScript / TypeScript、Spring Boot 与 NestJS 的差异，跳过已掌握的通用编程知识。练习先自己尝试，再由 AI 讲解和审查。

## 六、每日学习时间分配

以每天 150 分钟为标准：

| 学习任务 | 时间 | 内容 |
|---|---|---|
| 阅读教程 | 45 分钟 | 学习当天核心知识 |
| AI 辅助讲解 | 30 分钟 | 前端知识对照、疑难解答 |
| 代码实战 | 60 分钟 | 编写、运行、调试代码 |
| 知识总结 | 15 分钟 | 整理 Markdown 笔记 |

如果当天只有 2 小时，优先保证核心知识学习和代码实战。

如果当天有 3 小时，可以增加项目练习和复习时间。

## 仓库导航

```text
java-learning/
├── AGENTS.md                 # 个人背景、学习约束与 AI 教学规范
├── README.md                 # 项目介绍、学习方式、资料导航
├── ROADMAP.md                # 完整 30 天学习计划
├── PROGRESS.md               # 每日进度、问题与验收记录
├── docs/
│   ├── 01-java-basics/        # Day 1～7 教材
│   ├── 02-spring-boot/        # Day 8～14 教材
│   ├── 03-database/           # Day 15～22 教材
│   └── 04-project/            # Day 23～30 教材
├── examples/                 # 可运行的知识点示例
├── exercises/                # 每日练习与任务
└── project/
    └── social-server/        # 简化版语音社交服务端（待学习时实现）
```

## 七、学习资料

### 主教材

廖雪峰 Java 教程：

https://liaoxuefeng.com/books/java/index.html

第一阶段以该教程为主，不需要同时学习多套 Java 基础课程。

### 辅助资料

| 学习资料 | 地址 | 用途 |
|---|---|---|
| Java 官方教程 | https://dev.java/learn/ | Java 标准语法 |
| JavaGuide | https://javaguide.cn/ | 知识补充 |
| Spring 官方指南 | https://spring.io/guides | Spring Boot 实战 |
| MyBatis | https://mybatis.org/mybatis-3/zh_CN/ | 持久层开发 |
| MyBatis-Plus | https://baomidou.com/ | 数据库 CRUD |
| 小林 coding | https://xiaolincoding.com/ | MySQL、Redis |
| 若依 | https://doc.ruoyi.vip/ | 实际项目参考 |
| 若依前后端分离版 | https://gitee.com/y_project/RuoYi-Vue | 项目源码参考 |

### 廖雪峰 Java 教程学习优先级

| 章节 | 学习优先级 |
|---|---|
| Java 快速入门 | 快速阅读 |
| 面向对象编程 | 必须掌握 |
| 异常处理 | 必须掌握 |
| 反射 | 理解概念 |
| 注解 | 必须掌握 |
| 泛型 | 必须掌握 |
| 集合 | 必须掌握 |
| IO | 了解基础 |
| 日期与时间 | 按需学习 |
| 单元测试 | 掌握基础 |
| 正则表达式 | 快速阅读 |
| 加密与安全 | 按需学习 |
| 多线程 | 了解基础 |
| 网络编程 | 暂缓 |
| 函数式编程 | 必须掌握 |
| 设计模式 | 暂缓 |
| Maven 基础 | 必须掌握 |
| JDBC 编程 | 理解原理 |
| XML 与 JSON | 快速阅读 |
| Web 开发 | 选择性学习 |
| Spring 开发 | 必须掌握 |
| Spring Boot 开发 | 必须掌握 |
| Spring Cloud 开发 | 暂缓 |

## 九、推荐技术栈

| 类型 | 技术 |
|---|---|
| Java 版本 | JDK 21 LTS |
| 开发工具 | IntelliJ IDEA |
| AI 工具 | Codex、Cursor |
| 构建工具 | Maven |
| 后端框架 | Spring Boot 3.x |
| 数据库 | MySQL 8 |
| 持久层 | MyBatis-Plus |
| 缓存 | Redis |
| 登录鉴权 | Spring Security、JWT |
| 接口测试 | Apifox |
| 接口文档 | Knife4j |
| 单元测试 | JUnit |
| 前端框架 | Vue 3、TypeScript |
| 部署 | Docker |

以上为默认学习技术栈。如果公司现有项目采用其他版本或技术方案，优先遵循公司实际项目。

## 实战方向

采用 Spring Boot 单体架构开发简化版语音社交服务端 `social-server`，链路为 Vue 3 → Spring Boot → MySQL / Redis。优先完成用户管理、登录鉴权、聊天室管理，其他模块根据进度安排。

本次初始化仅创建文档和目录，不安装环境、不修改系统配置、不提前实现业务代码。

## 经典面试题

学习过程中同步准备少量高频经典题，例如 equals/hashCode、HashMap、Spring DI 与事务、MySQL 索引、缓存和接口性能排查。仅在当前知识点恰好对应经典题时自然穿插，不固定题量、时长或口述验收。参考范围见 `ROADMAP.md` 的“经典面试题学习规范”。

## 已生成的代码与教材

| 主题 | 教材 | 运行入口 |
|---|---|---|
| 类、构造方法与封装 | [Day 3](docs/01-java-basics/day-03-oop-basics.md) | examples/day-03/UserBasicsDemo.java |
| 接口、多态与构造方法注入 | [Day 4](docs/01-java-basics/day-04-interfaces-and-polymorphism.md) | examples/day-04/NotificationDemo.java |
| 集合与对象相等性 | [Day 5](docs/01-java-basics/day-05-collections-and-equality.md) | examples/day-05/CollectionsDemo.java、UserEqualityDemo.java |

对应练习放在 exercises/day-03 至 day-05，留给学习者自行完成。

Day 5 泛型补充：[讲义](docs/01-java-basics/day-05-generics.md)，运行入口 `examples/day-05/GenericResponseDemo.java`。


## Day 1～7 巩固示例导航

复习讲义：[Day 1～7 巩固](docs/01-java-basics/review-day-01-to-07.md)。下面的文件各有 main，可在 IDEA 中单独运行。

| 主题 | 代码 |
|---|---|
| 接口与多态 | [InterfaceReviewDemo](examples/day-04/InterfaceReviewDemo.java) |
| 构造方法注入 | [InjectionReviewDemo](examples/day-04/InjectionReviewDemo.java) |
| Lambda 与 Stream | [StreamReviewDemo](examples/day-06/StreamReviewDemo.java) |
| 不用 Lambda 与使用 Lambda 对比 | [PredicateComparisonDemo](examples/day-06/PredicateComparisonDemo.java) |
| Optional 与缺失处理 | [OptionalReviewDemo](examples/day-06/OptionalReviewDemo.java) |
| 异常流程 | [ExceptionReviewDemo](examples/day-07/ExceptionReviewDemo.java) |
| 注解与反射 | [MetadataReviewDemo](examples/day-07/MetadataReviewDemo.java) |
| 受检异常与资源关闭 | [ResourceReviewDemo](examples/day-07/ResourceReviewDemo.java) |

## Day 8 Maven

[教材](docs/02-spring-boot/day-08-maven.md)；[示例 POM](examples/day-08/maven-demo/pom.xml)。本机运行：在示例目录执行 `./mvn-local.sh package`，再运行 `java -jar target/maven-demo-1.0.0-SNAPSHOT.jar`。


## Day 9 Spring Boot

[教材](docs/02-spring-boot/day-09-spring-boot.md) · [示例 POM](examples/day-09/boot-demo/pom.xml) · [练习](exercises/day-09/README.md)。使用 JDK 21，在 IDEA 运行 BootDemoApplication.main，访问 http://127.0.0.1:8090/api/ping。


## Day 10 HTTP 接口

[教材](docs/02-spring-boot/day-10-rest-api.md) · [示例 POM](examples/day-10/rest-demo/pom.xml) · [练习](exercises/day-10/README.md)。运行 RestDemoApplication，访问 http://127.0.0.1:8093/api/users/1001。


## Day 11 分层架构

[教材](docs/02-spring-boot/day-11-layered-architecture.md) · [示例 POM](examples/day-11/layered-demo/pom.xml) · [练习](exercises/day-11/README.md)。启动 LayeredDemoApplication，默认监听本机 8095。


## Day 12 Spring 容器

[教材](docs/02-spring-boot/day-12-spring-container.md) · [示例 POM](examples/day-12/bean-demo/pom.xml) · [练习](exercises/day-12/README.md)。运行 BeanDemoApplication，在控制台观察容器获取的 Bean，本例不启动 HTTP 服务。


## 后端能力提升与视频导航

[视频导航与阶段安排](docs/backend-learning-guide.md)。沿用已有学习材料，通过数据库业务、项目排错和技术复习完善后端开发能力。


## Day 13 接口规范

[Day 13 源码导航](examples/day-13/README.md) · 代码保存在 Day 11 的 layered-demo 中持续迭代。

[教材](docs/02-spring-boot/day-13-api-conventions.md) · [练习](exercises/day-13/README.md)。继续迭代 examples/day-11/layered-demo，运行 LayeredDemoApplication，默认本机端口 8095。


## Day 14 用户接口综合练习

[Day 14 源码导航](examples/day-14/README.md) · 代码保存在 Day 11 的 layered-demo 中持续迭代。

[教材](docs/02-spring-boot/day-14-users-crud.md) · [练习](exercises/day-14/README.md)。沿用 layered-demo，运行 LayeredDemoApplication，提供 PUT 修改昵称和 DELETE 删除，串起用户 CRUD。


## Day 15 MySQL 基础

[教材](docs/03-database/day-15-mysql-basics.md) · [SQL 示例](examples/day-15/README.md) · [练习](exercises/day-15/README.md)。先认识用户表、主键与查询，已在DBeaver创建学习库和users表，查询两条示例记录成功，现有Java接口仍用内存数据。


## Day 16 SQL 进阶

[教材](docs/03-database/day-16-sql-queries.md) · [SQL示例](examples/day-16/README.md) · [练习](exercises/day-16/README.md)。当前先学习排序分页，继续使用DBeaver学习库。
