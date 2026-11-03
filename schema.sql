-- 剧本杀预约与场次管理系统 数据库脚本
CREATE DATABASE IF NOT EXISTS script_kill DEFAULT CHARACTER SET utf8mb4;
USE script_kill;

CREATE TABLE user (
    id INT PRIMARY KEY AUTO_INCREMENT,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(50) NOT NULL,
    nickname VARCHAR(50),
    phone VARCHAR(20),
    role TINYINT DEFAULT 0 COMMENT '0玩家 1管理员'
);

CREATE TABLE script (
    id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    type VARCHAR(50) COMMENT '类型：推理/情感/恐怖/欢乐',
    player_count INT COMMENT '所需人数',
    difficulty INT COMMENT '难度1-5',
    price DECIMAL(10,2) COMMENT '每人价格',
    description TEXT,
    cover VARCHAR(255)
);

CREATE TABLE session (
    id INT PRIMARY KEY AUTO_INCREMENT,
    script_id INT NOT NULL,
    session_time DATETIME NOT NULL COMMENT '开场时间',
    max_players INT NOT NULL COMMENT '最大人数',
    booked_count INT DEFAULT 0 COMMENT '已预约人数',
    status TINYINT DEFAULT 1 COMMENT '1可预约 2已满 3已结束',
    FOREIGN KEY (script_id) REFERENCES script(id)
);

CREATE TABLE reservation (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    session_id INT NOT NULL,
    player_count INT DEFAULT 1 COMMENT '本次预约人数',
    status TINYINT DEFAULT 1 COMMENT '1已预约 2已取消 3已完成',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (session_id) REFERENCES session(id)
);

CREATE TABLE review (
    id INT PRIMARY KEY AUTO_INCREMENT,
    user_id INT NOT NULL,
    script_id INT NOT NULL,
    score INT NOT NULL COMMENT '评分1-5',
    content TEXT,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (user_id) REFERENCES user(id),
    FOREIGN KEY (script_id) REFERENCES script(id)
);

INSERT INTO user (username, password, nickname, role) VALUES
('admin', '123456', '管理员', 1),
('player1', '123456', '小明', 0),
('player2', '123456', '小红', 0);

INSERT INTO script (name, type, player_count, difficulty, price, description) VALUES
('窗边的女人', '推理', 6, 4, 88.00, '根据真实事件改编的硬核推理本，细思极恐。'),
('你好', '情感', 6, 2, 78.00, '催泪情感本，适合新手，三段不同的人生故事。'),
('病娇男孩的精分日记', '恐怖', 7, 3, 98.00, '微恐还原本，剧情反转不断，氛围感拉满。'),
('欢乐大本营', '欢乐', 8, 1, 68.00, '轻松欢乐本，适合朋友聚会破冰。');

INSERT INTO session (script_id, session_time, max_players, booked_count, status) VALUES
(1, '2026-11-05 14:00:00', 6, 0, 1),
(1, '2026-11-05 19:00:00', 6, 4, 1),
(2, '2026-11-06 14:00:00', 6, 2, 1),
(3, '2026-11-06 19:00:00', 7, 7, 2),
(4, '2026-11-07 14:00:00', 8, 0, 1);

INSERT INTO review (user_id, script_id, score, content) VALUES
(2, 1, 5, '推理逻辑很严谨，DM带得也很好，强烈推荐！'),
(3, 2, 4, '挺好哭的，适合和女朋友一起玩。');
