# Day 15 · MySQL 基础

## 预习导航与当天安排

廖雪峰另有独立 SQL 教程。本节链接已按该教程目录核对，按下面顺序阅读。

1. [关系数据库概述](https://liaoxuefeng.com/books/sql/rdbms/index.html)，先认识数据库的用途。本机已有 MySQL，无需照安装章节重装。
2. [关系模型](https://liaoxuefeng.com/books/sql/relational/index.html)，理解表、行、列。
3. [主键](https://liaoxuefeng.com/books/sql/relational/primary-key/index.html)，理解记录的标识。
4. [基本查询](https://liaoxuefeng.com/books/sql/query/basic/index.html) 与 [条件查询](https://liaoxuefeng.com/books/sql/query/where/index.html)，关注 SELECT 与 WHERE。

今天依次学习用户表、字段类型、建表和 SQL 增删改查。目前第一节从内存用户转到表的概念，展示完整建表、插入和查询。本机连接、学习库和表已配置完成，下一步练习查询，再学习更新和删除。关联、索引进阶和事务后续再学。

## 学习目标与知识点优先级

- 必须掌握 · 数据库、表、行、列、主键，以及 SELECT/WHERE 的基本用途。
- 理解即可 · BIGINT、VARCHAR、AUTO_INCREMENT、NOT NULL。
- 后续学习 · Mapper 接入、关联、索引、事务。

## 从现有项目理解持久化

目前用户数据存在 Service 的 Map 中，服务重启后新增、修改、删除都会失去。数据库服务把数据持久化；Java 应用重启后，只要访问同一库的数据，就可以继续查询之前保存的记录。这里指应用重启，并不替代数据库备份和可靠性设计。

| 现有 Java 模型 | 数据库近似对应 |
|---|---|
| 一个 User 对象 | users 表中的一行 |
| id、nickname 属性 | id、nickname 两列 |
| Map 的用户 ID 键 | 主键 id |
| Service 查询 Map | 后续通过 Mapper 执行 SQL 查询 |

表是数据的组织结构。SQL 是操作数据库的语言，使用 Node.js 后端也可发送相同 SQL，并非 Java 专属。HTTP 用 GET/POST 或其他方法由接口契约决定，数据库操作独立于 HTTP 方法。

## 本机环境的实际检查

本机 mysql 客户端报告 9.5.0，服务对连接探测有响应。起初无密码连接被拒绝，随后在本机 ~/.my.cnf 找到已保存的客户端登录配置，复用其中的凭据执行 SELECT 1，连接验证成功。没有显示密码或修改账号。路线默认 MySQL 8，本节基础语法通用于8和9，后续依赖与行为按实际版本核对。

现已复用 DBeaver 中已有 localhost:3306 连接，创建 java_learning_demo 学习库与 users 表，插入 hong、小明两条示例记录，查询验证成功。已有数据库未修改，账号密码未更改。Java 数据源仍需后续配置，不会自动读取客户端登录文件。

## SQL 语法与完整示例

[完整可执行 SQL 脚本](../../examples/day-15/01-users-table.sql) 在独立学习库建立两条示例记录，不修改已有 Java 工程。脚本会创建新库；若库已存在，先检查已有数据。下面的代码与文件一致。

~~~sql
-- Day 15 第一节，在 MySQL 8/9 的独立学习库中运行。
-- 创建新库并填入两条示例记录，不包含 DROP、UPDATE 或 DELETE。
-- 如果同名数据库已存在，先检查其内容，再决定如何使用；本脚本不覆盖已有库。
CREATE DATABASE java_learning_demo CHARACTER SET utf8mb4;
USE java_learning_demo;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nickname VARCHAR(30) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

INSERT INTO users (nickname) VALUES ('hong'), ('小明');

SELECT id, nickname FROM users ORDER BY id;
SELECT id, nickname FROM users WHERE id = 1;
~~~

CREATE DATABASE 创建库，USE 选择后续语句使用的库。库内可以有多张表，本节先建 users。

| 定义 | 意思 |
|---|---|
| id BIGINT | 用大整数保存用户 ID，通常映射到 Java Long |
| AUTO_INCREMENT | 插入时由 MySQL 分配递增 ID，本例无需 AtomicLong |
| nickname VARCHAR(30) | 保存长度受限的文本 |
| NOT NULL | 不允许 SQL NULL，并不会自动拒绝空字符串和全空白 |
| PRIMARY KEY (id) | id 唯一标识一行记录，不能重复 |

新表第一次插入后，通常得到 id=1 和 id=2，而不是原内存示例的1001。以后应使用实际插入返回的 ID，不能假定 ID 永远连续或回收重用。

SELECT id, nickname FROM users 选出用户列，ORDER BY id 明确按 ID 排序。WHERE id = 1 限定条件。没有 ORDER BY 时不应依赖默认行顺序。

MySQL VARCHAR 长度与 Java String.length 的计数并不完全一致，数据库列约束不能直接替代请求校验；后端的非空白和实际昵称规则仍需保留。

## 实际项目应用场景

登录后查资料、保存昵称和聊天室成员等都需要持久化。后续调用链将演进为 Controller → Service → Mapper → MySQL。目前尚未改造内存接口，访问8095仍是原 Service 的 Map 数据。

## 常见错误与注意事项

- SQL 脚本通过数据库客户端运行，不通过运行 Java main 执行。
- 不能因为 MySQL 已安装就认为账号连接和权限已经配置成功。
- 执行前确认目标为学习库；不对已有业务库批量建表或修改数据。
- 表的 NOT NULL 与 Java 的 @NotBlank 规则不同。
- 建库、建表、插入和列表查询已由导师在 DBeaver 执行并验证。同名库和表现在已存在，不要重复执行初始化脚本；继续练习 SELECT 即可。

## 实战练习与学习验收

[练习说明](../../exercises/day-15/README.md) · 连接就绪后执行示例，检查表结构、主键和查询结果，再自己添加一条用户记录。实际执行后反馈再记完成。

## 本节小结

User 对象可以映射为数据库表的一行。SQL 用于定义表、读写数据。先认识表和查询，再完成连接操作及更多 SQL，MyBatis 接入随路线后续学习。

## 参考资料

- [廖雪峰 SQL 教程](https://liaoxuefeng.com/books/sql/index.html)
- [MySQL 8.4 教程](https://dev.mysql.com/doc/refman/8.4/en/tutorial.html)


## DBeaver 当前学习环境

已复用已有本机连接，创建独立 java_learning_demo 库及 users 表。数据库导航展开路径为 localhost → 数据库 → java_learning_demo → 表 → users。当前两条示例记录如下。

| id | nickname |
|---|---|
| 1 | hong |
| 2 | 小明 |

SQL 编辑器已留下并执行以下查询，结果区已显示两行。完整只读查询见 [02-select-users.sql](../../examples/day-15/02-select-users.sql)。

~~~sql
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id;
~~~

这里使用 库名.表名，所以无需先在工具中选择默认数据库。接下来由学习者自己添加 WHERE 条件练习，导师完成环境不等于个人已掌握建表或查询。当前 Java 服务仍操作内存 Map，数据库尚未接入后端。


## 第二节 · 修改数据

学习者已在 DBeaver 自行执行按昵称精确查询，截图显示 nickname=小明 对应 id=2。基础等值查询不再重复练习，不将尚未反馈的不存在ID查询或其他操作记为完成。

预习廖雪峰 [更新数据](https://liaoxuefeng.com/books/sql/manipulation/update/index.html)。本节必须掌握 UPDATE、SET、WHERE；先在学习库修改已存在的示例记录。

~~~sql
UPDATE java_learning_demo.users
SET nickname = '小红'
WHERE id = 2;
~~~

UPDATE 指定表，SET 指定要写入的列和值，WHERE 指定哪些行需要修改。多个行符合条件时会一起更新，没有 WHERE 时通常会修改整张表，执行前必须读清条件。

执行后用 SELECT id, nickname FROM java_learning_demo.users WHERE id = 2 查看实际结果。完整先查、再改、再查示例见 [03-update-nickname.sql](../../examples/day-15/03-update-nickname.sql)。本轮只保存示例，没有代替学习者执行 UPDATE。

MongoDB 可近似对照 db.users.updateOne({ id: 2 }, { $set: { nickname: '小红' } })，此处 id 是普通示意字段；SQL UPDATE 的条件若命中多行，效果更接近 updateMany，不能一律等同 updateOne。本例主键限定为单行。

自己选一个不同昵称，按id修改后再次查询。无需再练多条仅替换筛选值的SELECT。下一节继续 INSERT 和 DELETE，随后进行SQL组合练习。


## 第三节 · 新增与删除

预习廖雪峰 [插入数据](https://liaoxuefeng.com/books/sql/manipulation/insert/index.html)，再看 [删除数据](https://liaoxuefeng.com/books/sql/manipulation/delete/index.html)。必须掌握 INSERT INTO、VALUES、DELETE FROM 和限定目标的 WHERE。沿用已建学习库，不再执行初始化脚本。

### 先插入一条练习记录

~~~sql
INSERT INTO java_learning_demo.users (nickname)
VALUES ('新增练习用户');
~~~

INSERT INTO 指定表，括号中的 nickname 指定写入的列，VALUES 中的值与前面的列一一对应。id 由 AUTO_INCREMENT 分配，所以没有出现在插入列清单中。每次执行 INSERT 都会新增一行，不要为查看结果而重复执行。

MongoDB 可近似对照 db.users.insertOne({ nickname: '新增练习用户' })，此例 MySQL 生成数字 id，MongoDB 通常生成 ObjectId，二者不要混用。

### 查出本次生成的 ID

在同一个 DBeaver SQL 编辑器连接中，紧接 INSERT 执行。

~~~sql
SELECT LAST_INSERT_ID();
~~~

LAST_INSERT_ID() 是 MySQL 函数，取得当前连接最近一次相应插入生成的自增 ID，不代表整张表的最大 ID，也不保证始终连续。本例为单行插入。换连接或重连后不要依赖之前的值。

若结果是3，可以先 SELECT id, nickname FROM java_learning_demo.users WHERE id = 3，确认要删除的确实是新建练习用户，之后再删除。

~~~sql
DELETE FROM java_learning_demo.users
WHERE id = 3;
~~~

上面的3只是示例，实际必须使用自己的插入结果。DELETE FROM 指定表，WHERE 指定目标行，删除的是整行。没有 WHERE 通常会删除全表记录，不等同于删除表结构。按主键删除近似 MongoDB 的 deleteOne；SQL DELETE 条件命中多行时会删除多行。

### 完整可运行脚本

[04-insert-delete.sql](../../examples/day-15/04-insert-delete.sql) 用 SET @practice_user_id = LAST_INSERT_ID() 保存 ID，这只是 MySQL 当前会话中的临时变量，类似先保存一个 JS 变量再复用。@practice_user_id 不会成为表的一列。

请在同一个编辑器连接中逐条执行。先完成 INSERT、保存ID、SELECT并确认目标，再单独执行 DELETE，最后 SELECT 应为空结果。本轮只保存示例，导师没有代替学习者执行这些插入和删除。

## Day 15 当前知识回顾

| SQL | 用途 |
|---|---|
| SELECT 列 FROM 表 WHERE 条件 | 查询符合条件的行与所需列 |
| INSERT INTO 表 (列) VALUES (值) | 新增行 |
| UPDATE 表 SET 列 = 值 WHERE 条件 | 更新符合条件的行 |
| DELETE FROM 表 WHERE 条件 | 删除符合条件的行 |

UPDATE练习按学习者本人反馈完成，昵称查询已有截图验证。本节新增与删除练习待反馈，不将整天记为已验收。后续 Day 16 学组合条件、排序分页、关联与索引基础，暂不提前接入 MyBatis。
