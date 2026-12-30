# Day 13 练习

沿用 examples/day-11/layered-demo，本阶段不创建新项目。

## 第一节 · 参数校验

1. 重新加载 Maven，重启 LayeredDemoApplication。
2. 分别提交正常昵称、缺少 nickname、null、空字符串、全空白、31 个 ASCII 字符的昵称，记录实际状态。
3. 在 Controller 的 createUser 方法体首行打断点，比较正常请求与校验失败请求是否进入方法体。
4. 任选一条非法请求，在提交前后查询列表，确认失败请求没有新增用户。

先自行操作，之后反馈结果或请求 Review。不提前实现自定义约束和分组校验。

## 第二节 · 成功响应

重启现有服务，查询单个用户、全部列表和无匹配列表，观察 code、message、data。自己说明 ApiResponse<UserResponse> 和 ApiResponse<List<UserResponse>> 中 data 的类型。发送一次合法 POST，检查 HTTP 状态与 JSON 的 code 有何不同。暂不实现错误包装。

## 第三节 · 错误响应

重新运行服务，分别观察空白昵称、过长昵称、缺失请求体、非数字路径 ID、用户不存在时的状态和响应体。在 handleValidation 中打断点，确认由框架自动调用。尝试正常新增，确认仍为201且 data 包含新用户。解释错误为什么没有当作 HTTP 200 返回。
