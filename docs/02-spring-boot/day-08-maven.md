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
    │   ├── java/com/hong/learning/App.java
    │   └── resources/
    └── test/java/
```

pom.xml 与 App.java 是完整可运行文件；脚本只便于本机调用 IDEA 内置 Maven，不是 Maven 官方 Wrapper，不要求每个 Java 项目都写这个脚本。

pom.xml 三个坐标：groupId 为组织/项目命名空间，artifactId 为构件名称，version 为版本；本例为 com.hong.learning:maven-demo:1.0.0-SNAPSHOT，SNAPSHOT 表示开发版本。groupId 不强制等于 Java package，但通常保持清晰一致的命名习惯。

properties 中 maven.compiler.release=21 指定编译目标，运行需要相容 JDK。build/plugins 配置编译与打包工具，区别于业务 dependencies；当前无外部业务依赖，下一节再学声明依赖。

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

package 成功后生成 target/classes 与 JAR，运行打印 Hello, Maven! 及 Java 版本。当前没有测试用例，构建经过 test 阶段不代表业务测试覆盖；src/test/java 为后续练习预留。

IDEA 可用“打开”选择本目录 pom.xml，以 Maven 项目打开，使用本机 JDK 21 和 bundled Maven。它有独立的标准源码布局，不把本仓库所有代码混进这个工程，也不对 src/main/java 再人为声明包含包名前缀的独立日目录。

## 实际项目应用场景

团队共享同一个 pom.xml，用 Maven 下载依赖、编译、测试及打包；不再逐一手动 javac 每个源文件。Spring Boot 同样会使用这些工程约定。

## 常见错误与注意事项

- compile 编译；test 在编译后执行测试；package 执行此前必要阶段后打包；clean 清理当前工程 target，不删除源码。
- 普通 JAR 不一定可通过 java -jar 启动；本例明确通过 jar 插件设置 Main-Class。
- 本例没有外部业务依赖；未来有依赖时，普通 JAR 不会自动包含所有依赖，不能将此示例打包配置直接当作所有项目部署方案。
- Maven 插件本身也需要下载，项目无 dependencies 不代表首次构建完全离线。
- Maven 项目编译失败优先看第一个有效错误，注意 JDK 版本、网络和仓库路径。

## 实战练习

先运行工程，再在个人尝试中修改 App 的输出，重新 package 并执行 JAR，验证运行的是新产物。比较只修改源码不重新打包的行为，不提前实现 Spring Boot。

## 学习验收

能找到源码、资源、测试和产物目录；能指出三个坐标，解释依赖与插件的职责。根据实际运行反馈确认，不因导师构建成功就记为学习者完成。

## 本章总结

Maven 用 pom.xml 与标准目录约定来组织编译、依赖和打包。先运行最小工程，再细讲 dependencies 与本地仓库。

## 参考资料

- https://maven.apache.org/guides/getting-started/maven-in-five-minutes.html
- https://maven.apache.org/guides/introduction/introduction-to-the-standard-directory-layout.html
- https://maven.apache.org/guides/introduction/introduction-to-the-lifecycle.html
