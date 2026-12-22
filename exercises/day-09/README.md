# Day 9 练习

在 IDEA 将 examples/day-09/boot-demo/pom.xml 添加为 Maven 项目，使用 JDK 21。

1. 运行 BootDemoApplication.main，找到 Started 和 Tomcat 端口日志。
2. 访问 http://127.0.0.1:8090/api/ping，确认返回 pong。
3. 自己选择未被占用的端口，修改 application.yml，重新启动并访问新地址。
4. 停止服务，确认无法再访问该端口。

无需编写测试或新增接口。学习者操作反馈后再记录验收。

## Profiles 配置切换

示例已提供 application-dev.yml。先预测默认启动和激活 dev 时分别监听哪个端口，再在 IDEA 的程序实参中填写 --spring.profiles.active=dev，重新启动并用日志和 /api/ping 验证。最后清空参数，确认恢复基础配置。此项为学习者操作，不因示例已提供而记为完成。

## 运行时覆盖

在已有 dev 程序实参后添加 --server.port=8092，预测最终端口后重新运行，通过日志和 /api/ping 验证。理解后可清空相关程序实参，改用环境变量表达相同设置。无需增加 Java 代码。
