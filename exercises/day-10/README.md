# Day 10 练习

## 第一节 · 路径参数与 JSON

1. 在 IDEA 导入 examples/day-10/rest-demo/pom.xml，运行 RestDemoApplication。
2. 访问 /api/users/1001，确认返回 JSON。
3. 自己在固定 Map 中添加另一条用户数据，用新 ID 查询。
4. 访问不存在的 ID 和非数字 ID，观察分别得到的 404 与 400。可用浏览器开发者工具查看状态码。

第一节先不接数据库；新增接口在第三节继续。本节示例与个人练习分开，操作后反馈再记录验收。

## 第二节 · 查询参数

重新运行后分别访问 /api/users、/api/users?nickname=hong、/api/users?nickname=nobody。先预测响应再验证，观察没有匹配用户时的状态码和数组。不新增业务需求，理解路径参数与查询参数的区别。


## 第三节 · POST 新增

1. 用 Apifox 或同源页面的 fetch 发送 POST /api/users，JSON 请求体包含你选择的 nickname。
2. 记录响应状态和返回的 id，再 GET /api/users/{id} 查询。
3. 提交空白昵称，观察 400。重启服务后再次查询新增 id，观察内存数据的生命周期。

理解后可尝试自行增加昵称最长 20 个 Java char 的限制，超过时返回 400。先自己修改，再请求 Review。这里不代写该练习。
