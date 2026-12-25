# Day 13 练习

沿用 examples/day-11/layered-demo，本阶段不创建新项目。

## 第一节 · 参数校验

1. 重新加载 Maven，重启 LayeredDemoApplication。
2. 分别提交正常昵称、缺少 nickname、null、空字符串、全空白、31 个 ASCII 字符的昵称，记录实际状态。
3. 在 Controller 的 createUser 方法体首行打断点，比较正常请求与校验失败请求是否进入方法体。
4. 任选一条非法请求，在提交前后查询列表，确认失败请求没有新增用户。

先自行操作，之后反馈结果或请求 Review。不提前实现自定义约束和分组校验。
