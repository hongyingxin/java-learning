# Day 1 补充：从 TypeScript 的空值走到 Java 的拆箱

## 学习目标

跳过通用编程入门，用用户 ID 可为空的场景理解 Java 的基本类型、包装类型与自动拆箱。本节提前体验 Day 2 的一个重点，不代表 Day 2 已完成。

## 知识点优先级

- 必须掌握：int 不能保存 null，Integer 可以为 null，拆箱前处理空值。
- 理解即可：基本类型与对应包装类、自动装箱和拆箱。
- 后续学习：包装类缓存、内存布局、泛型限制的详细原因。

## 核心概念

int 是基本类型；Integer 是对应的包装类，是引用类型。Java 还有 long / Long、boolean / Boolean 等对应关系。可为空的对象字段不等于必填字段，需要通过业务校验表达必填约束。

## 前端知识对照

启用 strictNullChecks 的 TypeScript 中可以写：

```typescript
const userId: number | null = null;
// const requiredUserId: number = userId; // 类型检查阻止赋值
```

Java 标准类型系统没有以同样的联合类型语法区分可空和非空 Integer。普通 javac 可以允许将 Integer 赋给 int；如果实际值是 null，运行时就会报错。IDE 或额外空值检查工具可能提前提示，不能把提示能力当成普通 Java 编译器总会保证的行为。

## Java 语法

```java
int count = 0;           // 基本类型，不能为 null
Integer userId = null;  // 包装类型，可以为 null
Integer boxed = 42;     // 自动装箱
int unboxed = boxed;    // 自动拆箱，效果类似调用 boxed.intValue()
```

不要从 int / Integer 推导出“所有数值都用 Integer”：选择取决于空值语义、集合和业务模型。真实数据库用户主键也常使用 Long；这里用 Integer 缩小示例范围。

## 可运行代码示例

见 examples/day-01/NullableUserIdDemo.java，在 IDEA 中打开并运行。

示例故意捕获一次空指针异常来展示拆箱行为；这是教学演示。业务代码应先校验或处理缺失值，不把捕获 NullPointerException 当成日常空值分支。

预期输出：

```text
访客数：0
用户 ID：null
自动拆箱失败：null 不能转换为 int
未登录：应先处理缺失的用户 ID
```

## 实际项目应用场景

请求体、数据库结果可能出现缺失用户 ID。读到 Integer 后直接赋给 int、参与算术或与基本数值比较，都可能发生自动拆箱。缺失身份不能随意填成 0，应按接口约定拒绝请求或进入匿名流程。

## 常见错误与注意事项

- int userId = null 无法编译。
- Integer userId = null; int id = userId; 通常可以编译，运行时失败。
- userId == 0 在 userId 为 null 时也可能因为拆箱失败。
- userId == null 是引用与 null 的比较，不会触发拆箱。
- 局部变量使用前必须赋值；不要把对象字段的默认值规则套用到局部变量。

## 实战练习

暂不增加打印练习。先判断下面程序的行为，并说明失败发生在哪一步：

```java
Integer onlineCount = null;
if (onlineCount == 0) {
    System.out.println("无人在线");
}
```

再描述业务上 onlineCount 缺失与确实为 0 是否应当视为同一个状态。先回答，再一起审查处理方式。

## 学习验收

能说明为什么 Integer 为 null 可以编译，而把它赋给 int 可能在运行时报错；能指出算术或比较中的隐式拆箱。

## 经典面试题

本节不新增面试题数量；Day 1 仍以 JDK / JRE / JVM 和跨平台原理为主。包装类型与空值知识留到 Day 2 结合代码复习。

## 本章总结

Java 的类型看起来更严格，但 Integer 的 null 风险仍可能留到运行时。读业务代码时关注隐式拆箱和缺失值的业务含义。

## 参考资料

- https://dev.java/learn/numbers-strings/boxing/
- https://docs.oracle.com/javase/specs/jls/se21/html/jls-5.html#jls-5.1.8
