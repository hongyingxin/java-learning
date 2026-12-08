# Day 7：反射基础——运行时读取类与方法

## 学习目标

理解 Class 对象、Method 对象与实际业务对象的区别，知道反射可根据方法名在运行时查找和调用方法。当前理解概念即可，不深入私有访问、性能或框架源码。

## 知识点优先级

- 理解即可：getClass、Class<?>、getMethod、Method.invoke 以及运行时查找失败的风险。
- 必须遵循：常规业务优先直接调用，不能因为学到反射就到处动态调用。
- 后续学习：运行时注解读取在下一小节继续；复杂泛型反射、访问控制细节暂缓。

## 核心概念与前端知识对照

JS 可通过对象属性名访问方法，如 user["getNickname"]()。Java 普通调用通常编译期检查方法存在，反射则允许运行时以字符串查找类成员。两者仅在动态选择方法上有相似点，机制并不完全等同。

## Java 语法

```java
User user = new User();
Class<?> type = user.getClass();
Method method = type.getMethod("getNickname");
Object result = method.invoke(user);
```

user 是业务对象；getClass() 是继承自 Object 的方法，返回表示实际运行时类的 Class 对象；Class 也是 Java 的类，Class<?> 先理解成某种具体类型的类信息对象。Method 对象描述一个方法，不是该方法的返回值。

getMethod 查询公开方法，包括继承的公开方法；此例未传参数类型，查找无参 getNickname。invoke(user) 在指定对象上执行该方法，返回值在这里以 Object 接收；知道实际类型时可检查或转换，反射不会替调用者保证业务语义。

## 可运行代码示例

examples/day-07/ReflectionDemo.java，示例完整 main 用 throws 声明受检异常以集中演示。生产代码应在适当边界处理错误。

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/ReflectionDemo.java
java -cp examples/day-07/out ReflectionDemo
```

输出依次为类名 User、方法名 getNickname、返回值 hong、直接调用 hong。

## 实际项目应用场景

框架在编写时并不知道所有业务类的方法，运行时可读取类信息完成通用处理，如对象映射或注解发现。Spring 相关功能还涉及扫描、代理、缓存等机制，不能把整个框架等同于反射。

## 常见错误与注意事项

- getMethod("getNicknam") 拼错不会被普通编译器当成不存在的方法调用来拒绝，但执行查找时会抛 NoSuchMethodException。
- invoke 执行业务方法时，方法内部异常通常包装为 InvocationTargetException，排查应关注原始原因；当前不展开处理细节。
- 本例只访问 public 成员，不绕过私有访问控制。
- 正常业务 user.getNickname() 更清晰，有编译期检查；不将简单调用改成反射。

## 实战练习

在个人副本中故意拼错方法名，观察查找阶段报错，再修复。不要求自己实现扫描器或框架。

## 学习验收

能说明“方法信息”和“调用结果”不同，解释为什么直接调用能编译检查，而字符串方法名可能运行时才失败。

## 本章总结

反射让程序运行时查看类型信息并按信息操作对象，主要用于通用工具与框架；能读懂即可。

## 参考资料

- https://dev.java/learn/reflection/
- https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/lang/Class.html


## 串联：读取运行时注解

学习目标：看清标记、读取器、执行行为三者的关系。自定义注解语法理解即可，不要求独立实现框架。

```java
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface Action {
    String value();
}
```

@interface 声明注解类型，不是普通 class，也不是 TS 装饰器函数。String value() 声明一个 String 类型的注解元素，使用时写 @Action("修改昵称")，这是 @Action(value = "修改昵称") 的简写，不是在执行普通方法。Retention 指定保留到运行时，Target 限制只能放在方法上；它们也是注解，属于描述注解类型的元注解。

```java
Method method = UserService.class.getMethod("rename");
Action action = method.getAnnotation(Action.class);
if (action != null) {
    System.out.println(action.value());
}
method.invoke(service);
```

UserService.class 和 Action.class 是类字面量，获得对应类型的 Class 对象，不创建 UserService 实例。getAnnotation(Action.class) 返回该注解类型的实例，未标记时返回 null。action.value() 读取配置值。读取标记本身不会调用 rename；invoke 是另外明确执行的步骤。

@Retention(RUNTIME) 是运行时通过这种反射读取的前提；此前的 @Override 是编译器用的标记，不是所有注解都能运行时读取。

完整代码 examples/day-07/RuntimeAnnotationDemo.java，IDEA 中运行 main，或终端：

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/RuntimeAnnotationDemo.java
java -cp examples/day-07/out RuntimeAnnotationDemo
```

输出：发现操作标记：修改昵称；读取标记后，显式调用业务方法：；业务方法执行了；query 有标记：false（各一行）。

此例仅作机制演示，Action 不是 Spring 内置注解，也不会创建路由、日志或权限。框架通常还要发现组件、处理生命周期、注册映射等，不能只加一个注解就自动获得功能。

练习可在个人副本中去掉 rename 上的 @Action，观察信息分支变化；保留显式 invoke 时业务方法仍会执行。不要求记住元注解枚举或编写处理器。

至此 Day 7 计划中的异常、注解与反射基础讲解已覆盖；学习者练习尚未验收，不因示例可运行而自动标记全部完成。接下来按路线可进入 Day 8 Maven。
