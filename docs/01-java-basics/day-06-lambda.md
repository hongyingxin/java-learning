# Day 6 第一节：Lambda 与排序回调

## 学习目标

对照 JS 箭头函数，读懂 Lambda 的参数、箭头、返回表达式和目标接口。今天先不展开 Stream 或 Optional。

## 知识点优先级

- 必须掌握：(a, b) -> 表达式，代码块形式及返回值，排序比较结果的含义。
- 理解即可：函数式接口只要求一个抽象方法，Lambda 的类型由上下文决定。
- 后续学习：方法引用、Stream、Optional，在后续小节逐步讲解。

## 核心概念与前端知识对照

```javascript
const scores = [30, 5, 100];
scores.sort((a, b) => a - b);
```

Java 对照：

```java
scores.sort((a, b) -> Integer.compare(a, b));
```

JS 使用 =>，Java 使用 ->。比较结果负数表示 a 排在 b 前，零表示排序上相等，正数表示 a 排在 b 后。对于整数不要习惯性写 a - b，因为大整数相减可能溢出；Integer.compare 避免此问题。

## Java 语法

```java
Comparator<Integer> ascending = (a, b) -> Integer.compare(a, b);
scores.sort(ascending);
```

Comparator<Integer> 是接口类型，ascending 是变量名，右侧是该接口的 Lambda 实现。它要求实现 compare(Integer a, Integer b)，返回 int，所以参数类型可以从上下文推断。

不必先会写匿名类。不是任意接口都能使用 Lambda；其目标需要是只有一个抽象方法的函数式接口（默认、静态方法不计入此数量）。Java 不把 Lambda 直接声明为通用 function 类型。

等价的代码块写法：

```java
Comparator<Integer> ascending = (a, b) -> {
    return Integer.compare(a, b);
};
```

单表达式形式不写 return；有代码块且需要返回值时，应显式 return。Lambda 的整体类型是 Comparator<Integer>，比较方法的返回值类型是 int，不要混淆。

## 可运行代码示例

examples/day-06/LambdaDemo.java，预期输出：

```text
升序：[5, 30, 100]
降序：[100, 30, 5]
```

在 IDEA 中打开运行 main；day-06 已加入本地模块源码根。终端可执行：

```bash
mkdir -p examples/day-06/out
javac -encoding UTF-8 -d examples/day-06/out examples/day-06/LambdaDemo.java
java -cp examples/day-06/out LambdaDemo
```

## 实际项目应用场景

对已加载的聊天室、积分列表做内存排序。真实大数据分页通常由数据库排序分页，不先把全部记录加载到内存。

## 常见错误与注意事项

- Java 箭头是 ->，不是 =>。
- List.sort 原地修改列表，返回 void，不像 JS sort 返回数组本身。
- 示例用 new ArrayList<>(List.of(...)) 创建可修改列表；List.of 返回的列表不可修改，直接排序会报错。
- 示例排序不依赖 Stream，也不是异步回调，不会自动新建线程。

## 实战练习

先运行升降序例子；把表达式 Lambda 换成带大括号及 return 的等价版本。再解释交换 Integer.compare 两个参数为何会反转排序方向。练习不代写。

## 学习验收

能找到参数、返回表达式和目标接口；能区分 List.sort 返回 void 与比较函数返回 int。代码可运行不等于学习者已掌握。

## 本章总结

Lambda 使我们用简短的函数式写法提供接口行为。先读顺排序例子，再进入 Stream。

## 参考资料

- https://dev.java/learn/lambdas/
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Comparator.html
- https://liaoxuefeng.com/books/java/functional/basic/index.html
