# Day 8 练习

运行 examples/day-08/maven-demo，辨认三个坐标和标准目录。在个人尝试中修改 App 输出，重新 package 后运行 JAR。依赖练习随讲解继续添加；不提前代写业务项目。

## 生命周期

执行 package 后观察日志中的编译、测试和打包插件，并找到 target/classes 与 JAR。说明为什么 package 不等于启动程序；从 Tests run 确认运行了几条测试。

## 昵称测试

在 IDEA 的 Maven 面板双击 test，找到 target/surefire-reports 下的文本报告。试着只改一条测试的预期值，让它与实际结果不同，重新运行 test，找出日志里的 expected 和 actual。最后恢复预期值并重新运行，确认三条都通过。无需修改业务代码。
