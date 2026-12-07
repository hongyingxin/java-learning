# Day 6：Stream.map 转换元素

## 学习目标

区分 filter 的筛选与 map 的转换，读懂处理链中 Stream 元素类型如何变化。

## 知识点优先级

- 必须掌握：filter 保留元素，map 转换元素；中间操作返回 Stream，toList 收集处理结果。
- 理解即可：map 的返回值可以改变流的元素类型；int 在本例中自动装箱为 Integer。
- 后续学习：方法引用、mapToInt、reduce、Optional，后续按节学习。

## 核心概念与前端知识对照

JS 的 names.filter(name => name.trim().length > 0).map(name => name.length)，对应 Java 的 stream().filter(...).map(...).toList()。对照普通空白和示例文本，trim 与 isBlank 的 Unicode 空白规则并非完全相同。

## Java 语法

```java
List<Integer> lengths = names.stream()
        .filter(name -> !name.isBlank())
        .map(name -> name.length())
        .toList();
```

类型变化：List<String> → Stream<String> → Stream<String> → Stream<Integer> → List<Integer>。

filter 接收判断，true 保留原元素；map 接收转换规则，用返回值作为新元素。本例 name.length() 返回 int，作为流元素时装箱为 Integer。String.length() 是方法，数组 length 是属性，List.size() 是方法，不混用。

## 可运行代码示例

文件 examples/day-06/StreamMapDemo.java；IDEA 中运行 main，或终端执行：

```bash
javac -encoding UTF-8 -d examples/day-06/out examples/day-06/StreamMapDemo.java
java -cp examples/day-06/out StreamMapDemo
```

第一行预期：有效昵称长度：[4, 2]。原列表仍保留原有元素。

## 实际项目应用场景

从用户列表提取用户 ID、将业务对象转为展示字段。当前先用字符串长度理解转换，不混入自定义 DTO 或框架。

## 常见错误与注意事项

- filter 的返回值是 boolean，map 的返回值是转换后的元素；map 不负责过滤 false 或 null。
- Stream 的 filter/map 都是惰性的中间操作，toList 才驱动本例处理。
- toList 不表示把原列表再转换一次，而是收集管道处理结果；结果列表不可修改，不是深拷贝。
- 本例 List.of 不包含 null；若来源允许 null，应在调用字符串方法前先判空。
- String.length 计算 UTF-16 代码单元数，不是通用的用户感知字符数；JS 字符串 length 也有这个特点。示例仅使用普通拉丁字母和汉字。
- Stream.map 不会修改原列表的结构；若 Lambda 自己修改元素对象，仍可能产生副作用，本例没有此行为。

## 实战练习

在个人副本中把长度转换改为为每个有效昵称添加“用户：”前缀，自己判断结果列表的类型并运行验证。示例不直接给出练习答案。

## 学习验收

能指出 filter 之后还是字符串，map 之后是整数；理解为什么左侧是 List<Integer>。不强制面试口述。

## 本章总结

filter 决定留下谁，map 决定变成什么，toList 收集结果。

## 参考资料

- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/stream/Stream.html#map(java.util.function.Function)
- https://dev.java/learn/api/streams/

## 方法引用补充

`name -> name.length()` 在该上下文可写为 `String::length`，表示对每个输入字符串调用 length 方法；若还要加 1 等逻辑则保留 Lambda。示例可在个人副本中等价替换验证。
