-- 只读示例，在已有聊天室和用户表上逐条运行。
-- A：只匹配昵称为 hong 的用户，但保留所有房间。
SELECT chat_rooms.name, users.nickname
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
   AND users.nickname = 'hong'
ORDER BY chat_rooms.id;

-- B：先关联，再仅保留昵称为 hong 的结果行。
SELECT chat_rooms.name, users.nickname
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
WHERE users.nickname = 'hong'
ORDER BY chat_rooms.id;
