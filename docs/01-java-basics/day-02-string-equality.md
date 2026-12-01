# Day 2：字符串的相等性（第一节）

## 学习目标

结合昵称比较理解 Java 的引用相等与内容相等，能选择正确且空值安全的字符串比较方式。本节只讲字符串；equals / hashCode 的完整约定在集合章节继续学习。

## 知识点优先级

- 必须掌握：String 的 == 比较引用，equals 比较内容，空引用不能调用方法。
- 理解即可：字符串字面量共享可能让 == 偶然符合内容比较的预期。
- 后续学习：字符串池细节、自定义对象的 equals 重写、hashCode 与哈希集合。

## 核心概念

== 对基本类型比较值，对引用类型判断是否引用同一个对象（也包括两个引用都为 null）。String 是引用类型；String 重写了 equals，使它比较字符内容。不能把 String 的行为直接推广为所有 Java 对象都能通过 equals 比较字段；Object 默认的 equals 仍按对象身份判断。

## 前端知识对照

```typescript
const first = "hong";
const second = "ho" + "ng";
console.log(first === second); // true，JS 原始字符串按值比较
```

Java 的 String 是对象，不能把 JS 原始字符串的 === 直接迁移成 String 的 ==。今天只比较字符串，不展开 JS 的装箱 String 对象。

## Java 语法

```java
String first = "hong";
String second = new String("hong");
System.out.println(first == second);      // false
System.out.println(first.equals(second)); // true
```

new String 在这里故意创建不同对象，让演示结果稳定；日常代码通常直接使用字符串字面量，无需这样创建字符串。

## 可运行代码示例

见 examples/day-02/StringEqualityDemo.java。可在 IDEA 中打开并运行，或在项目根目录执行：

```bash
mkdir -p examples/day-02/out
javac -encoding UTF-8 -d examples/day-02/out examples/day-02/StringEqualityDemo.java
java -cp examples/day-02/out StringEqualityDemo
```

预期依次输出 false、true、false、true。

import java.util.Objects 类似引入工具，但具体类加载和模块机制并不等同 ES import。Objects.equals(a, b) 两者都为 null 时返回 true；只有一者为 null 时返回 false；其余情况调用 a.equals(b)，不会自动实现任意对象的字段深比较。

## 实际项目应用场景

比较请求中的用户状态或昵称与预期值时，使用内容比较。两个参数都可能为空时，可以使用 Objects.equals；一侧为固定非空值时可用 "ACTIVE".equals(status)。业务语义上的必填和权限检查仍需单独校验，不能仅靠两个 null 被判相等来决定操作是否合法。

## 常见错误与注意事项

- String a = "hong"; String b = "hong"; a == b 会得到 true，原因是字面量共享，不能据此推断 == 在比较内容。
- missing.equals(other) 在 missing 为 null 时抛空指针异常。
- 非空字符串调用 equals(null) 返回 false。
- Objects.equals 不是通用深比较工具。

## 实战练习

先判断输出，再解释各次比较的语义，不需要新增打印练习：

```java
String status = null;
System.out.println("ACTIVE".equals(status));
System.out.println(status.equals("ACTIVE"));
```

第一行输出什么？第二行会怎样？

## 学习验收

能解释 String 的 == 与 equals 差别；能识别字面量共享造成的误判；能为空值场景选择合适的内容比较方式。

## 经典面试题：== 和 equals 有什么区别？

考察要点：区分基本类型、对象身份及对象定义的逻辑相等。

口述参考：== 对基本类型比较值，对引用类型比较是否指向同一个对象。equals 是方法，Object 默认实现也比较身份，但子类可以重写它来定义逻辑相等，例如 String 按字符内容比较。字符串内容应使用 equals 或 Objects.equals，并注意调用方能否为 null。自定义类重写 equals 时，还应遵守 equals / hashCode 约定，这部分在集合章节展开。

最小案例：本节 StringEqualityDemo。

常见追问：两个同内容字符串字面量用 == 为什么可能为 true？因为字符串字面量被共享；来自外部输入的同内容字符串不应依赖对象身份，仍用内容比较。

常见误区：把 Java String == 当作 JS 字符串 ===；认为所有类的 equals 都自动比较字段；认为 Objects.equals 能比较所有嵌套字段。

## 本章总结

字符串业务比较关注内容与空值语义；==、equals 与 Objects.equals 各自处理不同层面的问题。

## 参考资料

- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/String.html#equals(java.lang.Object)
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/Objects.html#equals(java.lang.Object,java.lang.Object)
- https://liaoxuefeng.com/books/java/quick-start/basic/var-type/index.html
