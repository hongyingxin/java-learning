-- Day 15 新增与删除，在 DBeaver 同一个 SQL 编辑器连接中逐条执行。
-- 练习范围仅为本脚本新插入的记录，不修改原有用户。
INSERT INTO java_learning_demo.users (nickname)
VALUES ('新增练习用户');

-- 保存本次连接最近一次 INSERT 生成的自增 ID。
SET @practice_user_id = LAST_INSERT_ID();

SELECT id, nickname
FROM java_learning_demo.users
WHERE id = @practice_user_id;

-- 确认查询结果是上面新建的练习用户后，再单独执行删除。
DELETE FROM java_learning_demo.users
WHERE id = @practice_user_id;

-- 删除后预期为空结果。
SELECT id, nickname
FROM java_learning_demo.users
WHERE id = @practice_user_id;
