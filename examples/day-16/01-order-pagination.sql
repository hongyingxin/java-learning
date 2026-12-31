-- Day 16 只读示例，沿用现有学习库。
-- 按主键倒序查看，DESC 表示从大到小。
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC;

-- 每页1条，第一页从偏移0开始。
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC
LIMIT 1 OFFSET 0;

-- 第二页跳过1条。
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC
LIMIT 1 OFFSET 1;

-- 第三页跳过2条；总共只有2条数据时，此页为空。
SELECT id, nickname
FROM java_learning_demo.users
ORDER BY id DESC
LIMIT 1 OFFSET 2;

-- 查总条数，供列表分页展示。
SELECT COUNT(*) AS total
FROM java_learning_demo.users;
