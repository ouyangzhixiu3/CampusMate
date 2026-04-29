USE campus_mate;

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
