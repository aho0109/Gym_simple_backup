USE SportsCenterDB;

-- ============================================
-- 初始化回饋比率資料
-- ============================================
INSERT INTO reward_rate (facility, type, title, rule, value) VALUES
    ('GYM', 'TIME_BASED', '【演示用】健身房計時超回饋', '一分鐘100點', 100.0),
    ('SWIM', 'TIME_BASED', '【演示用】游泳池計時超回饋', '一分鐘100點', 100.0),
    ('GYM', 'TIME_BASED', '健身房計時回饋', '一分鐘0.2點', 0.2),
    ('SWIM', 'TIME_BASED', '游泳池計時回饋', '一分鐘0.2點', 0.2),
    ('GYM', 'TIME_BASED', '健身房計時加倍回饋', '一分鐘0.4點', 0.4),
    ('SWIM', 'TIME_BASED', '游泳池計時加倍回饋', '一分鐘0.4點', 0.4),
    ('GYM', 'TICKET_BASED', '健身房券單月回饋', '一元0.2點', 0.2),
    ('GYM', 'TICKET_BASED', '健身房券三月回饋', '一元0.2點', 0.2),
    ('GYM', 'TICKET_BASED', '健身房券一年回饋', '一元0.2點', 0.2),
    ('SWIM', 'TICKET_BASED', '游泳池券單月回饋', '一元0.2點', 0.2),
    ('SWIM', 'TICKET_BASED', '游泳池券三月回饋', '一元0.2點', 0.2),
    ('SWIM', 'TICKET_BASED', '游泳池券一年回饋', '一元0.2點', 0.2),
    ('GYM', 'TICKET_BASED', '健身房券暑假雙月促銷回饋', '一元1.0點', 1.0),
    ('SWIM', 'TICKET_BASED', '游泳池券暑假雙月促銷回饋', '一元1.0點', 1.0);

-- ============================================
-- 初始化所有票券方案資料
-- ============================================
-- 健身房方案
INSERT INTO ticket_plan (facility, title, period, price, reward_rate_id, status) VALUES
    ('GYM', '健身房單月票', 31, 1000, 1, 'ACTIVE'),
    ('GYM', '健身房三月票', 91, 2800, 2, 'ACTIVE'),
    ('GYM', '健身房一年票', 366, 10000, 3, 'ACTIVE'),
    ('GYM', '健身房券暑假雙月促銷票', 61, 1800, 13, 'ACTIVE');

-- 泳池方案
INSERT INTO ticket_plan (facility, title, period, price, reward_rate_id, status) VALUES
    ('SWIM', '游泳池單月票', 31, 800, 4, 'ACTIVE'),
    ('SWIM', '游泳池三月票', 91, 2200, 5, 'ACTIVE'),
    ('SWIM', '游泳池一年票', 366, 8000, 6, 'ACTIVE'),
    ('SWIM', '游泳池券暑假雙月促銷票', 61, 1400, 14, 'ACTIVE');

-- ============================================
-- 初始化掃描器設備資料
-- ============================================
INSERT INTO scanner (id, name, facility, purpose) VALUES
    ('gym_entry_01', '健身房入口01', 'GYM', 'ENTRY'),
    ('gym_exit_01', '健身房出口01', 'GYM', 'EXIT'),
    ('swim_entry_01', '泳池入口01', 'SWIM', 'ENTRY'),
    ('swim_exit_01', '泳池出口01', 'SWIM', 'EXIT');

-- SET FOREIGN_KEY_CHECKS = 1;

-- ============================================
-- 初始化帳號資料 $2a$10$Gqesun/rw1TFjnZsFlqB3ukXVBg545/qYQXea0MOYKZUPkAr9tdnK
-- 密碼皆為 "password123"
-- ============================================
INSERT INTO member (name, phone, email, password, role, created_time, updated_time, is_enabled) VALUES
    ('測試ADMIN', '0911222333', 'admin@example.com', '$2a$10$kXCc0LQRI1VvOdV.1LRHCetprYJ//sbj4ImFoo3DDD.7avifuLXNi', 'ROLE_ADMIN', NOW(), NOW(), TRUE),
    ('測試USER', '0933222111', 'user@example.com', '$2a$10$Hr0CxHftcKzxn8qt8csdYeT4z7lJuAeImbTW01ov4Z1z99eCkCezy', 'ROLE_USER', NOW(), NOW(), TRUE);

-- ============================================
-- 初始化點數帳戶表
-- ============================================
INSERT INTO point_account (member_id, balance, updated_time) VALUES
    (1, 10000, NOW()),
    (2, 10000, NOW());

-- ============================================
-- Demo 購買資料（改用變數保證引用正確）：ticket_order / payment / purchased_ticket
-- 使用已存在的兩個會員：id=1 (李宗達)、id=2 (莊宜蓁)
-- 注意：使用 LAST_INSERT_ID() 將剛插入的 ticket_order.id 存成變數，並在 payment/purchased_ticket 使用
-- ============================================

-- 1) 會員 1 購買 健身房券暑假雙月促銷票 (ticket_plan_id=1)
INSERT INTO ticket_order (member_id, ticket_plan_id, origin_price, reward_rate_id, original_reward_rate_value, point_redeemed, final_amount, point_reward, facility, status, created_time, updated_time) VALUES
    (1, 4, 1800, 13, 1.0, 0, 1000, 100000.0, 'GYM', 'PAID', NOW(), NOW());
SET @order1_id = LAST_INSERT_ID();

INSERT INTO payment (ticket_order_id, method, amount, merchant_trade_no, trade_no, payment_time, status, created_time, updated_time) VALUES
    (@order1_id, 'ECPAY_CREDIT', 1000, 'MTN20251111_0001', 'TN20251111_0001', NOW(), 'SUCCESS', NOW(), NOW());

INSERT INTO purchased_ticket (ticket_order_id, member_id, ticket_plan_id, facility, payment_time, start_date, expire_date, status) VALUES
    (@order1_id, 2, 1, 'GYM', NOW(), CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 31 DAY), 'ACTIVE');

-- 2) 會員 2 購買 游泳池券暑假雙月促銷票 (ticket_plan_id=5)
INSERT INTO ticket_order (member_id, ticket_plan_id, origin_price, reward_rate_id, original_reward_rate_value, point_redeemed, final_amount, point_reward, facility, status, created_time, updated_time) VALUES
    (2, 8, 1400, 14, 1.0, 0, 800, 160.0, 'SWIM', 'PAID', NOW(), NOW());
SET @order2_id = LAST_INSERT_ID();

INSERT INTO payment (ticket_order_id, method, amount, merchant_trade_no, trade_no, payment_time, status, created_time, updated_time) VALUES
    (@order2_id, 'ECPAY_ATM', 800, 'MTN20251111_0002', 'TN20251111_0002', NOW(), 'SUCCESS', NOW(), NOW());

INSERT INTO purchased_ticket (ticket_order_id, member_id, ticket_plan_id, facility, payment_time, start_date, expire_date, status) VALUES
    (@order2_id, 1, 5, 'SWIM', NOW(), CURRENT_DATE, DATE_ADD(CURRENT_DATE, INTERVAL 31 DAY), 'ACTIVE');

-- End of demo purchases
