-- U202506070001__rollback_team_record_table.sql
-- 4v4团队对战模式数据库回滚脚本
-- 执行时间: 2025-06-07

-- 回滚步骤:
-- 1. 删除团队对战记录表
-- 2. 删除原record表上新增的索引(如果存在)

-- 删除团队对战记录表
DROP TABLE IF EXISTS `team_record`;

-- 删除原record表上的game_mode索引(如果存在)
-- 注意: MySQL不支持DROP INDEX IF NOT EXISTS,使用存储过程处理
DELIMITER $$
DROP PROCEDURE IF EXISTS drop_index_if_exists$$
CREATE PROCEDURE drop_index_if_exists()
BEGIN
    IF EXISTS (
        SELECT 1 FROM information_schema.statistics 
        WHERE table_schema = DATABASE() 
        AND table_name = 'record' 
        AND index_name = 'idx_game_mode'
    ) THEN
        DROP INDEX idx_game_mode ON record;
    END IF;
END$$
DELIMITER ;
CALL drop_index_if_exists();
DROP PROCEDURE IF EXISTS drop_index_if_exists;
