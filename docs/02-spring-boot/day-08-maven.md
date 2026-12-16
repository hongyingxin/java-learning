# Day 8：Maven 工程化

## 学习目标

理解 pom.xml、Maven 坐标、标准目录及编译打包，不引入 Spring Boot 或数据库。按照完整示例学习，不省略必要定义。

## 知识点优先级

- 必须掌握：pom.xml 的角色、groupId/artifactId/version、标准目录、compile/test/package/clean。
- 理解即可：本地仓库、依赖与插件区别、JAR 与入口、package 与目录对应。
- 后续学习：依赖冲突、复杂插件、多模块及 Spring Boot，后续按 Day 路线展开。

## 核心概念与前端对照

Maven 是构建与依赖管理工具，近似对照 npm/pnpm 加工程构建流程。pom.xml 类似 package.json，但以 XML 表达；没有要求每个 Maven 工程都有自己的 node_modules，下载的依赖和插件通常共用 ~/.m2/repository。mvn package 是生命周期阶段，不是随意定义的 npm script；它依次执行前面的必要阶段。

## 工程语法与完整示例

完整工程在 examples/day-08/maven-demo：

```text
maven-demo/
├── pom.xml
├── mvn-local.sh
└── src/
    ├── main/
    │   ├── java/com/hong/learning/
    │   │   ├── App.java
    │   │   ├── DependencyDemo.java
    │   │   └── NicknameService.java
    │   └── resources/
    └── test/java/com/hong/learning/NicknameServiceTest.java
```

pom.xml 与 App.java 是完整可运行文件；脚本只便于本机调用 IDEA 内置 Maven，不是 Maven 官方 Wrapper，不要求每个 Java 项目都写这个脚本。

pom.xml 三个坐标：groupId 为组织/项目命名空间，artifactId 为构件名称，version 为版本；本例为 com.hong.learning:maven-demo:1.0.0-SNAPSHOT，SNAPSHOT 表示开发版本。groupId 不强制等于 Java package，但通常保持清晰一致的命名习惯。

properties 中 maven.compiler.release=21 指定编译目标，运行需要相容 JDK。build/plugins 配置编译与打包工具，区别于业务 dependencies；第二节和第四节分别介绍业务依赖和测试依赖。

App.java 的 package com.hong.learning 对应源码根 src/main/java 下的 com/hong/learning 目录。公开类名 App 与 App.java 一致；完整类名为 com.hong.learning.App。

## 本机运行与验证

终端未配置独立 mvn，复用 IDEA 自带 Maven，mvn-local.sh 临时选择 JDK 21；未安装软件或更改全局配置。首次执行会下载构建插件，可能受网络影响。

在仓库根目录：

```bash
cd examples/day-08/maven-demo
./mvn-local.sh -version
./mvn-local.sh package
java -jar target/maven-demo-1.0.0-SNAPSHOT.jar
```

package 成功后生成 target/classes 与 JAR，运行打印 Hello, Maven! 及 Java 版本。第四节加入的昵称测试也会在打包前自动执行。

IDEA 可用“打开”选择本目录 pom.xml，以 Maven 项目打开，使用本机 JDK 21 和 bundled Maven。它有独立的标准源码布局，不把本仓库所有代码混进这个工程，也不对 src/main/java 再人为声明包含包名前缀的独立日目录。

## 实际项目应用场景

团队共享同一个 pom.xml，用 Maven 下载依赖、编译、测试及打包；不再逐一手动 javac 每个源文件。Spring Boot 同样会使用这些工程约定。

## 常见错误与注意事项

- compile 编译；test 在编译后执行测试；package 执行此前必要阶段后打包；clean 清理当前工程 target，不删除源码。
- 普通 JAR 不一定可通过 java -jar 启动；本例明确通过 jar 插件设置 Main-Class。
- 本例的普通 JAR 不会自动包含 commons-lang3。运行依赖它的类时还要提供对应的依赖 JAR。
- Maven 插件本身也需要下载，项目无 dependencies 不代表首次构建完全离线。
- Maven 项目编译失败优先看第一个有效错误，注意 JDK 版本、网络和仓库路径。

## 实战练习

先运行工程，再在个人尝试中修改 App 的输出，重新 package 并执行 JAR，验证运行的是新产物。比较只修改源码不重新打包的行为，不提前实现 Spring Boot。

## 学习验收

能找到源码、资源、测试和产物目录；能指出三个坐标，解释依赖与插件的职责。根据实际运行反馈确认，不因导师构建成功就记为学习者完成。

## 第一节小结

Maven 用 pom.xml 与标准目录约定来组织编译、依赖和打包。[跳到本章总结](#本章总结)

## 参考资料

- https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html
- https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html
- https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html


## 第二节：添加第三方依赖

当前完整 pom.xml 已增加 dependencies，声明 org.apache.commons:commons-lang3:3.18.0。这是为了演示而固定的版本，不声称最新。dependency 写在 dependencies 下，dependencies 与 build 同级；依赖是业务代码使用的库，插件负责构建任务。

```xml
<dependencies>
    <dependency>
        <groupId>org.apache.commons</groupId>
        <artifactId>commons-lang3</artifactId>
        <version>3.18.0</version>
    </dependency>
</dependencies>
```

类比 package.json 声明 npm 依赖，但 Maven 坐标包含 groupId/artifactId/version 三部分。声明后在 IDEA Maven 面板重新加载工程，或运行 Maven 构建，它会解析、按需下载并添加到编译/运行类路径。通常从 Maven Central 获取，实际配置也可能指定镜像或私有仓库。缓存默认在 ~/.m2/repository，不在每个项目 node_modules 下。

Java 的 import org.apache.commons.lang3.StringUtils 仅让源文件可用短类名，不负责下载依赖；POM 的坐标也不等于 Java 包路径，二者需查库文档确认。

完整 DependencyDemo.java 位于 src/main/java/com/hong/learning。StringUtils.isBlank 支持 null，返回 true；String.isBlank 对 null 调用会抛空指针。本例用于展示外部类来源，不表示生产项目应为了一个简单判空专门引入库。

在 Maven 项目目录执行：

```bash
./mvn-local.sh package
./mvn-local.sh org.apache.maven.plugins:maven-dependency-plugin:3.8.1:copy-dependencies -DincludeScope=runtime
java -cp 'target/classes:target/dependency/*' com.hong.learning.DependencyDemo
```

macOS/Linux classpath 用冒号分隔，Windows 用分号。copy-dependencies 将依赖复制到 target/dependency，便于演示运行；日常在正确导入的 IDEA Maven 工程中直接运行 main，会由 IDE 配置运行类路径，不必每次复制。

现有 App 不依赖外部库，所以原 java -jar 入口仍可运行。但普通 JAR 不自动包含第三方依赖，不要以为新 DependencyDemo 也能脱离依赖 JAR 单独运行；Spring Boot 的可执行打包后续另讲。

练习：在 IDEA 的外部库中找到 commons-lang3，并打开 StringUtils 查看方法声明；先不背常用工具库 API。


## 第三节：构建生命周期

必须掌握：compile、test、package 是默认生命周期的阶段，调用后面的阶段会先执行前面的必要阶段。简化流程：处理资源 → compile 主源码 → testCompile 测试源码 → test 运行测试 → package 打包。无需先逐一执行 compile、test 再 package。

| 阶段/命令 | 职责 | 典型产物 |
|---|---|---|
| compile | 编译主源码 | target/classes |
| test | 执行前置阶段后运行测试 | 通常有 target/test-classes、测试报告 |
| package | 执行前置阶段后打包 | 本例为 target/maven-demo-1.0.0-SNAPSHOT.jar |
| clean | 独立清理生命周期，默认删除本工程 target | 不删除 src 或本地依赖缓存 |

clean 并不因 package 而自动执行；mvn clean package 是先清理再构建。本机可用 ./mvn-local.sh package，IDEA Maven 工具窗口的 Lifecycle 中双击对应阶段即可；前提是已将本例 pom.xml 作为 Maven 工程导入。独立终端 mvn 未安装，不直接要求用户运行不存在的 mvn 命令。

构建日志显示 resources、compiler、surefire、jar 等插件的执行，它们负责完成绑定到阶段的实际工作。看到 Nothing to compile 表示产物已是最新，并非失败。

没有测试代码时也可能看到 BUILD SUCCESS。要确认实际执行了几条测试，查看日志里的 Tests run。测试失败默认会使构建失败，不养成常规跳过测试的习惯。

package 不运行 main，不启动服务；本例随后单独执行 java -jar target/maven-demo-1.0.0-SNAPSHOT.jar。JAR 的 Main-Class 仍为不依赖第三方库的 App；DependencyDemo 需要额外的依赖运行类路径，参见第二节。

本轮复用缓存以离线 package 验证流程（-o 为验证环境用），不要求日常都离线构建；依赖缺失时离线构建会失败。本节未执行 clean，以免删除上节手动复制到 target/dependency 的学习用依赖。

练习：在构建日志中找到 compile、test、jar 的执行记录；观察 target/classes 与 JAR 的位置，并区分“打包成功”和“启动程序”。无需新增业务代码。

## 第四节 · 双击 test 后，谁来调用测试方法？

**必须掌握**　区分业务代码和测试代码，能从日志确认测试实际执行了几条。**理解即可**　JUnit 和 Surefire 各做什么。更完整的测试写法留到 Day 27。

### 先跑一个语音房昵称示例

假设语音房成员列表采用一条显示规则。昵称缺失或全为空白时显示「游客」，其他昵称去掉首尾空白。这个方法只处理显示值，不修改用户资料。

- [完整业务代码 NicknameService.java](../../examples/day-08/maven-demo/src/main/java/com/hong/learning/NicknameService.java)
- [完整测试代码 NicknameServiceTest.java](../../examples/day-08/maven-demo/src/test/java/com/hong/learning/NicknameServiceTest.java)
- [完整构建配置 pom.xml](../../examples/day-08/maven-demo/pom.xml)

在 IDEA 的 Maven 面板重新加载项目，展开 **maven-demo → 生存期**，双击 **test**。也可以在示例目录执行 `./mvn-local.sh test`。

| 输入 | 预期显示 | 测试要防止的问题 |
|---|---|---|
| `null` | 游客 | 直接调用 `strip()` 导致空指针 |
| `"   "` | 游客 | 只判断了 null，留下空白昵称 |
| `"  hong  "` | hong | 页面显示多余空格 |

### 为什么没有 main 也能跑？

Maven 进入 `test` 阶段后，Surefire 插件会按命名约定找到 `NicknameServiceTest` 这样的测试类，交给 JUnit 平台执行。JUnit 识别标有 `@Test` 的测试方法。联系 Day 7，注解提供标记，测试框架负责读取并调用。测试方法里再调用业务方法，整个过程不需要启动 `App.main()`。

以最后一条测试为例，Java 的 `Assertions.assertEquals("hong", service.displayName("  hong  "))` 对应 Vitest 的 `expect(service.displayName("  hong  ")).toBe("hong")`。注意 JUnit 把期望值放在前面，实际结果放在后面。

### 对照 pom.xml 和目录

| 配置 | 在本例中做什么 |
|---|---|
| `commons-lang3` 依赖，省略 scope，默认 compile | 主代码和测试代码都可以使用 `StringUtils` |
| `junit-jupiter` 依赖，`<scope>test</scope>` | 仅在编译和运行测试时可用，类似只给测试使用的 devDependency |
| `maven-surefire-plugin` 构建插件 | 在 test 阶段运行测试并写报告 |

注意同一个词的两种用法。双击 `test` 决定 Maven 构建执行到哪一步。依赖上的 `<scope>test</scope>` 决定哪些代码可使用这个库。

| 输入 | 输出 |
|---|---|
| `src/main/java` | `target/classes` 下的业务类 |
| `src/test/java` | `target/test-classes` 下的测试类 |
| 运行测试 | `target/surefire-reports/com.hong.learning.NicknameServiceTest.txt` 和 XML 报告 |

日志应包含 `Tests run: 3, Failures: 0, Errors: 0, Skipped: 0`。执行 `package` 也会跑这些测试，默认失败时停止打包。本例的 JAR 包含 NicknameService.class，不包含 NicknameServiceTest.class。单独执行 `test` 不更新之前生成的 JAR。

[动手练习](../../exercises/day-08/README.md) · [Maven 依赖作用域](https://maven.apache.org/guides/introduction/introduction-to-dependency-mechanism.html#dependency-scope) · [Surefire 插件](https://maven.apache.org/surefire/maven-surefire-plugin/)

## 本章总结

**Maven 的 `package` 负责生成包，`deploy` 负责把包发布到远程仓库。** 如果你想到的是把自己写的 npm 包发布给其他项目使用，对应的是 `mvn deploy`。

### 必须掌握 · 怎样读一个 Maven 项目

Maven 把依赖管理和标准构建流程放在一起。你可以在 IDEA 的 Maven 面板双击阶段，也可以在 CI 中直接调用 Maven。两种方式都读取项目的 [pom.xml](../../examples/day-08/maven-demo/pom.xml)。这台 Mac 使用 IDEA 自带的 Maven，无需另外安装。

| Maven | 前端近似对照 | 在本例中看什么 |
|---|---|---|
| `pom.xml` | `package.json` 加部分构建配置 | 项目坐标、Java 版本、依赖和打包方式 |
| `dependencies` | 项目依赖 | 业务代码调用的 `StringUtils` 来自 `commons-lang3` |
| `build/plugins` | Vite 等构建工具的插件 | `maven-jar-plugin` 把 `App` 指定为 JAR 入口 |
| `~/.m2/repository` | 本机共享的包缓存 | 多个项目可复用下载的依赖，也存放本机安装的构件 |
| Maven Central | npm 公共仓库 | 默认获取第三方依赖的远程仓库 |
| `target/` | `dist/` 及其他构建输出 | 编译后的 `.class`、测试报告、JAR |

判断该改哪里时，先看谁使用它。业务代码要调用新库，通常改 `dependencies`。想调整构建工具如何编译或打包，通常看 `properties` 或 `build/plugins`。

### 理解即可 · 打包、发布和部署

| Maven 命令 | 执行结果 | 前端近似对照 |
|---|---|---|
| `mvn clean` | 默认删除当前项目的 `target/` | 清理构建输出 |
| `mvn compile` | 主代码编译到 `target/classes/` | 用 `tsc` 编译 |
| `mvn package` | 本例在 `target/` 生成 JAR | 应用构建类似 `npm run build`，库打包类似 `npm pack` |
| `mvn install` | 将本项目的 JAR 和 POM 放入本地仓库，供本机其他项目引用 | 注意与安装依赖的 `npm install` 区分 |
| `mvn deploy` | 将构件发布到配置好的远程 Maven 仓库，供其他项目引用 | `npm publish` |

同一个 JAR 可以有不同用途。写公共工具库时，团队通常关心其他项目从哪里下载它。写后端服务时，团队还需要把应用放到运行环境并启动它。

以可执行的 Spring Boot JAR 为例，一种常见的部署流程是：

```text
package 打包 → 把 JAR 交付到服务器 → java -jar app.jar → 服务启动 → 前端调用 HTTP 接口
```

这条流程可以不经过 `mvn deploy`。Day 8 的示例 JAR 启动后只打印信息就退出，尚未提供 HTTP 接口。

**后续学习**　遇到实际项目需求时再展开依赖冲突、多模块工程、私服和 CI/CD。
