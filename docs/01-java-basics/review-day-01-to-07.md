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

第一轮待回答；Day 8 尚未开始。后续理解和薄弱点记录到 PROGRESS.md。
