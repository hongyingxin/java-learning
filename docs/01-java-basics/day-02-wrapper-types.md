# Day 2 补充：包装类型

## 学习目标

理解包装类型为何存在，识别装箱、拆箱和数值比较中的常见问题，并能选择 int 或 Integer。

## 知识点优先级

- 必须掌握：基本类型与包装类型、null、自动装箱与拆箱、泛型集合、数值比较。
- 理解即可：Integer 缓存、parseInt 与 valueOf、包装对象不可变。
- 后续学习：缓存实现细节、大量装箱的性能影响。

## 核心概念

包装类把基本类型的值表示为对象，使它能参与要求引用类型的 API，例如泛型集合。Integer 是 int 对应的包装类；Integer 变量保存对象引用，也能保存 null。

| 基本类型 | 包装类 |
|---|---|
| byte | Byte |
| short | Short |
| int | Integer |
| long | Long |
| float | Float |
| double | Double |
| char | Character |
| boolean | Boolean |

String 本身是引用类型，不属于这八种基本类型的包装类。

## 前端知识对照

JavaScript 有 number 和 Number 对象，但日常 TypeScript 业务代码通常使用 number。Java 的泛型集合则确实需要 Integer 等引用类型。

表达业务含义时，Integer 可近似对照 TS 的 number | null；这只是在帮助理解可空语义，Integer 实际是类，不是联合类型。普通 javac 不会像启用 strictNullChecks 的 TS 一样阻止所有可空值参与运算。

## Java 语法

```java
int count = 10;
Integer boxed = count;       // 装箱，等效于 Integer.valueOf(count)
int restored = boxed;       // 拆箱，等效于 boxed.intValue()
Integer unknown = null;
// int invalid = null;       // 编译错误
// int crash = unknown;      // 可以编译，运行时 NullPointerException
```

装箱不保证每次新建对象，可能复用缓存。包装对象不可变；boxed++ 涉及拆箱、计算、装箱并重新赋值，不是修改原对象内部的数值。

## 可运行代码示例

打开 examples/day-02/WrapperTypesDemo.java，在 IDEA 中运行；也可在仓库根目录运行：

```sh
java examples/day-02/WrapperTypesDemo.java
```

示例覆盖装拆箱、List<Integer>、空值处理、字符串解析及相等性比较。

## 实际项目应用场景

- 本地计算且一定存在的在线人数可以用 int。
- 数据库允许 NULL 的年龄、请求中可缺失的数值可以用 Integer。
- 泛型集合使用 List<Integer>，不能使用 List<int>。
- 对象字段 int 默认是 0，Integer 默认是 null；局部变量必须先赋值再使用。

例如修改用户年龄的请求使用 Integer，可以在普通请求绑定后识别“没有年龄值”和“年龄为 0”。缺失字段与显式 JSON null 是否要进一步区分，需要额外的请求建模；单个 Integer 不足以区分二者。

## 常见错误与注意事项

```java
Integer count = null;
// count + 1、count > 0、count == 0 都会拆箱，导致空指针异常
boolean missing = count == null; // 不拆箱
boolean empty = count != null && count == 0; // 短路保护
```

两个 Integer 使用 == 比较引用；Integer 与 int 使用 == 比较时会拆箱。比较包装对象的数值，优先使用 Objects.equals(a, b)，它能处理 null。a.equals(b) 要求 a 非 null。Objects.equals(Integer.valueOf(1), Long.valueOf(1)) 为 false，不会自动统一不同包装类型。

Integer.valueOf 保证缓存 -128～127，可能缓存更大范围。缓存使部分 == 比较碰巧为 true，所以不能根据数值大小选择比较方式。

Integer.parseInt("123") 返回 int；Integer.valueOf("123") 返回 Integer。非法整数文本会抛出 NumberFormatException；它们不具备 JS parseInt("123abc") 那种部分解析行为。

## 实战练习

某聊天室接口返回 Integer onlineCount，其中 null 表示尚未统计。请自行编写分支，区分尚未统计、无人在线、有人在线，并思考能否直接将 null 默认成 0。不要求重复打印语法练习。

## 学习验收

能解释 List<Integer> 为什么使用包装类型；能找出 onlineCount == 0 的空值风险；能区分两个 Integer 与 Integer/int 使用 == 的行为。不把阅读本节记为已通过验收。

## 本章总结

基本类型适合直接计算；包装类型使数值能作为对象使用，并表达 null。读业务代码时重点检查隐式拆箱与相等性比较。

## 参考资料

- [廖雪峰：包装类型](https://liaoxuefeng.com/books/java/oop/core/wrapper/index.html)
- [Java 官方：自动装箱与拆箱](https://dev.java/learn/numbers-strings/boxing/)
- [Integer 官方 API](https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Integer.html)
