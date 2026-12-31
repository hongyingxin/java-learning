-- LEFT JOIN 的缺失房主演示数据，在本机学习库单独执行一次。
-- 导师已只读核对当前房间只有101、102，且users中没有9999。
-- 若自己已新增过103，先检查记录，避免重复主键。
INSERT INTO java_learning_demo.chat_rooms (id, name, owner_id)
VALUES (103, '练习房', 9999);

SELECT id, name, owner_id
FROM java_learning_demo.chat_rooms
ORDER BY id;
