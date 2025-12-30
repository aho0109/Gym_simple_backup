USE SportsCenterDB;
SELECT * FROM member;
SELECT * FROM reward_rate;
SELECT * FROM ticket_plan;
SELECT * FROM scanner;
SELECT * FROM point_account;
SELECT * FROM qr_info;

-- 刪除 id 為 1  的會員（如果存在）
DELETE FROM member WHERE id  = 2;