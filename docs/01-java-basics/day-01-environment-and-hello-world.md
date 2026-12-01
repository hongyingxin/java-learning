# Day 1：Java 运行链路与第一个程序

## 学习目标

今天完成三件事：讲清 Java 源码如何运行；准备 JDK 21；亲手编译、运行并修改一个 Java 程序。暂不学习 Spring Boot、Maven 或复杂语法。

建议时间：阅读 35 分钟、环境准备 30 分钟、示例和练习 60 分钟、可选知识回顾 10 分钟、总结 15 分钟，共 150 分钟。安装遇到问题先记录，不额外扩展课程。

## 知识点优先级

| 优先级 | 今天的范围 |
|---|---|
| 必须掌握 | java / javac 的用途、源码与字节码、编译运行、文件名与类名 |
| 理解即可 | JDK / JRE / JVM、跨平台原理、main 方法签名、IDE 中的项目 JDK |
| 后续学习 | 类加载细节、JIT、GC 算法、模块化、Maven、Spring Boot |

## 核心概念

典型的 Java 运行过程：

```text
HelloWorld.java（源码）
    ↓ javac 编译
HelloWorld.class（JVM 字节码）
    ↓ java 启动 JVM，加载并执行
终端输出
```

- **JVM**：执行 Java 字节码的虚拟机。不同系统和 CPU 架构需要适配的 JVM 实现。
- **JRE**：Java 运行环境这一概念，包括 JVM 和运行所需的类库等组件。
- **JDK**：Java 开发工具包，包含编译器 javac，以及运行 Java 程序所需的组件和其他开发工具。

今天安装 JDK 就够了，不需要另找一套 JRE。现代 JDK 的发行方式与旧教程可能不同，不要用“JDK 目录里必须有一个 jre 子目录”判断是否安装正确。

## 前端知识对照

| 熟悉的内容 | Java 中的近似对应 | 注意点 |
|---|---|---|
| TypeScript 源码 | Java 源码 | Java 的类型约束也是编译期检查的一部分 |
| tsc 将 TS 转成 JS | javac 将 Java 转成字节码 | JS 与 JVM 字节码是不同的产物 |
| node app.js | java HelloWorld | 此处 java 接收类名，不带 .class 后缀 |
| Node.js 运行环境 | JVM 加运行类库 | 只是帮助理解运行职责，不是原理完全相同 |
| console.log | System.out.println | 后者是 Java 的标准输出调用 |

TS → JS → Node 与 Java → 字节码 → JVM 可以类比。不要把 javac 理解成打包工具，也不要认为 JS 运行时完全没有编译过程。

## 环境准备

### 已检查的本机情况（2026-11-30）

- Mac 架构：arm64，对应下载页的 aarch64 / ARM64。
- `java -version`、`javac -version`、`/usr/libexec/java_home -V` 均未找到可用运行环境。
- 常见系统 JDK 目录为空，常见 IntelliJ IDEA 安装路径未发现应用；这不代表其他位置一定没有 IDE 或 JDK。
- 本次仅检查，尚未安装任何软件或修改系统配置。

### 手动准备 JDK 21

1. 打开 [Eclipse Temurin 下载页](https://adoptium.net/temurin/releases/)。
2. 选择版本 **21 LTS**、系统 **macOS**、架构 **aarch64 / ARM64**、包类型 **JDK**。选择 macOS 安装包并完成安装。
3. 重新打开终端，执行：

```bash
java -version
javac -version
/usr/libexec/java_home -V
```

预期：前两条显示 21.x，第三条能列出 JDK 21。如果版本不对，先把这三条的输出交给导师排查，不要反复安装或照抄网上的全局环境变量修改命令。

### 开发工具

今天可以先用你熟悉的 Cursor 编辑文件，在终端编译运行，不依赖 Java 扩展。IntelliJ IDEA 是后续推荐工具；如已安装，打开本仓库，将 Project SDK 选择为 JDK 21。能在编辑器里写 Java，不代表终端已有 JDK；IDE 运行配置和终端使用的 JDK 也可能不同。

## Java 语法

```java
public class HelloWorld {
    public static void main(String[] args) {
        System.out.println("Hello, Java!");
    }
}
```

今天只需要理解：

- `public class HelloWorld`：声明一个公开类，文件名应为 `HelloWorld.java`。
- `main`：今天采用的标准程序入口；在这个普通类示例中由启动器调用。
- `public`：公开；`static`：可以不创建对象调用；`void`：不返回值。这些概念 Day 3 再展开。
- `String[] args`：启动参数组成的字符串数组，类似 Node 中用户传入的命令行参数；Java 的 args 不包含解释器和脚本路径。
- Java 区分大小写，语句通常以分号结束。

无需今天背完每个修饰符，先能找到入口、修改输出并解释执行过程。

## 可运行代码示例

示例文件：`examples/day-01/HelloWorld.java`，内容与上面的示例一致。

安装并验证 JDK 后，在项目根目录执行：

```bash
mkdir -p examples/day-01/out
javac -encoding UTF-8 -d examples/day-01/out examples/day-01/HelloWorld.java
java -cp examples/day-01/out HelloWorld
```

预期输出：

```text
Hello, Java!
```

`-d` 指定编译产物目录；`-cp` 指定从哪里查找类。此处示例没有 package 声明，因此直接用类名启动。

你会看到 out 目录多出 `HelloWorld.class`。修改 .java 后只执行第三条，会继续运行旧的 .class；需要先重新编译。

JDK 21 也支持 `java examples/day-01/HelloWorld.java` 这样的源码文件启动方式。今天先用分开的编译、运行两步，看清两者的职责。

## 实际项目应用场景

后续 Spring Boot 应用也有 main 入口，Maven 会帮助管理编译和依赖，部署时通常启动 JAR。排查“本地可以运行、服务器不能运行”时，检查 JDK 版本、编译目标版本、依赖和配置是常见起点。今天先建立运行链路，不提前配置这些工具。

## 常见错误与注意事项

| 现象 | 优先检查 |
|---|---|
| Unable to locate a Java Runtime | JDK 是否已安装，当前终端是否能识别 |
| public class 应位于同名文件 | 文件名、类名和大小写是否一致 |
| Could not find or load main class | -cp 是否指向产物目录，类名是否正确 |
| main 方法找不到 | 是否写成标准的 public static void main(String[] args) |
| 修改代码但输出没变 | 是否重新编译了源码 |
| UnsupportedClassVersionError | 运行时可能比编译目标版本旧 |

不执行 `java HelloWorld.class`；两步模式下启动类名是 `HelloWorld`。

## 实战练习

见 `exercises/day-01/README.md`。先亲手编写，再请求 Review；不要让 AI 一次性生成练习答案。

## 学习验收

- [ ] java 和 javac 都能报告 21.x。
- [ ] 可以编译、运行示例，并指出生成的 .class 文件。
- [ ] 独立完成 LearningProfile.java，运行结果符合要求。
- [ ] 修改输出后重新编译，能解释为什么需要这个步骤。
- [ ] 不看笔记，说出源码 → 字节码 → JVM 的链路。
- 面试口述按用户要求跳过，不作为本节验收条件。

## 可选参考：JDK、JRE、JVM 与跨平台（本次跳过）

本段保留作概念参考，按用户要求不安排面试口述。

**考察要点**：区分开发工具、运行环境和虚拟机，理解跨平台依赖的条件。

**口述参考答案**：

JVM 负责执行 Java 字节码，JRE 是包含 JVM 和所需类库等组件的运行环境，JDK 则提供编译器等开发工具以及运行所需的组件。开发 Java 程序通常安装 JDK。javac 把源码编译成遵循 JVM 规范的字节码，各平台适配的 JVM 可以执行这些字节码，因此同一编译产物可以在兼容的运行环境中跨平台运行。但要满足 Java 版本、依赖等条件；如果依赖本地库、特定系统路径或平台能力，也可能无法直接跨平台。

**最小案例**：本章 HelloWorld.java 编译得到的 .class 在具备兼容 JVM 的其他平台上通常可以直接执行，无需重新编译。

**常见追问**：JDK 21 默认编译出的 class，能直接用 Java 8 运行吗？

不能，旧运行时不支持新版默认字节码格式。后续可学习编译目标设置，但降低字节码版本也不能自动解决新 API 或依赖不兼容问题。

**常见误区**：“JVM 本身是同一个跨平台二进制”“安装 JDK 还必须再装独立 JRE”“所有 Java 程序无条件跨平台”。

可按需查阅，不要求口述或答题。

## 本章总结

今天的成果应是一条你亲手执行过的链路：写 .java → javac 编译成 .class → java 启动 JVM 执行。环境和示例已由导师验证，简单打印练习及面试口述按用户要求跳过，记录为跳过而非已掌握。

## 参考资料

- 主教材：[廖雪峰 Java 教程](https://liaoxuefeng.com/books/java/index.html)，今天只读“Java 简介”“Java 程序基础”中与安装开发环境、第一个程序、运行 Java 程序相关的内容，约 30～35 分钟；历史部分快速浏览，不背时间线。
- 官方补充：[dev.java — Getting Started](https://dev.java/learn/getting-started/)。
- 下载：[Eclipse Temurin](https://adoptium.net/temurin/releases/)。
- IDE：[IntelliJ IDEA](https://www.jetbrains.com/idea/)。


## 本机安装后的补充：已安装 21，但终端默认是 17

2026-11-30 验证：Temurin 21.0.13.1 已正确安装；当前工具终端默认命中 Homebrew 的 17.0.16。安装成功与命令默认选中该版本是两件事。

在你自己的终端执行以下命令，仅对当前终端会话生效：

```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export PATH="$JAVA_HOME/bin:$PATH"
java -version
javac -version
```

两条版本命令均应显示 21.0.13.1，再按本章步骤编译运行。新开终端后可能需要再次执行；暂未修改任何启动配置。导师已用此版本验证示例输出 Hello, Java!，学习者仍需自己练习。


### 后续配置结果（2026-11-30）

经用户明确授权，导师已将 ~/.zshrc 中 Java 默认配置切换到 Temurin JDK 21，并备份原配置。新建终端会自动使用 21.0.13.1，无需每次手动执行上述临时切换命令。已在新的 zsh 登录交互会话中验证编译和运行成功。此前已打开的终端请关闭后重新打开。


### IDEA 验证结果（2026-11-30）

IntelliJ IDEA 2026.3.0.1 已安装，学习项目已打开，Project SDK 已确认指向 Temurin JDK 21。在 IDE 内运行 HelloWorld 成功，退出代码为 0。运行配置已经保留，可使用右上角运行或调试按钮。

根据学习者反馈，跳过三行打印名片练习，后续优先通过实际业务理解 Java 与 TypeScript 的差异。
