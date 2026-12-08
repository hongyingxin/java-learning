# Day 6：Optional 表达可能不存在的查询结果

## 学习目标

能识别 Optional<T> 返回类型，理解 ofNullable 与 orElse，明确它与 TS 联合类型的差别。先不一次铺开全部 API。

## 知识点优先级

- 必须掌握：Optional<T> 是对象，可包含一个非 null 值或为空；方法返回 Optional 时不返回 null；使用前明确缺失值语义。
- 理解即可：ofNullable、of、empty、orElse；不盲目 get。
- 后续学习：Optional.map、orElseGet、orElseThrow，后续小节再讲。

## 核心概念与前端知识对照

TS 可通过 string | undefined 表达可能没有昵称，使用 nickname ?? "未知用户" 提供默认值。

Java 的 Optional<String> 是实际存在的包装对象，不是联合类型、不是可选链 ?.，也不是可选参数语法；其中的 String 可能存在，也可能没有。

## Java 语法

```java
public static Optional<String> findNickname(long userId) {
    return Optional.ofNullable(NICKNAMES.get(userId));
}
```

返回类型为 Optional<String>，方法名 findNickname，参数 long userId。Map.get 查不到时返回 null，ofNullable 将其转换为 Optional.empty()；非 null 时包装该字符串。

```java
String nickname = findNickname(9999L).orElse("未知用户");
```

orElse 返回内部值；没有值时返回给定默认值，返回类型这里是 String。缺失默认值的业务含义必须合适：展示名称可以兜底，但鉴权时不能把缺失用户当成默认用户。

## 可运行代码示例

文件 examples/day-06/OptionalDemo.java。IDEA 中运行 main，或在项目根目录执行：

```bash
javac -encoding UTF-8 -d examples/day-06/out examples/day-06/OptionalDemo.java
java -cp examples/day-06/out OptionalDemo
```

预期输出：

```text
找到用户：hong
未找到：未知用户
```

## 实际项目应用场景

查询方法显式表达“结果可能不存在”。常用作返回类型，不要求将每个字段或参数都改成 Optional；真实接口 DTO、实体应遵循项目约定。

## 常见错误与注意事项

- Optional.of(null) 会抛 NullPointerException；值可能为空时用 ofNullable。
- 空 Optional 上 get() 会抛 NoSuchElementException；不是用容器就自动避免错误。
- 不写 Optional<String> result = null，否则调用它的方法仍会空指针。
- orElse 的参数会先求值；本节使用字符串字面量，涉及耗时创建逻辑时后续学习 orElseGet。
- Optional.empty 不是包含空字符串；Optional.of("") 仍然有值。

## 实战练习

先运行已有示例，分别指出 findNickname 和 orElse 的返回类型。练习修改示例副本中的查询 ID，观察默认值何时出现；不新增完整查询模块。

## 学习验收

理解 Optional<String> 不能直接赋给 String，以及 orElse 怎样得到最终 String。按实际问题判断理解，不强制口述。

## 本章总结

Optional 把“结果可能缺失”写进返回类型，但调用者仍需决定缺失时的业务行为。

## 参考资料

- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Optional.html


## 第二节：Optional.map

```java
String name = findNickname(1001L)
        .map(value -> value.toUpperCase(Locale.ROOT))
        .orElse("未知用户");
```

需要 import java.util.Locale；Locale.ROOT 避免大小写转换依赖本机默认语言设置。有值时 map 执行转换并返回新的 Optional；空时不执行 Lambda，继续返回空 Optional，最后由 orElse 提供默认值。类型依次为 Optional<String> → Optional<String> → String。

与 Stream.map 对照：前者处理零或一个值，后者转换流中的元素。Optional.map 的转换结果如果是 null，会变为空 Optional；不要假设 Stream.map 会同样过滤 null。

示例 OptionalDemo 已补充找到与缺失两种情况。TS 可近似对照 findNickname(id)?.toUpperCase() ?? "未知用户"，但 Optional 是真实对象，不是语法糖。先理解值流转，不提前引入更多 API。


## 第三节：orElse 与 orElseGet 的执行时机

```java
found.orElse(createDefaultName());
found.orElseGet(() -> createDefaultName());
```

orElse 接收默认值；按 Java 方法参数求值规则，createDefaultName() 在进入 orElse 前就执行，即使 found 有值也会执行。orElseGet 接收生成默认值的行为（Supplier），仅当 Optional 为空才调用它。

`() -> createDefaultName()` 是无参数 Lambda，不是立即调用；括号表示不接收参数，箭头后是被调用时执行的行为。它是同步的延迟执行，不自动创建线程或 Promise。

固定字符串默认值可以直接 orElse("未知用户")；生成默认值涉及数据库查询、计算或其他副作用时，按需使用 orElseGet。示例日志仅展示执行时机，未访问任何外部服务。

Map.of 补充：返回不可修改的 Map 对象，不是 List；private/static/final 分别控制访问、是否属于类和字段重赋值。Map.of 的不可修改性并非来自 final。


## 第四节：orElseThrow——缺失时终止当前流程

```java
String nickname = findNickname(9999L)
        .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
```

有值时返回 String；空时执行 Lambda 创建异常对象，由 orElseThrow 抛出。若抛出异常，赋值不会完成，当前方法后面的正常代码不会继续执行，直到匹配的 catch 处理或异常继续向调用方传播。参数是延迟创建异常的行为，不是先创建的默认值。

对照 TS，行为类似先查询，再 if (nickname === undefined) throw new Error("用户不存在")。Java 这里使用 IllegalArgumentException 仅为本地演示；真实服务通常定义业务异常，再映射到合适的 HTTP 状态，不能认为它自动产生 404。

OptionalDemo 同时验证有值和空值；main 里的 try/catch 只为让演示展示错误后正常结束，不建议业务代码捕获后伪装成功。异常的类型、throw/throws 和处理边界留到 Day 7。

常用选择：orElse 提供现成默认值，orElseGet 仅空时生成默认值，orElseThrow 在缺失不允许继续时抛异常。不是所有查询缺失都要报错，取决于展示兜底还是操作所必需的数据。

Day 6 的 Lambda、Stream 常用转换及 Optional 基础已讲解覆盖；个人练习尚待实际验证，不自动标记掌握。
