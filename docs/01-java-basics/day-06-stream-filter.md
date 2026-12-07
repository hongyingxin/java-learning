# Day 6：Predicate 与 Stream.filter

## 学习目标

把已讲 Lambda 用在列表筛选，能读懂 stream → filter → toList 调用链。先不讲 map、reduce、并行流和复杂泛型签名。

## 知识点优先级

- 必须掌握：Predicate.test 返回 boolean；filter 保留判断为 true 的元素；原列表不因筛选被改变。
- 理解即可：Stream 是处理序列的管道，不是列表本身；中间操作具有惰性，由终止操作驱动处理。
- 后续学习：map、方法引用、Optional，后续小节逐步学习。

## 核心概念与前端知识对照

```javascript
const isValid = nickname => nickname != null && nickname.trim().length > 0;
const validNames = nicknames.filter(isValid);
```

Java 的 String.isBlank 检查空串或全由 Java 认定为空白的字符组成的字符串；与 JS trim 的 Unicode 边界规则不保证完全一致，此处对照普通空格场景。

## Java 语法

```java
Predicate<String> isValid =
        nickname -> nickname != null && !nickname.isBlank();
boolean valid = isValid.test("hong");
```

Predicate 是 java.util.function 中的接口，不是类；它的抽象方法 test 接收 T 并返回 boolean。Lambda 为它提供判断行为。Java 调用 isValid.test(...)，不能像 JS 一样直接写 isValid(...)。

```java
List<String> validNames = nicknames.stream()
        .filter(isValid)
        .toList();
```

- stream() 从列表创建顺序 Stream。
- filter(...) 配置筛选规则，判断 true 的元素保留；此处使用 Predicate<String>。
- toList() 是终止操作，驱动处理并收集成列表；JDK 21 返回的这个列表不可修改。

也可将 Lambda 直接写进 filter：

```java
.filter(nickname -> nickname != null && !nickname.isBlank())
```

## 可运行代码示例

examples/day-06/StreamFilterDemo.java。预期：

```text
判断 hong：true
判断空白：false
有效昵称：[hong, 小明]
原列表数量：5
```

在 IDEA 中运行 main，或在仓库根目录执行：

```bash
javac -encoding UTF-8 -d examples/day-06/out examples/day-06/StreamFilterDemo.java
java -cp examples/day-06/out StreamFilterDemo
```

示例使用 Arrays.asList，以容纳 null；List.of 不接受 null。Arrays.asList 返回固定大小列表，本节仅遍历，不做增删。

## 实际项目应用场景

筛选已有内存列表中的有效昵称、在线成员等。这里仅做基本字符串检查，不等于完整业务昵称校验；数据库大数据过滤通常交给 SQL。

## 常见错误与注意事项

- Predicate 变量必须调用 test，Comparator 则调用 compare，Lambda 的调用方式由目标接口决定。
- Stream.filter 不是 List 上的 filter 方法；不要省略 stream()。
- 只有 filter 而没有终止操作时，不会开始遍历执行判断。
- 原列表未被筛选操作修改，但输出列表的元素仍是原来的对象引用，并非深拷贝。
- Stream.toList 的结果不能直接 add；需要可修改列表时后续再介绍收集方式。

## 实战练习

运行后，将 isValid 变量改为 filter 中的内联 Lambda，比较输出是否一致；不要新增一整套业务模块。

## 学习验收

能说明每一步返回的是 Stream 还是 List，解释 true 的元素为何被保留；按实际问题继续讲，不强制口述验收。

## 本章总结

Lambda 提供行为，Predicate 约定判断方法，Stream.filter 使用该判断筛选元素，toList 执行并收集结果。

## 参考资料

- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/function/Predicate.html
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Stream.html
