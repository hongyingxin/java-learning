# Day 5 回顾：读懂 Java 声明语法

## 学习目标

在进入 Day 6 前，回顾 Day 2～5 使用的语法；先能区分类型和名字，找到参数、返回值和调用关系，不继续叠加新知识。不要求背诵。

## 知识点优先级

- 必须掌握：变量、字段、普通方法、构造方法、调用与赋值的阅读方式。
- 理解即可：public/private、static/final 各自修饰谁，类型参数的作用范围。
- 后续学习：复杂通配符、类型擦除细节，待基础声明读顺后继续 Day 5，再进入 Day 6。

## 核心概念与前端对照

Java 把类型写在名字前面，TS 通常写在冒号后面。

| 场景 | TypeScript | Java |
|---|---|---|
| 局部变量 | let nickname: string = "hong" | String nickname = "hong"; |
| 对象变量 | const user: User = new User(...) | User user = new User(...); |
| 字段 | private nickname: string | private String nickname; |
| 返回字符串的方法 | getNickname(): string | String getNickname() |
| 无返回值的方法 | rename(name: string): void | void rename(String name) |
| 构造方法 | constructor(name: string) | User(String name) |

TS 的 const 与 Java 的 final 只能作重新赋值约束的近似对照；没有 final 的 Java 局部变量可以重新赋值。TS readonly 字段与 Java final 的执行和检查机制不完全相同。

## Java 语法：逐行阅读

### 变量与创建对象

```java
User user = new User(1001L, "hong");
```

左边 User 是要求的类型，user 是变量名；右边 new 创建 User 对象，参数传给构造方法。1001L 是 long 数值字面量；L 不是变量名的一部分。

### 字段

```java
private final long id;
private String nickname;
```

private 限制外部访问；long / String 是类型；id / nickname 是字段名。final 限制字段只能赋值一次，不冻结整个对象。没有等号时，这里只声明字段；构造方法会进行赋值。

### 构造方法

```java
public User(long id, String nickname) {
    this.id = id;
    this.nickname = nickname;
}
```

public 是访问权限，User 与类同名，没有返回类型。形参也按“类型 名字”声明。this.nickname 是当前对象的字段，右边 nickname 是当前调用传入的参数。方法体里的 this 无需像某些 JS 回调那样额外 bind。

### 普通方法

```java
public String getNickname() {
    return this.nickname;
}
```

public 是权限，String 是返回类型，getNickname 是方法名，() 表示没有参数。return 把字段值返回调用处；它不会自动打印。

```java
String nickname = user.getNickname();
```

调用右边的方法，再把返回值赋给左边的局部变量。

```java
public void rename(String nickname) {
    this.nickname = nickname;
}
```

void 表示不返回值，但方法依然可以修改对象。调用 user.rename("小明")，不是给它再写一遍声明语法。

### 类与泛型方法（前面的语法读顺后再回顾）

```java
class ApiResponse<T> { ... }
public static <R> ApiResponse<R> success(R data) { ... }
```

第一行声明类及其类型参数。第二行依次是权限、static、方法自己的类型参数声明、返回类型、方法名、形参列表。R 可以换名，所有对应引用要一起换；这里 R 与类的 T 相互独立。

## 可运行代码示例

完整文件位于 examples/day-05/SyntaxReviewDemo.java，可在 IDEA 中运行 main。为避免示例散落成多个文件，把 User 放在演示类内部，并用 static 声明为静态嵌套类；先只阅读 User 内部与 main 的调用，不将这种组织方式当作业务结构。

```bash
mkdir -p examples/day-05/out
javac -encoding UTF-8 -d examples/day-05/out examples/day-05/SyntaxReviewDemo.java
java -cp examples/day-05/out SyntaxReviewDemo
```

预期输出 hong 和 小明，各一行。这个示例只展示语法，不包含昵称校验等完整业务约束。

## 实际项目应用场景

阅读 DTO、Entity、Service 时先找声明类型，再看字段、构造方法和方法返回值，不必一开始读懂整份文件。

## 常见错误与注意事项

- 类名 User 和变量名 user 是不同的标识符，大小写有区别。
- 构造方法没有返回类型；void User(...) 是普通方法。
- getNickname 是普通方法名，不是 Java 关键字；可以起其他名字，getter 命名是惯例。
- 类型参数 T/R 也是自定义名字，不是固定关键字。
- private/public 管访问权限，static 管是否属于类，final 管是否可重新赋值，分别理解。

## 实战练习

不新增业务代码。阅读示例时先标出：类型名、变量名、构造方法和普通方法。任选不理解的一行提出问题，再按实际卡点拆解，不强制固定题量。

## 学习验收

能把当前遇到的声明读成中文：变量是什么类型、方法接收什么、返回什么、调用后是否修改对象。尚有疑惑就继续本节，不推进 Day 6。

## 本章总结

先区分声明与使用，再区分类型与名字；用熟悉的 TS 对照语法位置，无需同时处理泛型、继承和框架。

## 参考资料

- https://dev.java/learn/classes-objects/
- https://liaoxuefeng.com/books/java/oop/index.html


## 补充：访问权限、返回值与调用

public class User 控制顶层类是否公开，public User(...) 控制构造方法访问，public String getNickname() 控制方法访问。类本身不可访问时，公开成员也不能让其他包绕过类的限制。构造方法省略访问修饰符表示包级访问，不是 public；后续示例明确写出权限，省略时说明原因。顶层 public User 类应放在 User.java 文件。

```java
public String getNickname() {
    return this.nickname;
}

public void rename(String nickname) {
    this.nickname = nickname;
}
```

String 是返回类型，getNickname 是方法名，空括号表示没有参数。return 将值交给调用处，不等于打印；调用处可以接收、传递或忽略返回值。

```java
String name = user.getNickname();
System.out.println(name);
user.rename("小明");
```

void 表示不返回值，rename 通过修改对象字段产生效果。不能写 String result = user.rename("小明")。void 方法可以用 return; 提前结束，但不能 return 一个值。非 void 方法每条能正常结束的执行路径都需要返回相应类型的值。

对照 TS，getNickname(): string 的返回类型写在括号后，Java 的 String getNickname() 写在名字前。构造方法 User(...) 不写返回类型，与写了 void 的普通方法不同。

运行 SyntaxReviewDemo.java：先 getNickname 读取 hong，rename 修改字段，再读取小明。已有示例已覆盖此调用链，不额外创建重复示例。
