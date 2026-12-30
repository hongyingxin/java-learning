-- 在已初始化的本机学习库中执行，修改 id=2 的示例用户。
-- 先查询确认目标，再按需单独执行 UPDATE；本文件不会自动执行。
SELECT id, nickname
FROM java_learning_demo.users
WHERE id = 2;

UPDATE java_learning_demo.users
SET nickname = '小红'
WHERE id = 2;

SELECT id, nickname
FROM java_learning_demo.users
WHERE id = 2;
