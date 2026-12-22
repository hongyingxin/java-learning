# Day 11 练习

## 第一节 · Controller 与 Service

1. 导入 examples/day-11/layered-demo/pom.xml，启动 LayeredDemoApplication。
2. 在 IDEA 从 Controller 的 userService.getUser(id) 跳转到 Service 方法，找出数据从哪里取出。
3. 自己在 Service 的初始数据中添加一条不同用户，重新运行后查询。
4. 说明是谁创建并传入 UserService，为什么不在每次请求时 new 一个。

个人练习先尝试，再请求 Review。暂不实现数据库或分层中的其他组件。

## 第二节 · 数据对象的边界

运行当前示例，观察 JSON 保持一致。沿 POST 调用链找出请求对象、业务对象和响应对象，阅读 toResponse 的转换。自己画出三者的字段对应，无需新增数据库或复制更多模型。
