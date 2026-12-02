# Day 5：泛型——从使用到定义

## 学习目标

理解 T 是类型参数，能够阅读和定义 ApiResponse<T>，将同一种响应结构用于不同业务数据。本节先讲泛型类；泛型方法和通配符下一步继续，不因此标记 Day 5 完成。

## 知识点优先级

- 必须掌握：类型参数声明、类型实参、T 字段与返回值、嵌套泛型。
- 理解即可：右侧 <> 的类型推断；示例使用静态嵌套类便于单文件运行。
- 后续学习：泛型方法、通配符、类型擦除的基本限制，按 Day 5 后续逐项补齐。

## 核心概念

T 是可由 String、User、List<User> 等引用类型替换的类型参数名。它不是变量或特定业务类型，也不是 any；同一类型参数在对象的字段、参数和返回值间建立约束。T 是命名惯例，可以换成其他有意义的名字。

## 前端知识对照

```typescript
class ApiResponse<T> {
  constructor(public code: number, public data: T) {}
}
const response = new ApiResponse<string>(0, "hong");
```

Java 使用相同的类型参数思路，但字段和构造方法需分别声明，泛型类型参数不能使用 int 等基本类型，要使用 Integer 等包装类。

## Java 语法

```java
class ApiResponse<T> {
    private final int code;
    private final T data;

    ApiResponse(int code, T data) {
        this.code = code;
        this.data = data;
    }

    public T getData() {
        return data;
    }
}
```

ApiResponse<T> 声明类型参数；ApiResponse<String> 使用具体类型。此时构造方法的 data 参数及 getData 的返回类型都按 String 检查。构造方法本身仍叫 ApiResponse，不写 ApiResponse<T>(...)。

## 可运行代码示例

文件：examples/day-05/GenericResponseDemo.java。在 IDEA 中运行 main，或在仓库根目录执行：

```bash
mkdir -p examples/day-05/out
javac -encoding UTF-8 -d examples/day-05/out examples/day-05/GenericResponseDemo.java
java -cp examples/day-05/out GenericResponseDemo
```

预期输出：

```text
昵称：hong
状态码：0
成员数：2
```

示例中的 ApiResponse<List<String>> 表示 data 是字符串列表，而非字符串。List.of 创建的列表不可修改，本节只读取，不通过它演示增删。响应类暂只是普通 Java 对象，尚未处理 HTTP 或 JSON。

## 实际项目应用场景

统一接口响应的外层结构相同，data 可以是用户对象、用户列表或分页结果。code=0 是本例约定，不是 Java 或 HTTP 标准；具体采用什么响应格式要遵循实际项目。

## 常见错误与注意事项

- ApiResponse<int> 不成立，使用 ApiResponse<Integer>。
- 不要省略类型写成原始类型 ApiResponse，否则削弱类型检查。
- ApiResponse<String> 不能装任意类型；getData 返回 String，不能直接赋给 Integer。
- final T data 仅限制字段重新赋值，不保证 data 指向的集合或对象不可变。
- ApiResponse<List<String>> 是一个响应对象，其中 data 是列表；List<ApiResponse<String>> 则是多个响应对象组成的列表。

## 实战练习

复用示例思路，自己定义 ApiResponse<Integer> 表达聊天室人数，并在代码里把 getData 的结果赋给 Integer。再故意改成 String 接收，观察编译器提示后修复。无需实现接口服务或完整项目。任务同步在 exercises/day-05/README.md，不提供完成代码。

## 学习验收

能解释 T、String 类型实参与 getData 返回值之间的关系；能区分上述两种嵌套泛型。不要求固定口述面试题。

## 本章总结

泛型让一份类定义适用于不同类型的数据，同时保留类型检查。List<String> 是使用泛型，ApiResponse<T> 是自己定义泛型类。

## 参考资料

- https://dev.java/learn/generics/
- https://liaoxuefeng.com/books/java/generics/index.html
