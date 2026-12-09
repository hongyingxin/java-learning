# Day 1～7 巩固：先读懂，再修改

## 目标与方式

暂停 Day 8，不增加新知识。每轮只讨论一小段代码，先由学习者预测结果、解释变量和调用，再根据反馈补讲。不是面试题轮询，不要求背诵；不知道可以直接指出具体行。没有实际反馈不记录为已掌握。

## 复习范围

| 范围 | 必须掌握 | 理解即可 |
|---|---|---|
| Day 1 | java / javac、编译产物、IDEA 源码目录 | JDK/JVM 关系 |
| Day 2 | 基本类型与包装类型、null、String.equals | 装箱拆箱的隐式发生位置 |
| Day 3 | 字段、参数、构造方法、this、public/private、static/final | 构造方法重载 |
| Day 4 | 接口与实现、重载/重写、多态、构造方法传依赖 | 抽象类选择 |
| Day 5 | List/Map/Set 选择、泛型类、equals/hashCode 约定 | 泛型方法、extends/super、擦除限制 |
| Day 6 | Lambda 目标接口、filter/map/toList、Optional 缺失处理 | 方法引用、Stream 惰性 |
| Day 7 | throw/throws/catch/finally、受检异常、资源自动关闭 | 注解由谁处理、反射按名称查找与调用 |

源码细节和冷门边界继续暂缓。优先围绕当前代码卡点，不机械按题数推进。

## 第一轮：对象、构造方法与引用

```java
public class ReviewUserDemo {
    public static class User {
        private final long id;
        private String nickname;

        public User(long id, String nickname) {
            this.id = id;
            this.nickname = nickname;
        }

        public void rename(String nickname) {
            this.nickname = nickname;
        }

        public String getNickname() {
            return this.nickname;
        }
    }

    public static void main(String[] args) {
        final User a = new User(1001L, "hong");
        User b = a;
        b.rename("小明");
        System.out.println(a.getNickname());
    }
}
```

先不要运行：

1. 最后一行输出什么，为什么？
2. a 被 final 修饰，为什么仍然能修改昵称？
3. User b = a 是否调用了构造方法、创建了第二个用户对象？

此处 public static class User 用于把示例放在单个文件中；这一轮不要求重新学习嵌套类。可把完整代码复制到个人练习目录后编译，不在本讲义提前提供答案。

## 后续轮次（根据第一轮反馈展开）

- 类型与集合：用已有 StringEqualityDemo、CollectionsDemo、UserEqualityDemo，对比字符串内容比较、按值删除、键类型和去重规则。
- 接口与泛型：用 NotificationDemo 和 GenericResponseDemo，指出接口类型、实际对象、构造参数、返回类型与类型参数。
- 数据处理：用 StreamFilterDemo、StreamMapDemo、OptionalDemo，修改筛选条件与缺失处理，说明结果类型。
- 错误与元数据：用 Day 7 示例解释异常路径、资源关闭，以及 Action 注解读取与方法执行的区别。

这些是复习方向，不是一轮全部出题。每轮反馈后再选下一段，练习答案由学习者先尝试。

## 回顾记录

对象引用第一轮已讨论，学习者正确判断重新赋值 b 不影响 a。相等性和集合继续巩固，不以讲解代替实际验收；Day 8 尚未开始。


## 泛型回顾：容器装什么类型

```java
ApiResponse<String> response = new ApiResponse<>(0, "hong");
String nickname = response.getData();

ApiResponse<List<String>> listResponse =
        new ApiResponse<>(0, List.of("hong", "小明"));
List<String> names = listResponse.getData();
```

同一个 ApiResponse<T> 类，T 分别为 String 与 List<String>；getData 的返回类型跟随 T，不需要强制转换。User 场景同理：ApiResponse<User> 读取 User，ApiResponse<List<User>> 读取 List<User>。这是类型约束，不会自动创建、复制或校验业务数据。

复用可运行示例 examples/day-05/GenericResponseDemo.java，不重复生成实现。先辨认响应本身的类型和 data 的类型，再判断接收返回值的声明。不强制重新拆解所有链式 API。


## 接口与多态回顾（完整版本）

完整运行文件：examples/day-04/InterfaceReviewDemo.java。

```java
public class InterfaceReviewDemo {
    public interface NotificationService {
        void send(String message);
    }

    public static class PushService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("推送：" + message);
        }
    }

    public static class SmsService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("短信：" + message);
        }
    }

    public static void main(String[] args) {
        NotificationService service = new PushService();
        service.send("欢迎加入");

        service = new SmsService();
        service.send("欢迎加入");
    }
}

```

接口约定 send(String)；PushService 与 SmsService 用 implements 声明实现并提供公开方法。变量 service 的声明类型是接口，实际对象分别为推送与短信实现；执行相应实际对象的 send。重新赋值只改变变量引用，不修改原对象。外层类和静态嵌套类型用于单文件运行，不依赖其他示例的类。

运行输出：推送：欢迎加入；短信：欢迎加入（各一行）。暂不叠加构造注入、泛型与框架，只巩固声明类型与实际对象的区别。


## 接口作为构造参数：手动组装依赖

完整示例 examples/day-04/InjectionReviewDemo.java：

```java
public class InjectionReviewDemo {
    public interface NotificationService {
        void send(String message);
    }

    public static class PushService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("推送：" + message);
        }
    }

    public static class SmsService implements NotificationService {
        @Override
        public void send(String message) {
            System.out.println("短信：" + message);
        }
    }

    public static class UserService {
        private final NotificationService notification;

        public UserService(NotificationService notification) {
            this.notification = notification;
        }

        public void register(String nickname) {
            notification.send("欢迎加入，" + nickname);
        }
    }

    public static void main(String[] args) {
        UserService pushUsers = new UserService(new PushService());
        pushUsers.register("hong");

        UserService smsUsers = new UserService(new SmsService());
        smsUsers.register("小明");
    }
}

```

UserService 接收 NotificationService 参数，保存其引用，register 调用该对象的 send。传 PushService 或 SmsService 都满足类型约束，不会创建“接口本身的实例”，也不会自动创建额外通知对象。此处 register 仅模拟注册后通知，没有实际持久化或发送外部消息。

构造方法注入并非 Spring 专有能力；现在由 main 手动创建并传入对象，框架后续可以负责组装。final 限制 notification 字段再次赋值，不冻结通知对象。

补充上节疑问：普通具体实现类若未实现接口抽象方法，且没有继承现成实现，会编译失败；抽象类可以暂不实现，但最终的具体子类需履约。接口 default 方法属于另一个允许提供默认实现的情况，后续遇到再讲。


## Lambda 与 Stream 巩固（完整代码）

运行文件 examples/day-06/StreamReviewDemo.java：

```java
import java.util.List;
import java.util.function.Predicate;

public class StreamReviewDemo {
    public static void main(String[] args) {
        List<String> names = List.of("hong", "", "小明", "   ");

        Predicate<String> isValid = name -> !name.isBlank();

        List<String> labels = names.stream()
                .filter(isValid)
                .map(name -> "用户：" + name)
                .toList();

        System.out.println(labels);
        System.out.println("原列表数量：" + names.size());
    }
}

```

Predicate<String> 是判断接口类型，isValid 是变量，Lambda 提供 test 方法行为；filter 对元素应用判断，true 保留。map 将保留的昵称转成显示标签。toList 执行并收集为不可修改的列表，原列表未改变。

本例没有 null（List.of 也不接受 null），因此无需在 isBlank 前判空。处理真实可能为空的数据时需另行考虑。整体仍是同步顺序处理，没有创建异步任务。

预期输出：[用户：hong, 用户：小明]；原列表数量：4。按用户偏好正常阅读链式 API，只有具体卡点再展开，不固定逐步拆变量。


## Predicate：显式实现类与 Lambda 对比

完整运行文件 examples/day-06/PredicateComparisonDemo.java：

```java
import java.util.List;
import java.util.function.Predicate;

public class PredicateComparisonDemo {
    // 不使用 Lambda：显式声明实现类。
    public static class NicknameValidator implements Predicate<String> {
        @Override
        public boolean test(String name) {
            return !name.isBlank();
        }
    }

    public static void main(String[] args) {
        List<String> names = List.of("hong", "", "小明", "   ");

        Predicate<String> classRule = new NicknameValidator();
        List<String> classResult = names.stream()
                .filter(classRule)
                .toList();

        Predicate<String> lambdaRule = name -> !name.isBlank();
        List<String> lambdaResult = names.stream()
                .filter(lambdaRule)
                .toList();

        System.out.println("实现类判断 hong：" + classRule.test("hong"));
        System.out.println("Lambda 判断 hong：" + lambdaRule.test("hong"));
        System.out.println("实现类筛选：" + classResult);
        System.out.println("Lambda 筛选：" + lambdaResult);
    }
}

```

NicknameValidator 实现 Predicate<String> 的 test(String) 方法。Lambda 根据同一目标接口提供相同判断行为，不需要另外声明这个实现类。两种变量都可调用 test，也都能传给 filter；filter 不要求一定使用 Lambda。

这是行为与写法的对比，并非说编译器一定把 Lambda 编译成这个具名类。当前例子没有 null，只处理普通昵称与空白字符串。


## Optional 与异常选择回顾（完整代码）

运行文件 examples/day-06/OptionalReviewDemo.java：

```java
import java.util.Map;
import java.util.Optional;

public class OptionalReviewDemo {
    private static final Map<Long, String> NICKNAMES =
            Map.of(1001L, "hong", 1002L, "小明");

    public static Optional<String> findNickname(long userId) {
        String nickname = NICKNAMES.get(userId);
        return Optional.ofNullable(nickname);
    }

    public static void main(String[] args) {
        String found = findNickname(1001L).orElse("未知用户");
        String missing = findNickname(9999L).orElse("未知用户");
        System.out.println("找到：" + found);
        System.out.println("找不到：" + missing);

        try {
            String required = findNickname(9999L)
                    .orElseThrow(() -> new IllegalArgumentException("用户不存在"));
            System.out.println("继续操作：" + required);
        } catch (IllegalArgumentException exception) {
            System.out.println("操作失败：" + exception.getMessage());
        }
    }
}

```

Map.get 查到 String 或返回 null；ofNullable 将其转为有值或空的 Optional；orElse 返回最终 String。展示场景可按约定提供未知用户文案，必须存在的用户则可用 orElseThrow 阻止继续操作。它不是自动鉴权或自动映射 HTTP 错误码。

orElseThrow 接收延迟创建异常的行为，空时执行 Lambda 并抛出异常；main 的 catch 仅为演示捕获并输出错误，未伪装为成功。示例重复使用同一 Map，不依赖其他文件。

前一轮已澄清：String.isBlank 是普通字符串方法，不依赖 Predicate；Stream.filter 的参数类型要求判断接口，Lambda 可内联。找接口先看调用 API 的方法签名，不要求先背接口表。


## 异常流程回顾（完整代码）

运行文件 examples/day-07/ExceptionReviewDemo.java：

```java
public class ExceptionReviewDemo {
    public static void rename(String nickname) {
        if (nickname == null || nickname.isBlank()) {
            throw new IllegalArgumentException("昵称不能为空");
        }
        System.out.println("修改昵称为：" + nickname);
    }

    public static void main(String[] args) {
        String nickname = args.length > 0 ? args[0] : "   ";
        try {
            System.out.println("开始修改");
            rename(nickname);
            System.out.println("修改成功");
        } catch (IllegalArgumentException exception) {
            System.out.println("修改失败：" + exception.getMessage());
        } finally {
            System.out.println("本次处理结束");
        }
        System.out.println("执行后续任务");
    }
}

```

默认昵称是空白，rename 抛 IllegalArgumentException，跳过方法内后续语句和调用处的“修改成功”，转到匹配 catch，随后 finally，再执行后续任务。传入命令行参数 hong 则走成功路径，不进 catch，但仍执行 finally。

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/ExceptionReviewDemo.java
java -cp examples/day-07/out ExceptionReviewDemo
java -cp examples/day-07/out ExceptionReviewDemo hong
```

IllegalArgumentException 属于 RuntimeException 的子类，不强制声明 throws。throw 执行抛出；throws 在方法声明中表达可传播异常，并非执行抛出。finally 负责收尾而非判断成功，未捕获异常仍会继续向外传播；不要在 finally 中 return。

main 中的参数选择仅方便本地分别验证成功与失败，不访问外部服务，也不保存用户资料。


## 注解与反射回顾（完整代码）

文件 examples/day-07/MetadataReviewDemo.java：

```java
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;
import java.lang.reflect.Method;

public class MetadataReviewDemo {
    @Retention(RetentionPolicy.RUNTIME)
    @Target(ElementType.METHOD)
    public @interface Action {
        String value();
    }

    public static class UserService {
        @Action("修改昵称")
        public void rename() {
            System.out.println("业务方法执行了");
        }
    }

    public static void main(String[] args) throws ReflectiveOperationException {
        UserService service = new UserService();
        Method method = UserService.class.getMethod("rename");
        Action action = method.getAnnotation(Action.class);

        if (action != null) {
            System.out.println("读取到标签：" + action.value());
        }
        System.out.println("现在才调用业务方法");
        method.invoke(service);
    }
}

```

Action 是自己声明的注解类型；RUNTIME 允许运行时读取，METHOD 限定方法位置。UserService.class 是类型信息，不会创建业务实例；getMethod 返回描述 rename 的 Method 对象，getAnnotation 返回方法上的 Action 注解，没标记则为 null。

读标记只得到“修改昵称”文字；method.invoke(service) 才执行方法。删除标记但保留 invoke，业务仍执行。注解的效果需要读取与处理代码配合，本例不启动 HTTP 服务，也不包含完整改昵称业务。

main 用 throws 传播演示反射的受检异常，这不是实际抛出语句，也不表示任何一次调用必然失败。项目根目录可编译后运行：

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/MetadataReviewDemo.java
java -cp examples/day-07/out MetadataReviewDemo
```

不要求记忆所有反射 API，先读懂“对象、类信息、方法信息、注解值、执行”各自的职责。


## 受检异常与资源关闭（完整代码）

文件 examples/day-07/ResourceReviewDemo.java：

```java
import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

public class ResourceReviewDemo {
    public static String readFirstLine(Path path) throws IOException {
        try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            return reader.readLine();
        }
    }

    public static void main(String[] args) {
        Path path = Path.of(args.length > 0 ? args[0] : "README.md");
        try {
            String line = readFirstLine(path);
            System.out.println("第一行：" + line);
        } catch (IOException exception) {
            System.out.println("读取失败：" + exception.getClass().getSimpleName());
        }
    }
}

```

readFirstLine 的 throws IOException 声明读取、打开或关闭时的受检异常可以向调用方传播，不等于这里主动抛一次异常。main 使用 catch 处理。try(...) 管理成功初始化的读取器，正常 return 或异常离开时自动关闭，关闭后才返回结果或继续传播；自动关闭不等于捕获异常。

readLine 返回 String，没有更多行时返回 null，空文件不等于读取失败。默认读取项目根目录 README.md，也可传路径作为运行参数。示例仅演示读取与关闭，不修改文件。

```bash
javac -encoding UTF-8 -d examples/day-07/out examples/day-07/ResourceReviewDemo.java
java -cp examples/day-07/out ResourceReviewDemo README.md
java -cp examples/day-07/out ResourceReviewDemo examples/day-07/ResourceReviewDemo.java/missing
```

第一种成功，第二种错误路径验证 catch 分支。执行顺序和代码含义读懂即可，不强制额外面试口述。
