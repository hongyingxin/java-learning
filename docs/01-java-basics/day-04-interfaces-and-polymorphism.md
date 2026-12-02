# Day 4：接口、继承与依赖注入

## 学习目标

复习聊天已讲内容，通过现有语音社交场景理解 Java 与 TypeScript 的差异。日程编号代表主题，不代表已经完成验收。

## 知识点优先级

必须掌握下列核心规则及调用行为；理解即可：示例中嵌套 static class 用于让单文件可运行，实际项目通常拆成多个文件；源码和性能细节后续按需学习。

## 核心概念、前端对照与 Java 语法

- `extends` 继承类，`implements` 明确实现接口；不像 TS 仅有相同结构也能兼容。
- 一个类只能直接继承一个类，可以实现多个接口。
- 子类用 `super(...)` 初始化父类；不写时通常隐式调用 super()，父类无此构造方法则编译失败。
- 重载：同名、参数列表不同；重写：子类提供继承的实例方法的新实现，`@Override` 帮助编译器检查。
- 编译时看声明类型能调用什么；被重写的实例方法在运行时由实际对象类型决定实现。
- 接口约定能力；抽象类可以复用字段和实现，但不能直接实例化。
- 接口示例中的 send 隐含 public，实现不能降低访问权限。
- 构造方法注入是把所需对象传进来；NotificationDemo 演示同一 UserService 使用两种通知实现，不依赖 Spring。

## 可运行代码示例

打开 `examples/day-04/NotificationDemo.java`，在 IDEA 中运行 main。每个示例自包含，不依赖前一天的类。完整代码保存在该文件中。

终端在项目根目录执行：

```bash
mkdir -p examples/day-04/out
javac -encoding UTF-8 -d examples/day-04/out examples/day-04/*.java
java -cp examples/day-04/out NotificationDemo
```

## 实际项目应用场景

用户资料建模、注册后通知，以及聊天室成员维护。示例只在本地打印，不调用外部服务或数据库。

## 常见错误与注意事项

不要把 JS/TS 的结构类型、数组方法和对象相等行为直接照搬到 Java。先明确声明类型、实际对象类型及集合操作的比较规则。嵌套类仅用于演示组织，不是业务分层建议。

## 实战练习

自己实现 SmsNotification，输出模拟短信，不发送真实消息；不改 UserService 的注册逻辑，用构造方法替换依赖。

任务同时记录在 `exercises/day-04/README.md`；没有提供练习答案。

## 学习验收

能解释接口类型变量为何引用实现类；指出实例方法调用链，能替换实现而不改注册逻辑。 以实际理解和代码审查为准，不强制面试口述。

## 本章总结

运行时观察结果，回到代码解释行为；示例通过仅说明示例可运行，不说明学习者已掌握。

## 参考资料

- https://liaoxuefeng.com/books/java/oop/index.html
- https://dev.java/learn/classes-objects/
