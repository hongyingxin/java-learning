-- Day 15 第一节，在 MySQL 8/9 的独立学习库中运行。
-- 创建新库并填入两条示例记录，不包含 DROP、UPDATE 或 DELETE。
-- 如果同名数据库已存在，先检查其内容，再决定如何使用；本脚本不覆盖已有库。
CREATE DATABASE java_learning_demo CHARACTER SET utf8mb4;
USE java_learning_demo;

CREATE TABLE users (
    id BIGINT NOT NULL AUTO_INCREMENT,
    nickname VARCHAR(30) NOT NULL,
    PRIMARY KEY (id)
) ENGINE=InnoDB;

INSERT INTO users (nickname) VALUES ('hong'), ('小明');

SELECT id, nickname FROM users ORDER BY id;
SELECT id, nickname FROM users WHERE id = 1;
