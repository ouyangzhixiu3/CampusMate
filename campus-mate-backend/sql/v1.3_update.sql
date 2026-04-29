USE campus_mate;

SET @add_unionid = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN unionid VARCHAR(100) NULL COMMENT ''微信开放平台 UnionID''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'unionid'
);
PREPARE stmt FROM @add_unionid;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_session_key = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN session_key VARCHAR(100) NULL COMMENT ''微信 session_key''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'session_key'
);
PREPARE stmt FROM @add_session_key;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_phone = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN phone VARCHAR(20) NULL COMMENT ''手机号''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'phone'
);
PREPARE stmt FROM @add_phone;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_login_type = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN login_type VARCHAR(30) DEFAULT ''WECHAT'' COMMENT ''登录方式''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'login_type'
);
PREPARE stmt FROM @add_login_type;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_profile_completed = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN profile_completed TINYINT DEFAULT 0 COMMENT ''资料是否完善 0否 1是''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'profile_completed'
);
PREPARE stmt FROM @add_profile_completed;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_last_login_time = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN last_login_time DATETIME NULL COMMENT ''最后登录时间''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'last_login_time'
);
PREPARE stmt FROM @add_last_login_time;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

SET @add_status = (
    SELECT IF(COUNT(*) = 0,
        'ALTER TABLE user ADD COLUMN status TINYINT DEFAULT 1 COMMENT ''1正常 2禁用 3注销''',
        'SELECT 1')
    FROM information_schema.columns
    WHERE table_schema = DATABASE() AND table_name = 'user' AND column_name = 'status'
);
PREPARE stmt FROM @add_status;
EXECUTE stmt;
DEALLOCATE PREPARE stmt;

UPDATE user
SET login_type = IFNULL(login_type, 'WECHAT'),
    profile_completed = IFNULL(profile_completed, 0),
    status = IFNULL(status, 1);

UPDATE user
SET tags = CASE openid
        WHEN 'mock_ouyang' THEN IF(tags IS NULL OR tags = '' OR tags LIKE '%?%', '学习,跑步,项目', tags)
        WHEN 'mock_linyi' THEN IF(tags IS NULL OR tags = '' OR tags LIKE '%?%', '吃饭,英语,校园生活', tags)
        WHEN 'mock_chengxi' THEN IF(tags IS NULL OR tags = '' OR tags LIKE '%?%', '运动,跑步,活动', tags)
        ELSE tags
    END,
    bio = CASE openid
        WHEN 'mock_ouyang' THEN IF(bio IS NULL OR bio = '' OR bio LIKE '%?%', '喜欢刷算法、跑步和做项目', bio)
        WHEN 'mock_linyi' THEN IF(bio IS NULL OR bio = '' OR bio LIKE '%?%', '喜欢找饭搭子和英语学习搭子', bio)
        WHEN 'mock_chengxi' THEN IF(bio IS NULL OR bio = '' OR bio LIKE '%?%', '夜跑和校园活动爱好者', bio)
        ELSE bio
    END
WHERE openid IN ('mock_ouyang', 'mock_linyi', 'mock_chengxi');

UPDATE user
SET profile_completed = 1
WHERE openid IN ('mock_ouyang', 'mock_linyi', 'mock_chengxi')
  AND nickname IS NOT NULL AND nickname <> ''
  AND school IS NOT NULL AND school <> ''
  AND college IS NOT NULL AND college <> ''
  AND grade IS NOT NULL AND grade <> ''
  AND tags IS NOT NULL AND tags <> '';

CREATE TABLE IF NOT EXISTS user_token (
    id BIGINT PRIMARY KEY AUTO_INCREMENT,
    user_id BIGINT NOT NULL,
    token VARCHAR(100) NOT NULL UNIQUE,
    expire_time DATETIME NOT NULL,
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP,
    update_time DATETIME DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);
