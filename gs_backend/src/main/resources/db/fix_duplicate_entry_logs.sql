-- 檢查有多筆未完成進場記錄的會員
SELECT member_id, facility, COUNT(*) as uncompleted_count
FROM entry_log
WHERE exit_time IS NULL
GROUP BY member_id, facility
HAVING COUNT(*) > 1
ORDER BY uncompleted_count DESC;

-- 查看具體的未完成記錄
SELECT id, member_id, facility, entry_time, exit_time, created_time
FROM entry_log
WHERE exit_time IS NULL
ORDER BY member_id, facility, entry_time DESC;

-- 修復方案 1: 自動完成除了最新一筆以外的所有未完成記錄
-- 設置離場時間為進場時間 + 2 小時，使用時間為 120 分鐘
UPDATE entry_log e1
SET
    exit_time = DATE_ADD(entry_time, INTERVAL 2 HOUR),
    minutes = 120,
    updated_time = NOW()
WHERE exit_time IS NULL
AND id NOT IN (
    -- 保留每個會員每個場域最新的一筆未完成記錄
    SELECT MAX(id)
    FROM entry_log
    WHERE exit_time IS NULL
    GROUP BY member_id, facility
);

-- 修復方案 2: 刪除除了最新一筆以外的所有未完成記錄（不推薦，會遺失資料）
-- DELETE FROM entry_log
-- WHERE exit_time IS NULL
-- AND id NOT IN (
--     SELECT MAX(id)
--     FROM entry_log
--     WHERE exit_time IS NULL
--     GROUP BY member_id, facility
-- );

-- 驗證修復結果
SELECT member_id, facility, COUNT(*) as uncompleted_count
FROM entry_log
WHERE exit_time IS NULL
GROUP BY member_id, facility
ORDER BY uncompleted_count DESC;

