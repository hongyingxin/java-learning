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
