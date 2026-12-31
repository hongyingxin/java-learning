# Day 16 练习

沿用本机DBeaver中的 java_learning_demo.users，不需要新建Java项目。

## 第一节 · 排序和分页

1. 查询全部记录，按id倒序排列。
2. 每页1条，分别查询第一页和第二页，先预测再观察。
3. 查询总条数，判断第三页是否还有数据。
4. 自己算出每页10条时第四页应使用的OFFSET，并写出SQL，不要求数据足够填满该页。

示例见examples/day-16/01-order-pagination.sql，个人练习先尝试再反馈。

## 第二节 · 房间与房主

确认本机学习库用户id后，按02-chat-rooms.sql创建新示例表（同名表若已存在，先检查，不重复初始化）。运行03-inner-join.sql，将返回昵称与users表对应。自己在SELECT中增加房主ID这一列，不修改用户数据。用自己的话说明ON两边各来自哪张表。

## 第三节 · LEFT JOIN

根据教材中的未匹配房主示意数据，预测INNER JOIN和LEFT JOIN各返回哪些房间，以及未匹配的nickname是什么。在已准备的学习表上执行两种查询并比较。不要删除现有用户来制造缺失数据。解释LEFT指哪张表，为什么结果NULL不违反原表NOT NULL约束。

### 找出没有匹配用户的房间

执行06-rooms-without-owner.sql，读清WHERE users.id IS NULL，说明它和chat_rooms.owner_id为NULL有什么区别。先预测再运行，不修改或删除现有数据。
