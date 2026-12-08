# Day 7 第一节：异常的抛出与捕获

## 学习目标

对照 JS try/catch，理解 throw、异常类型、流程中断与传播。本节先讲运行时异常，throws 与受检异常下一节继续，不一次叠加全部规则。

## 知识点优先级

- 必须掌握：throw 抛出异常、匹配类型的 catch 捕获、异常后续正常路径不再执行。
- 理解即可：异常对象包含类型、消息和堆栈；调用者可以处理或继续传播。
- 后续学习：受检异常、throws、finally、资源自动关闭、业务异常边界。

## 核心概念与前端知识对照

JS throw new Error("昵称不能为空") 对照 Java throw new IllegalArgumentException("昵称不能为空")。Java catch 要写异常类型与变量名，如 catch (IllegalArgumentException exception)。它接住该类型及子类型的异常，而非任意错误。

## Java 语法

```java
public static void rename(String nickname) {
    if (nickname == null || nickname.isBlank()) {
        throw new IllegalArgumentException("昵称不能为空");
    }
    System.out.println("修改昵称为：" + nickname);
}
```

new 创建异常对象；throw 把它抛出，仅 new 一个异常不会自动抛出。IllegalArgumentException 是标准库中的运行时异常类，表示传入参数不合适。getMessage() 读取消息。它不自动对应 HTTP 状态码。

## 可运行代码示例

examples/day-07/ExceptionDemo.java 包含完整 main，展示无效昵称被 catch 捕获。源码根已加入本地 IDEA 模块；也可执行：

```bash
mkdir -p examples/day-07/out
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/ExceptionDemo.java
java -cp examples/day-07/out ExceptionDemo
```

输出：

```text
修改失败：昵称不能为空
继续处理后续任务
```

rename 抛异常后，控制流离开 rename，调用者 try 中的“修改成功”被跳过，转到匹配的 catch；catch 正常结束后再执行 try/catch 之后的代码。没有匹配处理时继续向调用方传播，本例 main 也未处理则程序异常结束。

## 实际项目应用场景

校验用户提交的昵称，发生失败时停止正常业务路径。这里只打印提示帮助理解；后续 Web 项目会在合适的统一异常边界转成错误响应，不把失败当成成功，也不应在所有方法里重复 catch。

## 常见错误与注意事项

- 不写空 catch 吞掉异常；需要处理、转换或继续传播，具体按责任边界判断。
- 不习惯性 catch (Exception e) 一把抓，优先明确当前可处理的异常。
- 不把 throw 与 return 混淆：前者抛异常，后者正常返回结果。
- 抛出异常不代表整个应用一定退出，取决于调用栈中是否有人处理。
- 昵称为空检查无需提前使用异常捕获代替判空。

## 实战练习

在个人副本中把调用参数改成有效昵称，先预测输出，再运行；接着在 catch 中加入自己能理解的错误说明。先尝试再 Review，不提供完整练习答案。

## 学习验收

能指出“修改成功”为什么没有打印，以及“继续处理后续任务”为什么可以打印。不强制面试口述。

## 本章总结

throw 停止当前正常路径，异常沿调用关系寻找匹配的 catch；被处理后可以继续后续任务。

## 参考资料

- https://dev.java/learn/exceptions/
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/IllegalArgumentException.html


## 第二节：throw、throws 与受检异常

必须掌握二者区别：throw 在方法体中实际抛出异常；throws 在方法签名中声明异常可能向调用方传播，本身不抛异常。

```java
public static String readConfig(Path path) throws IOException {
    return Files.readString(path);
}
```

Files.readString 可能抛 IOException（如文件不存在或读取失败）。IOException 是受检异常，编译器要求在当前方法捕获，或用 throws 声明继续交给调用方。这里 readConfig 选择传播，main 选择 try/catch。

```java
try {
    String content = readConfig(Path.of("README.md"));
} catch (IOException exception) {
    System.out.println("读取失败");
}
```

运行时异常（RuntimeException 及其子类，例如 IllegalArgumentException、NullPointerException）不要求显式 catch 或声明。Error 及其子类也不受检，一般不作为常规业务恢复对象。其余 Throwable 类型是受检异常，常见业务 API 中为 IOException 等 Exception 子类。受检表示编译器检查异常处理责任，不表示错误在编译时发生。

TS 没有对应的 checked exception 编译规则，不会仅因为一个普通函数可能 throw 就要求所有调用者 catch 或声明 throws。

可运行文件：examples/day-07/CheckedExceptionDemo.java。项目根目录执行：

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/CheckedExceptionDemo.java
java -cp examples/day-07/out CheckedExceptionDemo README.md
java -cp examples/day-07/out CheckedExceptionDemo examples/day-07/CheckedExceptionDemo.java/missing
```

第一条运行读取现有 README；第二条把 Java 文件当作目录访问，展示 IOException 捕获，不修改文件。IDEA 中无参数时默认从工作目录读取 README.md，工作目录不正确会进入读取失败分支。

可选练习：在个人副本中去掉 readConfig 的 throws 声明，观察编译错误后修复；再解释如果只在 main 的签名声明 throws IOException 而不 catch，失败时会如何向外传播。

经典问题“受检异常与非受检异常的区别”可结合本例理解，重点是编译器是否强制处理或声明，不要求额外口述。


## 第三节：异常传播与处理边界

调用链 main → loadConfig → readConfig → Files.readString。两个中间方法通过 throws IOException 声明传播，main 统一 catch。失败时，readConfig 之后的“读取完成”和 main 中“开始使用配置”都跳过。完整示例 ExceptionPropagationDemo.java，可传 README.md 演示成功，传 examples/day-07/ExceptionPropagationDemo.java/missing 演示读取失败；不修改文件。

不是每层都需要 catch。能恢复时选择备用方案，需要业务含义时转换并保留原始原因，Web 边界可统一映射错误响应；无处理职责时继续传播。不随意 return 空字符串掩盖读取失败，不在每层重复打印相同异常。

## 第四节：finally——离开 try/catch 前的收尾

学习目标：理解成功、失败以及 return 时的执行顺序。必须掌握正常控制流下的收尾行为；理解即可资源清理用途；自动关闭资源留下一节。

```java
try {
    // 执行业务
} catch (IllegalArgumentException exception) {
    // 处理匹配异常
} finally {
    // 收尾
}
```

与 JS try/catch/finally 相似。成功时 try → finally；匹配并捕获失败时 try → catch → finally；未捕获的异常也会先执行 finally 再继续传播。try 或 catch 中执行 return 时，也会在实际返回调用者前执行 finally。

可运行文件 examples/day-07/FinallyDemo.java，同时展示成功、失败、return。输出中成功/失败场景都有“结束本次处理”，return 场景先打印 finally 日志，再输出结果。

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/FinallyDemo.java
java -cp examples/day-07/out FinallyDemo
```

常见错误：finally 不代表此前异常一定已处理；finally 后的代码在未捕获异常或 return 路径上不会自动执行。不要在 finally 中 return，它可能覆盖原返回值或吞掉异常；清理代码自身抛异常也可能遮盖原始错误。不要在 finally 打印“业务成功”，因为失败时也执行。

“finally 总会执行”不是无条件保证：进程被强制终止、System.exit 等情况下可能不执行；普通业务流程按正常控制流理解，不依赖它保证进程级可靠性。

实际场景包括释放锁、清理临时状态；关闭支持 AutoCloseable 的文件资源通常优先用下一节的 try-with-resources，不必手写繁琐 finally。本例只打印说明顺序，不假装持有实际资源。

练习：在个人副本中于 try 成功路径添加 return，观察 finally 与方法末尾语句的区别。验收以能解释执行顺序为准，不额外安排口述面试题。


## 第五节：try-with-resources 自动关闭资源

学习目标：能识别 try 后面括号中的资源声明，理解资源生命周期与异常处理是两件事。必须掌握常见读取写法；AutoCloseable 接口理解即可，抑制异常等细节按需学习。

```java
try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
    String firstLine = reader.readLine();
    System.out.println(firstLine);
} catch (IOException exception) {
    System.out.println("读取失败");
}
```

Files.newBufferedReader 返回 BufferedReader 对象，readLine 读取一行（不含换行符），无更多内容时返回 null。try 的括号不是条件判断，而是资源声明；成功初始化的资源会在离开代码块时自动关闭，包括代码块中出现异常或 return 时。关闭发生在后续 catch/finally 之前。若创建资源本身失败，则没有成功创建的该资源可关闭。

BufferedReader 实现 Closeable，后者继承 AutoCloseable。支持 try-with-resources 的资源必须实现 AutoCloseable 或其子接口，不能任意放入普通对象。这类似自动安排 close() 清理，不是垃圾回收；GC 不应被依赖来及时释放文件、连接等外部资源。

完整示例 examples/day-07/ResourceDemo.java 只读文件：

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/ResourceDemo.java
java -cp examples/day-07/out ResourceDemo README.md
java -cp examples/day-07/out ResourceDemo examples/day-07/ResourceDemo.java/missing
```

第一条运行打印 README 第一行；第二条演示读取失败，不修改文件。IDEA 默认工作目录应为项目根目录。reader 在代码块外不可使用；资源变量不能重新赋值。

注意：自动关闭不等于自动处理异常，IOException 仍需 catch 或 throws；不要吞掉失败假装成功。Files.readString 等一次性便捷方法已封装资源管理，本例用于学习持有读取器时如何管理生命周期，不要求把前面的 readString 改写。

练习：在个人副本中改为读取两行，确认读取语句仍在 try 内，不需要手写 reader.close()。本节不扩展成完整文件操作课程。

本章异常基础已覆盖 throw、throws、catch、传播、finally 与自动资源关闭；接下来继续 Day 7 的注解和反射，不提前进入框架。
