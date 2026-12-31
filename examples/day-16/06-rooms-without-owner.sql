-- 只读查询，找出没有匹配房主用户的房间。
SELECT chat_rooms.id, chat_rooms.name, chat_rooms.owner_id
FROM java_learning_demo.chat_rooms
LEFT JOIN java_learning_demo.users
    ON chat_rooms.owner_id = users.id
WHERE users.id IS NULL
ORDER BY chat_rooms.id;
