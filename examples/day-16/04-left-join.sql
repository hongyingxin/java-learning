-- 沿用已准备的聊天室表，此文件只读。
-- 保留所有聊天室，找不到用户时用户侧的列为 NULL。
SELECT chat_rooms.name, users.nickname
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
ORDER BY chat_rooms.id;
