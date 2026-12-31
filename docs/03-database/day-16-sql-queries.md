# Day 16 · SQL 进阶

## 预习导航与当天安排

按下面顺序阅读廖雪峰 SQL 教程。

1. [排序](https://liaoxuefeng.com/books/sql/query/order-by/index.html)，关注 ORDER BY、ASC、DESC。
2. [分页查询](https://liaoxuefeng.com/books/sql/query/pagination/index.html)，理解每页数量与跳过数量。
3. 当前阅读 [连接查询](https://liaoxuefeng.com/books/sql/query/join/index.html)，先看 INNER JOIN 和 ON。
4. 后续再看 [索引](https://liaoxuefeng.com/books/sql/relational/index/index.html)。

今天的范围是排序分页、表关联和索引基础。排序分页与INNER JOIN已讲解，目前第三节用同一关系理解LEFT JOIN，先使用不带别名的SQL。Day 15 新增和删除的个人练习尚未收到反馈，继续保留待验收。

## 学习目标与知识点优先级

- 必须掌握 · ORDER BY、LIMIT、OFFSET，以及分页偏移计算。
- 理解即可 · COUNT(*)、唯一排序键和数据变化对分页的影响。
- 必须掌握 · INNER JOIN、LEFT JOIN、ON 与表别名。
- 后续学习 · 索引与 EXPLAIN、深分页和游标分页。

## 核心概念与前端对照

前端用户列表通常提交 page、pageSize，后端最终需要告诉数据库排序方式、最多返回几条、先跳过几条。本节用原来的 users 表，仍通过 DBeaver 直接执行 SQL；Java 接口尚未接数据库，也尚未新增分页参数。

近似对照 MongoDB 的 find().sort({ id: -1 }).skip(offset).limit(pageSize)，这里的 id 是便于对照的普通字段示意，MySQL 主键与 MongoDB 默认 _id 不混用。

## SQL 语法与完整示例

[完整可运行只读 SQL](../../examples/day-16/01-order-pagination.sql) 沿用 java_learning_demo.users，不新增或改动数据。

### 排序

```sql
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC;
```

ASC 从小到大，是默认升序；DESC 从大到小。按递增 id 倒序，在本例可看到后分配 ID 的记录排前面，但不把它等同于严格的创建时间顺序；真实按创建时间展示时需要相应时间字段。

### 两页数据

```sql
-- 第一页，每页1条
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC
LIMIT 1 OFFSET 0;

-- 第二页，每页1条
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC
LIMIT 1 OFFSET 1;
```

LIMIT 是最多返回条数，OFFSET 是先跳过条数，从0开始。这里跳过的是排序后的结果行，不是按主键数字跳过，所以 ID 不连续也能分页。

前端页码从1开始时，offset = (page - 1) × pageSize。例如每页20条，第一页OFFSET 0，第二页OFFSET 20，第三页OFFSET 40。后端接入时要校验 page≥1 和合理的 pageSize 上限，避免非法或过大请求。

## 项目应用与总数量

```sql
SELECT COUNT(*) AS total
FROM java_learning_demo.users;
```

COUNT(*) 统计满足条件的行数，AS total 给结果列起名。前端分页通常需要当前页列表和total，单独 LIMIT 得不到总条数。若列表增加 WHERE，统计查询也应使用相同过滤条件，否则页数不匹配。

当前示例默认只有少量数据，每页1条便于观察，不需为演示先批量填表。页码超出数据范围时返回空结果，不是SQL报错。

## 常见错误与注意事项

- 不写 ORDER BY 就不能依赖结果顺序，分页要明确排序。
- 当前按唯一主键id排序；以后按可能重复的时间排序时，通常再加id作为同值时的排序依据。
- 有唯一排序键也不能保证多次请求之间数据不变。并发新增、删除仍可能使OFFSET翻页发生偏移，游标分页后续再学。
- MySQL 还有 LIMIT offset, count 写法，它的参数顺序与 LIMIT count OFFSET offset 不同，本节先统一使用后者。
- 当前查询只读，不会修改DBeaver已有练习数据。

## 实战练习与学习验收

[练习说明](../../exercises/day-16/README.md) · 在DBeaver依次执行完整倒序查询、第一页、第二页与总数。先预测数据再执行，解释 OFFSET 1 为何是跳过一行而非跳过 id=1。个人结果未反馈前不记完成。

## 本节小结与后续安排

ORDER BY 决定顺序，LIMIT 决定取多少，OFFSET 决定跳过多少。下一节用业务关系说明表连接，索引在相应SQL基础上继续。

## 参考资料

- [廖雪峰 · 排序](https://liaoxuefeng.com/books/sql/query/order-by/index.html)
- [廖雪峰 · 分页查询](https://liaoxuefeng.com/books/sql/query/pagination/index.html)
- [MySQL SELECT](https://dev.mysql.com/doc/refman/8.4/en/select.html)


## 第二节 · 关联查询 INNER JOIN

### 业务问题与学习范围

对应廖雪峰 [连接查询](https://liaoxuefeng.com/books/sql/query/join/index.html)，先掌握 INNER JOIN、ON 和 AS。本例沿用用户表，再准备一张聊天室表。房间保存房主ID，查询时通过这个ID取得用户昵称，避免每次用户改名还要同步修改所有房间中的昵称。

### 两张表之间的关系

已有 users 表含 id 与 nickname。学习者之前已修改过用户昵称，实际查询以当前表为准。示意数据如下，不表示实际当前昵称必然相同。

| users.id | users.nickname |
|---|---|
| 1 | hong |
| 2 | 小李 |

新准备的 chat_rooms 表如下。

| id | name | owner_id |
|---|---|---|
| 101 | 音乐房 | 1 |
| 102 | 聊天房 | 2 |

owner_id 存房主的用户id。一个用户可以拥有多个房间，owner_id 不要求唯一。这里只表达逻辑关系，尚未声明数据库外键约束；NOT NULL 也不会自动检查该用户是否存在。

### 完整准备脚本

[02-chat-rooms.sql](../../examples/day-16/02-chat-rooms.sql) 创建独立的学习表并插入两条示例记录，不修改原 users 表。执行前先确认用户1、2仍存在，否则将示例 owner_id 调整为实际用户ID。同名表已存在时先检查，避免重复初始化。导师未创建这张持久化表，准备由学习者在DBeaver执行。

~~~sql
-- 第二节准备数据，仅在 java_learning_demo 学习库中执行一次。
-- 同名表已存在时，先检查其内容，不重复执行初始化。
USE java_learning_demo;

CREATE TABLE chat_rooms (
    id BIGINT NOT NULL,
    name VARCHAR(50) NOT NULL,
    owner_id BIGINT NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

-- owner_id 对应 users.id。插入前确认用户1、2仍存在；否则调整为实际用户ID。
INSERT INTO chat_rooms (id, name, owner_id)
VALUES (101, '音乐房', 1),
       (102, '聊天房', 2);

SELECT id, name, owner_id
FROM chat_rooms
ORDER BY id;
~~~

### 完整关联查询

~~~sql
-- 在聊天室示例表准备后运行，本文件只读。
SELECT r.id AS room_id,
       r.name AS room_name,
       u.nickname AS owner_nickname
FROM java_learning_demo.chat_rooms AS r
INNER JOIN java_learning_demo.users AS u
    ON r.owner_id = u.id
ORDER BY r.id;
~~~

先读关联条件 ON r.owner_id = u.id，意思是将房间的房主ID与用户ID相等的行配在一起。r 是聊天室表的别名，u 是用户表的别名。r.id 与 u.id 分别指两张表自己的id，避免混淆。

SELECT 的列再决定返回房间id、房间名与匹配用户的昵称。AS room_id 等是结果列的别名，不修改原表字段。最终得到的是一个查询结果集，不会生成或写入新表。

按示意数据，结果如下。

| room_id | room_name | owner_nickname |
|---|---|---|
| 101 | 音乐房 | hong |
| 102 | 聊天房 | 小李 |

INNER JOIN 仅保留满足ON条件的组合。如果一个房间找不到对应用户，它不会出现在结果中。后续LEFT JOIN会讲解怎样保留这类房间。当前用户主键唯一，所以每个房间最多匹配一个房主；连接并非总是一对一，其他关联键可能匹配多行。

### 前端与 MongoDB 对照

前端常通过用户id从用户列表查出昵称，再与房间信息组合。SQL JOIN 由数据库依据关联条件完成匹配。MongoDB 的 $lookup 有关联用途，但它的输出和左连接语义与本例 INNER JOIN 不完全相同，先对照业务目的即可。

### 实战练习与验收

先准备聊天室示例表，再执行只读关联查询，对照当前users表检查昵称。自己在查询中多返回一列房主ID，确认它与用户id对应。导师只保存准备脚本，不代替学习者创建持久化表或完成练习。

本节查询已经由导师通过会话临时表验证语法与匹配结果，临时表随验证连接关闭消失，没有改动现有用户或创建持久化聊天室表。Java服务当前仍使用内存，没有开始执行这些SQL。


## 第三节 · LEFT JOIN 保留未匹配记录

学习者已表示理解不带别名的INNER JOIN，后续先用完整表名讲解。对应廖雪峰 [连接查询](https://liaoxuefeng.com/books/sql/query/join/index.html) 的左连接部分。本节必须掌握保留哪张表，以及NULL怎样出现。

### 用缺失房主的房间观察区别

以下是示意数据，不表示学习库已实际插入这三条房间。用户1的昵称为hong，用户2的昵称以当前实际数据为准，用户9999不存在。

| chat_rooms.id | name | owner_id |
|---|---|---|
| 101 | 音乐房 | 1 |
| 102 | 聊天房 | 2 |
| 103 | 练习房 | 9999 |

第三个房间按INNER JOIN查询时不出现，因为找不到满足owner_id=users.id的用户。使用LEFT JOIN则保留该房间。

### 完整只读查询

~~~sql
-- 沿用已准备的聊天室表，此文件只读。
-- 保留所有聊天室，找不到用户时用户侧的列为 NULL。
SELECT chat_rooms.name, users.nickname
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
ORDER BY chat_rooms.id;
~~~

FROM后面的chat_rooms是左表，LEFT JOIN后面的users是右表。左右按查询中的位置判断，与数据库工具中的表排列顺序无关。先保留左表的行，再按ON匹配右表。匹配不到时，右表输出的列用SQL NULL补齐。

上面示意数据的结果如下。

| name | nickname |
|---|---|
| 音乐房 | hong |
| 聊天房 | 用户2当前昵称 |
| 练习房 | NULL |

NULL表示没有对应值，不是字符串'NULL'。这个NULL来自查询结果补齐，不表示向原users表插入了空昵称。虽然users.nickname有NOT NULL约束，左连接结果中的nickname仍可为NULL。

INNER JOIN只显示匹配组合；LEFT JOIN保留左侧行。右表如果可能匹配多行，左表的一行也可能产生多条结果。本例users.id唯一，所以每个房间最多匹配一个用户。

### 实际应用与练习

本例可用于完整列出房间，同时观察房主资料缺失。真实业务也可用来排查关联数据问题，具体是否允许房主缺失由数据约束和业务决定。当前准备脚本没有外键约束。

在已经创建聊天室示例表的情况下，分别执行03-inner-join.sql和04-left-join.sql。如果所有房间都能匹配用户，两次结果可能相同；差别只有遇到未匹配行才明显，无需删除现有用户来制造数据。可先根据示意数据预测结果，临时表验证由导师单独完成，不改原数据。

后续WHERE过滤可能再次移除NULL补齐的行，这是常见连接条件问题，先掌握本节结果再继续。下一节学习索引和EXPLAIN，Java接入数据库仍按后续路线推进。


### DBeaver 多语句执行说明

学习者创建chat_rooms后曾看到空表，随后逐条执行并反馈已有数据。执行当前语句通常只运行光标所在或选中的SQL，所以只执行CREATE TABLE并不会顺带执行后面的INSERT。可以依次执行建表、插入、查询，也可通过SQL编辑器菜单的「执行SQL脚本」按顺序执行整段。已建好的表不要重复执行CREATE TABLE，已插入的固定主键也不要重复插入，否则可能报表已存在或主键重复。表数据页打开后，数据变化可能需要刷新才能显示。


### LEFT JOIN 起始数据补充

最初初始化仅有两条房间且房主都存在，直接比较INNER JOIN与LEFT JOIN看不出差别。学习者指出缺少起始例子后，先回到基础匹配，ON与WHERE筛选区别暂缓。

导师只读核对当前持久化chat_rooms仅有101、102，users中不存在9999。新增 [04-left-join-data.sql](../../examples/day-16/04-left-join-data.sql) 供学习者单独插入103/练习房/9999，之后执行04-left-join.sql，应看到练习房的nickname为NULL。导师未代为插入；若学习者之后已新增103，执行前检查避免重复。

[05-left-join-filter.sql](../../examples/day-16/05-left-join-filter.sql) 已保存为后续资料，当前先不展开。


### 用 LEFT JOIN 查找没有匹配房主的房间

继续使用已准备的表，先保留全部房间，再筛选用户侧没有匹配的记录。

~~~sql
-- 只读查询，找出没有匹配房主用户的房间。
SELECT chat_rooms.id, chat_rooms.name, chat_rooms.owner_id
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
WHERE users.id IS NULL
ORDER BY chat_rooms.id;
~~~

WHERE users.id IS NULL 表示只留下关联结果中用户id没有值的行。users.id是主键，真实用户行不可能为NULL，因此这里可可靠识别右侧未匹配。owner_id不一定为NULL，本例仍是9999，只是找不到这个ID对应的用户。

SQL判断NULL使用IS NULL，不使用= NULL；NULL也不是字符串'NULL'。本节不展开完整三值逻辑，先掌握缺失值的判断方式。前端可近似理解为保留房间、附加查到的用户，再filter没有用户的记录。

本轮实际只读执行返回103/练习房/9999，确认学习库中缺失房主演示数据已存在，没有修改数据库。如果之后删除练习房或补上该用户，查询结果会相应变化。真实业务可用于排查关联数据，不能直接据此认定需要删除房间，具体处置由业务规则决定。

先在DBeaver执行并说明为什么users.id为空，而chat_rooms.owner_id仍有值。本节核心是LEFT JOIN保留左表、IS NULL找未匹配行。随后再回看ON/WHERE条件位置与索引。
