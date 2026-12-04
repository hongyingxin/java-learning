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


## 第二节：泛型方法与静态工厂方法

必须掌握：方法可以单独声明类型参数，不必依赖所属类的类型参数。

在 ApiResponse<T> 内增加：

```java
public static <R> ApiResponse<R> success(R data) {
    return new ApiResponse<>(0, data);
}
```

- `<R>` 声明这个方法自己的类型参数。
- `ApiResponse<R>` 是返回类型。
- `R data` 是参数及其类型。
- `static` 允许通过类名调用，无需先创建实例。
- 此处故意用 R 与类的 T 区分；R 只是类型参数名称，也可写成方法自己的 T。

调用：

```java
ApiResponse<String> response = ApiResponse.success("欢迎加入");
```

编译器推断本次 R 为 String，返回 ApiResponse<String>。方法内部仍然调用构造方法创建对象，没有省去对象创建过程，只是集中封装成功响应的约定。

对照 TS：

```typescript
class ApiResponse<T> {
  constructor(private readonly code: number, private readonly data: T) {}

  getData(): T {
    return this.data;
  }

  static success<R>(data: R): ApiResponse<R> {
    return new ApiResponse<R>(0, data);
  }
}
```

Java 的方法类型参数写在返回类型前；TS 的方法类型参数写在方法名后。这两种写法不能直接照搬。

常见错误：在 static 方法中直接使用类的 T，例如 static ApiResponse<T> success(T data)。类的 T 跟实例的参数化类型有关，而静态方法不依赖某个实例，所以需要自己声明类型参数。

普通 getData() 不必重复写 <T>，它使用类声明的 T；public <T> T getData() 则会引入另一个遮蔽类类型参数的 T，不是我们需要的写法。

可运行示例已同步到 GenericResponseDemo.java，新增输出：工厂方法：欢迎加入。练习是将已有响应创建改为 success(...) 并解释类型参数，不需要新增业务项目。通配符留到下一节，Day 5 尚未全部完成。


## 第三节：通配符 extends / super

理解即可，能阅读常见方法签名即可，不展开复杂嵌套。

即使 Admin extends User，也不能把 List<Admin> 赋给 List<User>；否则可经后者添加普通 User，破坏管理员列表的类型约束。Java 泛型通常是不变的。

```java
public static void printUsers(List<? extends User> users) { ... }
public static void addAdmin(List<? super Admin> users) { ... }
```

- `? extends User`：实际类型参数是 User 或其子类，读取可当 User；不能添加普通 User 或 Admin，因为实际子类未知（null 是例外）。这不代表集合不可变，某些删除或清空操作仍可能允许，具体也取决于集合实现。
- `? super Admin`：实际类型参数是 Admin 或其父类型，可接收 List<Admin>、List<User>、List<Object>；可以添加 Admin 及其子类，不能任意添加 User。读取只保证 Object，因为列表里可能原本存有其他对象。
- super 不是声明实际参数为父类，而是约束一个未知的类型参数。它与构造方法中的 super(...) 是不同语法。

完整可运行示例：examples/day-05/WildcardDemo.java。嵌套类仅用于让单文件例子自包含，业务类可以拆文件。

```bash
mkdir -p examples/day-05/out
javac -encoding UTF-8 -d examples/day-05/out examples/day-05/WildcardDemo.java
java -cp examples/day-05/out WildcardDemo
```

本例 printUsers 读取管理员或用户列表，addAdmin 向二者添加管理员。常见记忆方式 PECS：Producer Extends，Consumer Super，站在方法从集合读取或向集合写入的视角理解，不等于绝对只读或只写。

可选练习：在 addAdmin 里尝试添加普通 User，观察编译错误后恢复；解释若实际收到 List<Admin> 会发生什么类型冲突。不要把示例注释中的错误代码保留为可执行代码。

语法回顾补充：类和构造方法的 public 控制不同层面的访问；参数同名时 this.field 与局部参数区分；<> 放类型、() 放实际参数；类的 T 与静态方法自己的 R 独立。回顾讲义见 day-05-syntax-review.md。


## 第四节：类型擦除的常见限制（理解即可）

Java 泛型主要在编译阶段进行类型检查。对于 ArrayList<String> 与 ArrayList<Integer>，运行时的实现类都是 ArrayList，并不是每个类型参数各生成一个类。不能据此推断运行时所有泛型声明信息都完全消失：某些字段、父类型及方法签名仍可通过反射读取。本节不深入反射。

见 examples/day-05/TypeErasureDemo.java，输出两行 true：

```java
names.getClass() == counts.getClass();
```

这不表示两者可以互相赋值，也不影响编译器阻止向 List<String> 添加 Integer。

常见限制：

- 在未知类型参数 T 的普通泛型代码里不能写 new T()；运行时无法仅凭它确定应创建哪个具体类及如何构造。需要创建数据时通常由调用者传入现有对象或另行提供创建方式，后续按需学。
- 对 Object value 不能用 value instanceof List<String> 验证它是字符串列表；可用 instanceof List<?> 检查是否为某种 List，但不保证元素类型，需要按业务规则校验具体元素。
- 不能仅用 List<String> 与 List<Integer> 参数重载同名方法；擦除后都会成为 List 参数，签名冲突。
- 不使用原始类型 List、未经检查的强制转换绕过泛型约束。

与 TS 一样，不要把编译期类型约束当作运行时数据校验。但 Java 的类会存在于运行时，且部分泛型签名信息可保留，两者机制不能完全等同。

本节没有新增练习或面试口述任务。Day 5 计划中的常用集合、自定义泛型类、泛型方法、通配符以及必要限制已覆盖；示例与实际理解仍需区分，不自动把章节标为已完成。
