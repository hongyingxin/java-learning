# Day 3：面向对象基础

## 学习目标

复习聊天已讲内容，通过现有语音社交场景理解 Java 与 TypeScript 的差异。日程编号代表主题，不代表已经完成验收。

## 知识点优先级

必须掌握下列核心规则及调用行为；理解即可：示例中嵌套 static class 用于让单文件可运行，实际项目通常拆成多个文件；源码和性能细节后续按需学习。

## 核心概念、前端对照与 Java 语法

- `User user = new User(...)`：左边是变量类型，右边创建实际对象，对照 TS 的 `const user: User = new User(...)`。
- 构造方法与类同名，不写返回类型；`void User(...)` 是普通方法，不是构造方法。
- JDK 21 中 `this(...)` 调用同类构造方法，必须是构造方法体的第一条语句。
- `private` 限制访问，修改通过方法表达业务规则；getter / setter 不会自动保证数据有效。
- `static` 属于类；`final` 只能赋值一次，对象本身仍可能可变，近似 JS 的 const 引用行为。
- Java 只有值传递：传对象时复制引用值，修改对象可见，给参数重新赋值不会改变调用方引用。
- Java 不依赖对象形状判断类型兼容，不同类即使字段相同也不能直接赋值。

## 可运行代码示例

打开 `examples/day-03/UserBasicsDemo.java`，在 IDEA 中运行 main。每个示例自包含，不依赖前一天的类。完整代码保存在该文件中。

终端在项目根目录执行：

```bash
mkdir -p examples/day-03/out
javac -encoding UTF-8 -d examples/day-03/out examples/day-03/*.java
java -cp examples/day-03/out UserBasicsDemo
```

## 实际项目应用场景

用户资料建模、注册后通知，以及聊天室成员维护。示例只在本地打印，不调用外部服务或数据库。

## 常见错误与注意事项

不要把 JS/TS 的结构类型、数组方法和对象相等行为直接照搬到 Java。先明确声明类型、实际对象类型及集合操作的比较规则。嵌套类仅用于演示组织，不是业务分层建议。

## 实战练习

给 User 增加一个非空的自我介绍字段和更新方法，自己决定长度限制。说明该字段是否需要 final；不要仅生成 getter/setter。

任务同时记录在 `exercises/day-03/README.md`；没有提供练习答案。

## 学习验收

能读懂 User 声明与构造方法，解释 replace 为什么不改变外部变量；能说明 static 与 final 各自限制什么。 以实际理解和代码审查为准，不强制面试口述。

## 本章总结

运行时观察结果，回到代码解释行为；示例通过仅说明示例可运行，不说明学习者已掌握。

## 参考资料

- https://liaoxuefeng.com/books/java/oop/index.html
- https://dev.java/learn/classes-objects/
