-- 在聊天室示例表准备后运行，本文件只读。
SELECT r.id AS room_id,
       r.name AS room_name,
       u.nickname AS owner_nickname
FROM java_learning_demo.chat_rooms AS r
INNER JOIN java_learning_demo.users AS u
    ON r.owner_id = u.id
ORDER BY r.id;
