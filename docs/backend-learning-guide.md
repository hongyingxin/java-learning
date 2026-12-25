# Java 后端能力提升与视频导航

## 目标与现状

下一阶段重点是建立完整的 Java 后端业务开发能力，并补足常用技术的原理理解与表达能力。原有 30 天学习路线继续作为知识索引，按实际理解情况调整推进节奏，沿用每天 2～3 小时的投入安排。

当前能阅读常见 GET/POST 和基本分层代码，部分 Java 对象与注入机制需要结合例子理解。数据库、持久化业务、Redis 与部署链路尚未完成。生成示例和表示能读懂均不代表独立实现或验收通过。

目标是具备一个能解释、修改和排错的 Java 后端项目，同时补足常用技术基础。学习过程中逐步做到独立解释关键代码、完成常见需求修改，将已有前端工程经验与后端业务链路连接起来。

## 视频如何选与如何看

视频属于辅助教材，与廖雪峰和仓库练习配合使用，不要求完整观看每套课程。进入新的 Day 时，继续提供廖雪峰对应章节，能核对时再给视频具体分集。课程分集中的 Day 编号属于视频自身安排，不等于本仓库的 Day。

| 内容 | 视频入口 | 当前建议 |
|---|---|---|
| Java 基础补缺 | [尚硅谷宋红康 Java 基础，B站搜索](https://search.bilibili.com/all?keyword=%E5%B0%9A%E7%A1%85%E8%B0%B7%20%E5%AE%8B%E7%BA%A2%E5%BA%B7%20Java%20%E5%9F%BA%E7%A1%80) | 选择性补类与构造方法、集合、泛型、异常，再补线程基础，跳过已熟悉的通用编程部分 |
| JavaWeb 主线 | [黑马程序员 JavaWeb 全流程](https://www.bilibili.com/video/BV1m84y1w7Tb/) | 主线看后端章节，前端 HTML/CSS/JS/Vue 可跳过 |
| MySQL 补充 | [黑马 MySQL，B站搜索](https://search.bilibili.com/all?keyword=%E9%BB%91%E9%A9%AC%E7%A8%8B%E5%BA%8F%E5%91%98%20MySQL%20%E6%95%B0%E6%8D%AE%E5%BA%93%20%E5%85%A5%E9%97%A8) | 主线课 SQL 不足时补索引、事务、执行计划，避免重复看完整入门课程 |
| Redis 补充 | [黑马 Redis 入门实战，B站搜索](https://search.bilibili.com/all?keyword=%E9%BB%91%E9%A9%AC%E7%A8%8B%E5%BA%8F%E5%91%98%20Redis%20%E5%85%A5%E9%97%A8%20%E5%AE%9E%E6%88%98) | 先看常用数据类型、缓存读写、过期与缓存问题，按项目需求选章节 |
| Spring Boot 专项备查 | [尚硅谷 SpringBoot3](https://www.bilibili.com/video/BV1Es4y1q7Bf/) | 当前主线中遇到 Boot 配置、自动配置疑问时查阅，无需同时追完整套 |

两个直接视频链接的标题、发布者和分集已通过 B站公开元数据核对。搜索入口属于选课导航，尚未核对具体搜索结果和课程版本。已核对的是目录信息，未逐集评估讲解质量。仓库保留 JDK 21 与 Spring Boot 3.5.16，视频使用的版本可能不同，遇到依赖或 javax/jakarta 差异时按当前工程调整。

## 现在可以直接看的分集

黑马 JavaWeb 主线有以下分集，可根据当前缺口选择。

- [P75 三层架构](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=75)
- [P76 IoC/DI 引入](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=76)
- [P77 IoC/DI 入门](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=77)
- [P78 IoC 详解](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=78)
- [P79 DI 详解](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=79)
- [P184 Bean 获取](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=184)、[P185 作用域](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=185)、[P186 第三方 Bean](https://www.bilibili.com/video/BV1m84y1w7Tb/?p=186) 可在仍有疑问时补看。

课程目录中的 P81 是 MySQL 安装配置，P116 是 MyBatis 课程介绍，可作为后续学习入口。当前先补理解最有帮助的三层与 DI，随后结合自己的项目接数据库。

## 下一阶段学习安排

以下为安排，未经操作验证不得记为完成。时间不足时优先保留可运行的核心业务链路。

| 阶段 | 主线工作 | 完成证据 |
|---|---|---|
| 基础串联 | 收束 Spring 基础，校验与异常处理，SQL 和 MyBatis 基础 | 能实现用户增删改查，解释 HTTP 到数据库的调用过程 |
| 业务实战 | 在 social-server 实现数据库支持的用户、聊天室及成员关系，逐步加入鉴权 | 有持久化功能、分页与常见失败处理，能通过日志或断点排查问题 |
| 工程完善 | 按项目需要补 Redis，完成运行部署说明，梳理项目与高频知识，练习需求修改与技术表达 | 可从干净环境启动项目，能解释设计、边界和实际排查经历 |
| 综合检验 | 通过需求变更、代码 Review 和技术问答检查薄弱点 | 记录问题与改进结果，调整复习范围 |

数据库接入和完整业务链路是当前缺口，Spring 源码、复杂多实例选择、微服务和分布式事务暂缓。鉴权、Redis 等也以核心项目可运行为前提，不堆组件。

## 高频知识的范围

结合实际编码逐步覆盖以下内容，不提前生成全套题库，也不要求每节固定答题。

- Java · 对象引用、equals/hashCode、集合、泛型、异常、线程安全、线程池与 JVM 基本概念。
- Spring · IoC/DI、Bean、AOP 的用途、事务边界与常见失效原因、请求处理和异常处理。
- MySQL · SQL、索引、执行计划、事务与隔离级别、锁和分页。
- Redis · 常用类型、过期、缓存一致性及穿透、击穿、雪崩。
- 工程与项目 · HTTP、鉴权、日志、断点、配置、部署，以及自己真实实现和排查的问题。

具体深度随项目需求与掌握程度调整，以能解释、能修改、能排错为判断依据。
