-- V202506070001__add_team_record_table.sql
-- 4v4团队对战模式数据库迁移脚本
-- 执行时间: 2025-06-07

-- 创建团队对战记录表
CREATE TABLE IF NOT EXISTS `team_record` (
    `id` INT(11) NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    `game_mode` VARCHAR(32) NOT NULL DEFAULT '4v4' COMMENT '游戏模式: 4v4, 2v2',
    `difficulty` VARCHAR(32) NOT NULL DEFAULT 'normal' COMMENT '难度: normal, hard',
    `team_a_user_ids` VARCHAR(512) NOT NULL COMMENT 'A队用户ID列表,逗号分隔',
    `team_a_usernames` VARCHAR(512) NOT NULL COMMENT 'A队用户名列表,逗号分隔',
    `team_a_avg_rating` INT(11) NOT NULL DEFAULT 0 COMMENT 'A队平均积分',
    `team_b_user_ids` VARCHAR(512) NOT NULL COMMENT 'B队用户ID列表,逗号分隔',
    `team_b_usernames` VARCHAR(512) NOT NULL COMMENT 'B队用户名列表,逗号分隔',
    `team_b_avg_rating` INT(11) NOT NULL DEFAULT 0 COMMENT 'B队平均积分',
    `loser_team_id` INT(11) NOT NULL DEFAULT 0 COMMENT '失败队伍ID: 1-A队, 2-B队, 0-未决',
    `all_user_ratings` VARCHAR(1024) DEFAULT NULL COMMENT '所有用户赛后积分,JSON格式或逗号分隔',
    `all_rating_changes` VARCHAR(1024) DEFAULT NULL COMMENT '所有用户积分变化,JSON格式或逗号分隔',
    `game_time` DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '游戏时间',
    PRIMARY KEY (`id`),
    KEY `idx_game_time` (`game_time`),
    KEY `idx_game_mode` (`game_mode`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='团队对战记录表';

-- 为原record表增加game_mode索引(如果不存在)
-- 注意: MySQL不支持CREATE INDEX IF NOT EXISTS,使用存储过程处理
DELIMITER $$
DROP PROCEDURE IF EXISTS add_index_if_not_exists$$
CREATE PROCEDURE add_index_if_not_exists()
BEGIN
    IF NOT EXISTS (
        SELECT 1 FROM information_schema.statistics 
        WHERE table_schema = DATABASE() 
        AND table_name = 'record' 
        AND index_name = 'idx_game_mode'
    ) THEN
        CREATE INDEX idx_game_mode ON record(game_mode);
    END IF;
END$$
DELIMITER ;
CALL add_index_if_not_exists();
DROP PROCEDURE IF EXISTS add_index_if_not_exists;
