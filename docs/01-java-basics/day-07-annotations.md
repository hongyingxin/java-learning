# Day 7：注解基础

## 学习目标

认识 @ 开头的注解，区分元数据与实际处理机制，为阅读 Spring 注解做准备。先读懂常见注解，不急着写注解处理框架。

## 知识点优先级

- 必须掌握：注解给代码附加信息，行为依赖编译器、工具或框架的处理；@Override 帮助检查重写。
- 理解即可：@Deprecated、注解参数及与 NestJS 装饰器的近似对应。
- 后续学习：自定义注解、保留策略、反射读取和 Spring 容器机制。

## 核心概念与前端知识对照

Java 注解是附加在类、方法、字段等位置的元数据。对照 NestJS 的 @Controller、@Get 可以帮助理解标记用途，但机制不等同：Java 注解不是一般可执行函数，也不能像某些 TS 装饰器那样直接返回新方法替换原实现。

## Java 语法

```java
@Override
public String getRole() {
    return "管理员";
}
```

@Override 告诉编译器检查此方法确实覆盖或实现父类型的方法。签名错误时编译失败；删掉注解但保留正确重写方法，仍会执行多态。不是注解赋予方法重写能力。

注解也可带参数，例如未来 Spring 的 @GetMapping("/users")，可理解为给方法附加路径信息。它要由 Spring 对受管理组件的扫描和映射逻辑处理，单独加上并直接运行普通 main 不会自动开启 HTTP 服务。

## 可运行代码示例

examples/day-07/AnnotationDemo.java，在 IDEA 中运行 main，输出“管理员”。终端：

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/AnnotationDemo.java
java -cp examples/day-07/out AnnotationDemo
```

嵌套静态类让示例自包含，业务项目通常按文件拆分。

## 实际项目应用场景

- @Override：编译器检查方法重写或接口实现。
- @Deprecated：表达 API 已弃用，使用时通常会收到编译器/IDE 警告，不代表立刻无法运行。
- Spring @GetMapping：框架依据标记建立请求映射，后续学框架时实际运行。

## 常见错误与注意事项

- 看到 @ 不代表自动执行某段业务；先判断谁处理它。
- 注解不是注释，存在语言规则和可供工具读取的信息，但不是每种注解都保留到运行时。
- 删除 @Override 不会禁用多态；拼错方法名并删除注解后可能变成另一方法，失去编译器的意图检查。
- 不擅自用 @SuppressWarnings 隐藏未理解的类型错误或警告。

## 实战练习

在个人副本中把子类 getRole 改成 getRoles，保留 @Override 观察编译错误，再修复。原示例保持可运行，不提供新业务的完整答案。

## 学习验收

能区分重写机制和编译器检查，解释为什么普通方法上的路由注解需要框架参与才有效。不要求固定面试题口述。

## 本章总结

注解附加信息，处理者决定它如何发挥作用。之后反射章节再看运行时怎样读取这些信息。

## 参考资料

- https://dev.java/learn/annotations/
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Override.html
