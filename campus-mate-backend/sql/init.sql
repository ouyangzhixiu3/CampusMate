CREATE DATABASE IF NOT EXISTS campus_mate DEFAULT CHARACTER SET utf8mb4 COLLATE utf8mb4_general_ci;

USE campus_mate;

CREATE TABLE IF NOT EXISTS user (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    openid VARCHAR(100) NOT NULL UNIQUE,
    nickname VARCHAR(50) NOT NULL,
    avatar_url VARCHAR(255),
    school VARCHAR(100),
    college VARCHAR(100),
    grade VARCHAR(50),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS partner_post (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    category VARCHAR(50) NOT NULL,
    description TEXT,
    location VARCHAR(100),
    start_time DATETIME,
    end_time DATETIME NULL COMMENT '活动结束时间',
    apply_deadline DATETIME NULL COMMENT '报名截止时间',
    max_people INT DEFAULT 2,
    current_people INT DEFAULT 1,
    status TINYINT DEFAULT 1 COMMENT '1招募中 2已满员 3已结束 4已取消 5进行中',
    view_count INT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS partner_join (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    post_id BIGINT NOT NULL,
    user_id BIGINT NOT NULL,
    status TINYINT DEFAULT 1 COMMENT '1待审核 2已通过 3已拒绝 4已退出 5已取消',
    message VARCHAR(255),
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    UNIQUE KEY uk_post_user (post_id, user_id)
);

INSERT INTO user (id, openid, nickname, avatar_url, school, college, grade)
VALUES
    (1, 'mock_ouyang', '欧阳同学', '', '深圳技术大学', '计算机学院', '2023级'),
    (2, 'mock_linyi', '林一同学', '', '深圳技术大学', '外国语学院', '2022级'),
    (3, 'mock_chengxi', '程曦同学', '', '深圳技术大学', '商学院', '2024级')
ON DUPLICATE KEY UPDATE nickname = VALUES(nickname);

INSERT INTO partner_post (id, user_id, title, category, description, location, start_time, max_people, current_people, status, view_count)
VALUES
    (1, 1, '今晚图书馆刷算法题', '学习', '晚上八点到十点，图书馆三楼，一起刷动态规划和贪心题。', '图书馆三楼', '2026-05-01 20:00:00', 3, 1, 1, 12),
    (2, 2, '中午二食堂饭搭子', '吃饭', '想找同学一起吃二食堂新开的盖饭窗口。', '二食堂', '2026-05-02 12:00:00', 4, 2, 1, 8),
    (3, 3, '操场夜跑 5 公里', '运动', '配速 6 分半左右，慢跑为主。', '东区操场', '2026-05-03 21:00:00', 2, 2, 2, 15),
    (4, 1, '小程序课程项目组队', '项目', '课程大作业，想做一个校园生活工具类项目。', '创新楼 A302', '2026-05-04 19:30:00', 5, 1, 1, 20)
ON DUPLICATE KEY UPDATE title = VALUES(title);

INSERT INTO partner_join (post_id, user_id, status, message)
VALUES
    (2, 1, 2, '一起试试新窗口'),
    (3, 2, 2, '我也想跑步')
ON DUPLICATE KEY UPDATE status = VALUES(status), message = VALUES(message);

-- V1.2 增量 SQL：用户资料、审核通知。兼容不支持 ADD COLUMN IF NOT EXISTS 的 MySQL 8.0 小版本。
SET @add_gender = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN gender TINYINT DEFAULT 0 COMMENT ''0未知 1男 2女''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'gender'
);
PREPARE stmt FROM @add_gender;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_bio = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN bio VARCHAR(255)',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'bio'
);
PREPARE stmt FROM @add_bio;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_tags = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN tags VARCHAR(255)',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'tags'
);
PREPARE stmt FROM @add_tags;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_credit_score = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN credit_score INT DEFAULT 100',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'credit_score'
);
PREPARE stmt FROM @add_credit_score;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

CREATE TABLE IF NOT EXISTS notification (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    title VARCHAR(100) NOT NULL,
    content VARCHAR(255) NOT NULL,
    type VARCHAR(50) NOT NULL,
    post_id BIGINT,
    join_id BIGINT,
    is_read TINYINT DEFAULT 0,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP
);

SET @add_join_update_time = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE partner_join ADD COLUMN update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'partner_join' AND column_name = 'update_time'
);
PREPARE stmt FROM @add_join_update_time;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

ALTER TABLE partner_join
    MODIFY COLUMN status TINYINT DEFAULT 1 COMMENT '1待审核 2已通过 3已拒绝 4已退出 5已取消';

ALTER TABLE partner_post
    MODIFY COLUMN status TINYINT DEFAULT 1 COMMENT '1招募中 2已满员 3已结束 4已取消 5进行中';

SET @add_notification_post_id = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE notification ADD COLUMN post_id BIGINT',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'notification' AND column_name = 'post_id'
);
PREPARE stmt FROM @add_notification_post_id;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_notification_join_id = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE notification ADD COLUMN join_id BIGINT',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'notification' AND column_name = 'join_id'
);
PREPARE stmt FROM @add_notification_join_id;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

-- V1.2.1 增量 SQL：活动结束时间、报名截止时间、进行中状态。
SET @add_end_time = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE partner_post ADD COLUMN end_time DATETIME NULL COMMENT ''活动结束时间'' AFTER start_time',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'partner_post' AND column_name = 'end_time'
);
PREPARE stmt FROM @add_end_time;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_apply_deadline = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE partner_post ADD COLUMN apply_deadline DATETIME NULL COMMENT ''报名截止时间'' AFTER end_time',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'partner_post' AND column_name = 'apply_deadline'
);
PREPARE stmt FROM @add_apply_deadline;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET SQL_SAFE_UPDATES = 0;

UPDATE partner_post
SET end_time = DATE_ADD(start_time, INTERVAL 2 HOUR)
WHERE end_time IS NULL
  AND start_time IS NOT NULL;

UPDATE partner_post
SET apply_deadline = start_time
WHERE apply_deadline IS NULL
  AND start_time IS NOT NULL;

SET SQL_SAFE_UPDATES = 1;

ALTER TABLE partner_post
    MODIFY COLUMN status TINYINT DEFAULT 1 COMMENT '1招募中 2已满员 3已结束 4已取消 5进行中';
