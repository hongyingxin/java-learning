# Day 12 练习

运行 examples/day-12/bean-demo 的 BeanDemoApplication，观察昵称和实例比较结果。解释 UserService 类、Spring 管理的 UserService 实例、context 之间的关系。对照 Day 11，说明 Controller 为什么不需要手动 getBean。

先理解现有例子，不编写复杂容器配置。个人操作与理解反馈后再记录验收。

## 第二节 · 对照真实接口

打开 Day 11 的 layered-demo，找到启动类的包名、UserService 的 @Service 和 Controller 的构造方法。说明 Spring 在启动阶段做了什么，以及 HTTP 请求到来时调用哪个对象。先阅读解释，不必移除注解或修改现有接口。

## 第三节 · 工厂方法注册 Bean

打开当前 bean-demo 的 AppConfig 与 UserService，找出创建对象的一行代码。运行 BeanDemoApplication，观察与第一节结果是否一致。说明为何 UserService 现在没有 @Service 仍可通过 getBean 获取。本节先阅读和运行，不同时添加两种注册方式。

## 第四节 · 选择依赖

运行当前 bean-demo，确认默认昵称与 WelcomeService 使用的昵称。先预测移除构造方法上的 @Qualifier 后会选哪个 Bean，再尝试运行并恢复。解释 @Primary 为什么没有使 guestUserService 消失。前几节源码已按第四节演进，运行以当前完整工程为准。
