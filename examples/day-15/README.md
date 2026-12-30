# Day 15 MySQL 示例

[完整 SQL](01-users-table.sql) · [教材](../../docs/03-database/day-15-mysql-basics.md) · [练习](../../exercises/day-15/README.md)

当前示例是 SQL 脚本，没有新增 Java 启动类。已在 DBeaver 中创建学习库和用户表，查询得到两条记录。Spring Boot 接入将在 MyBatis 章节实现，现有 layered-demo 仍使用内存 Map。

本机已检测到 MySQL 9.5 客户端及可响应的服务，复用本机已保存的登录配置进行只读连接验证已成功。已在 DBeaver 执行建库、建表、插入和列表查询，结果为 id=1 的 hong 与 id=2 的小明。学习者自己的查询练习仍待反馈。路线默认 MySQL 8，本脚本基础语法兼容两者。

[继续查询练习](02-select-users.sql)。学习库和表已存在，初始化脚本仅供回顾，不要重复执行。

[修改昵称示例](03-update-nickname.sql) · 先查询目标再单独执行UPDATE，本轮仅提供脚本，更新由学习者尝试。

[新增与删除示例](04-insert-delete.sql) · 在同一连接逐条执行，先插入并确认新记录的ID，再仅删除该练习记录。导师本轮未执行，保留个人操作练习。
