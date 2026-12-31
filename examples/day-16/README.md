# Day 16 SQL 进阶示例

[排序与分页 SQL](01-order-pagination.sql) · [教材](../../docs/03-database/day-16-sql-queries.md) · [练习](../../exercises/day-16/README.md)

在 DBeaver 的本机 MySQL 连接逐条执行，沿用 java_learning_demo.users。第一节排序分页为只读查询。第二节新增聊天室表准备脚本，关联查询本身只读；仍没有新 Java 启动类。

每页1条是为了让少量现有记录也能观察翻页，真实列表可用更大的 pageSize。具体结果取决于已有数据，不要求主键连续。

本轮已通过本机MySQL验证两页和总数，查询时共有2条用户数据，未修改表中内容。个人分页练习仍待反馈。

[第二节聊天室表准备](02-chat-rooms.sql) · [INNER JOIN 查询](03-inner-join.sql)。准备脚本由学习者执行，导师只通过临时表验证，不创建持久化聊天室表。

[第三节 LEFT JOIN](04-left-join.sql) · 无别名版本，保留所有房间。若全部房主均可匹配，与INNER JOIN结果可能相同，不需要改动已有用户来制造差异。

LEFT JOIN起始数据补充 · 先单独运行[缺失房主的练习房](04-left-join-data.sql)，再执行04-left-join.sql，才能在现有数据中直接观察NULL。导师仅核对目标，未执行新增。[ON与WHERE对比](05-left-join-filter.sql)留到基础例子理解后再看。

[找出无匹配房主的房间](06-rooms-without-owner.sql) · LEFT JOIN配合WHERE users.id IS NULL，本轮只读验证返回103/练习房/9999。
