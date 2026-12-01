# Day 1 练习：你的 Java 学习名片

## 前置条件

先完成 Day 1 教材中的 JDK 验证，并成功运行 HelloWorld 示例。

## 任务一：亲手创建程序

在本目录自己创建 `LearningProfile.java`，使用同名 public class 和标准 main 入口。输出三行：

1. 你的昵称。
2. 原有技术栈，例如 JavaScript / TypeScript / Vue。
3. 一句话学习目标。

只使用今天学到的 println 即可，不要求变量、对象或用户输入。参考示例结构，自己输入练习代码。

在仓库根目录执行（先自己创建文件）：

```bash
mkdir -p exercises/day-01/out
javac -encoding UTF-8 -d exercises/day-01/out exercises/day-01/LearningProfile.java
java -cp exercises/day-01/out LearningProfile
```

## 任务二：验证编译与运行是两步

修改第三行学习目标，先不重新编译，直接运行已有 class，观察输出；再重新编译并运行。记录两次结果及原因。

## 任务三：定位一个错误

临时修改 public class 的类名，使它与文件名不同，再尝试编译，读懂第一条错误后修复。不要为了实验改动已有可用示例。

## 任务四：经典题口述

不看笔记，用 1～2 分钟说明 JDK、JRE、JVM 的区别和 Java 跨平台的条件；回答“JDK 21 默认编译的 class 能用 Java 8 运行吗，为什么”。

## 提交 Review

完成后发送“检查我的 Day 1 练习”，并提供：

- 练习文件（保存在本目录即可）。
- java -version、javac -version 的结果和程序运行输出。
- 对“修改源码后为什么要重新编译”的解释。
- 经典题的简短口述文字版。

今天没有要求提交或推送 Git，也不以 AI 能运行示例代替你完成练习。
