-- ============================================
-- 運動中心資料庫建表語句
-- MySQL 8.0.33 (我建立時的版本)
-- Charset : utf8mb4 (支援 Emoji 和完整 Unicode)
-- Collation: utf8mb4_0900_ai_ci (MySQL 8+ 的預設 collation，基於 Unicode 9.0)
-- ============================================

CREATE DATABASE IF NOT EXISTS SportsCenterDB
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_0900_ai_ci;

USE SportsCenterDB;

DROP TABLE IF EXISTS point_log;
DROP TABLE IF EXISTS entry_log;
DROP TABLE IF EXISTS qr_info;
DROP TABLE IF EXISTS scanner;
DROP TABLE IF EXISTS purchased_ticket;
DROP TABLE IF EXISTS payment;
DROP TABLE IF EXISTS ticket_order;
DROP TABLE IF EXISTS ticket_plan;
DROP TABLE IF EXISTS reward_rate;
DROP TABLE IF EXISTS point_account;
DROP TABLE IF EXISTS user_oauth_binding;
DROP TABLE IF EXISTS refresh_token;
DROP TABLE IF EXISTS member;

-- ============================================
-- 1. 會員表
-- ============================================
-- 會員可使用 OAuth2 社交登入（Google、Facebook 等）或傳統註冊/登入
-- 密碼欄位可為空，因為使用 OAuth2 登入時不需要密碼
-- 但若是使用社交登入作為首次註冊，後端設計流程需要馬上要求使用者補填手機號碼等資訊，
-- 其中 若選用 中央點數平台、google，email 欄位要設計成自動帶入社交平台的 email 且不可修改
-- 若選用 line，phone 欄位要設計成自動帶入 line 綁定的手機號碼且不可修改
CREATE TABLE member (
                        id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '會員ID',
                        name VARCHAR(50) NOT NULL COMMENT '會員姓名',
                        phone VARCHAR(20) NOT NULL COMMENT '手機號碼',
                        email VARCHAR(100) NOT NULL COMMENT '電子信箱',
                        password VARCHAR(255) COMMENT '密碼（加密後）', -- TODO: 使用 OAuth2 登入，密碼欄位可為空
                        role ENUM('ROLE_USER', 'ROLE_ADMIN') NOT NULL DEFAULT 'ROLE_USER' COMMENT '角色：一般用戶/管理員',
                        created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                        updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',
                        -- 完美配合 spring security 的是否啟用欄位
                        is_enabled BOOLEAN NOT NULL DEFAULT TRUE COMMENT '帳號是否啟用',

                        -- 唯一性約束
                        UNIQUE KEY uk_email (email),
                        UNIQUE KEY uk_phone (phone),

                        -- 索引
                        INDEX idx_name (name),
                        INDEX idx_created_time (created_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='會員表';

-- ============================================
-- 2. Refresh Token 表（僅儲存 Refresh Token），用於運動中心本身的登入安全
-- ============================================
-- Access Token 仍是無狀態的 JWT 包裝（不儲存），短效
-- 只儲存 Refresh Token（用於換發新的 Access Token），長效
-- 可以撤銷 Refresh Token（登出時）
-- 表很輕量（只有 Token 本身，沒有 Session 的複雜資訊）
-- 可以實現「單裝置登入」或「限制同時登入數」
CREATE TABLE refresh_token (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT 'Token ID',
                               member_id BIGINT NOT NULL COMMENT '會員ID',
                               token_hash VARCHAR(255) NOT NULL COMMENT 'Refresh Token（opaque token，隨機字串）', -- hash 後儲存，之後也是 hash 後再查詢比對

                               -- 時間資訊
                               issued_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '發行時間',
                               expire_time DATETIME NOT NULL COMMENT '過期時間',

                               -- 狀態（只記錄是否被撤銷）
                               is_revoked BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已撤銷',
                               revoked_time DATETIME COMMENT '撤銷時間',

                               -- 外鍵約束
                               FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,

                               -- 唯一性約束
                               UNIQUE KEY uk_token (token_hash),

                               -- 索引
                               INDEX idx_member (member_id),
                               INDEX idx_expire (expire_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='Refresh Token 表（不儲存 Access Token，保持無狀態）';


-- ============================================
-- 3. OAuth 綁定表，包含對綁定之平台互動的安全
-- ============================================
-- 限定一個會員只能綁定一種社交帳號，且該種社交帳號也只能有一個（合約關係應該是「一人一約」，也能防止濫用）
CREATE TABLE user_oauth_binding (
                                    id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '綁定ID',
                                    member_id BIGINT NOT NULL COMMENT '會員ID',
                                    provider VARCHAR(50) NOT NULL COMMENT 'OAuth 提供者',
                                    platform_user_id VARCHAR(255) NOT NULL COMMENT '中央平台的用戶ID',
                                    platform_email VARCHAR(100) COMMENT '中央平台的電子信箱',
                                    bind_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '綁定時間',
                                    unbind_time DATETIME COMMENT '解綁時間（null 表示綁定中）',
                                    access_token TEXT COMMENT '存取權杖，為 JWT（含 exp）',
                                    refresh_token TEXT COMMENT '更新權杖，為 opaque（隨機字串）',
                                    refresh_token_expire_time DATETIME COMMENT '更新權杖過期時間', -- 因為 opaque token 無法自帶 exp，需額外欄位記錄 過期時間

                                    -- 外鍵約束
                                    FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,

                                    -- 唯一性約束，確保一個會員對於同一種 provider 只能綁定一次
                                    UNIQUE KEY uk_member_provider (member_id, provider),
                                    UNIQUE KEY uk_platform_user (provider, platform_user_id),

                                    -- 索引
                                    INDEX idx_platform_email (platform_email)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='OAuth 社交登入綁定表';


-- ============================================
-- 4. 點數帳戶表
-- ============================================
CREATE TABLE point_account (
                               id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '點數帳戶ID',
                               member_id BIGINT NOT NULL COMMENT '會員ID',
                               balance DECIMAL(10,1) NOT NULL DEFAULT 0.0 COMMENT '點數餘額（保留小數點一位，1點=1元）',
                               updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                                -- 外鍵約束
                               FOREIGN KEY (member_id) REFERENCES member(id) ON DELETE CASCADE,

                                -- 唯一性約束（一個會員只能有一個點數帳戶）
                               UNIQUE KEY uk_member (member_id),

                                -- 餘額不可為負數
                               CHECK (balance >= 0)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='點數帳戶表';


-- ============================================
-- 5. 回饋比率設定表
-- ============================================
CREATE TABLE reward_rate (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '回饋比率ID',
                             facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型',
                             type ENUM('TIME_BASED', 'TICKET_BASED') NOT NULL COMMENT '回饋類型：TIME_BASED=計時回饋、TICKET_BASED=票券回饋',
                             title VARCHAR(100) NOT NULL COMMENT '回饋名稱，例如：健身房計時回饋、健身房券單月回饋',
                             rule VARCHAR(100) NOT NULL COMMENT '回饋規則說明，例如：一分鐘0.2點、一元0.2點',
                             value DECIMAL(10,1) NOT NULL COMMENT '回饋比例值，例如：0.2、0.4',
                             created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                             updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                             -- 索引
                             INDEX idx_title (title)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='回饋比率設定表';


-- ============================================
-- 6. 票券方案表
-- ============================================
CREATE TABLE ticket_plan (
                             id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '票券方案ID',
                             facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型',
                             title VARCHAR(100) NOT NULL COMMENT '方案名稱，例如：一般單月、一般三月、一般一年、暑期特惠',
                             period INT NOT NULL COMMENT '有效天數，例如：31、91、366、61（購買當下即生效）',
                             price INT NOT NULL COMMENT '票券價格',
                             reward_rate_id BIGINT NOT NULL COMMENT '關聯的回饋比率ID',
                             status ENUM('ACTIVE', 'INACTIVE') NOT NULL DEFAULT 'ACTIVE' COMMENT '狀態：ACTIVE=上架中、INACTIVE=下架中',
                             created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                             updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                             -- 外鍵約束
                             FOREIGN KEY (reward_rate_id) REFERENCES reward_rate(id),

                             -- 索引
                             INDEX idx_type_status (facility, status),
                             INDEX idx_price (price)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='票券方案表';


-- ============================================
-- 7. 訂單表
-- ============================================
-- 訂單成立前，需先後端檢查同一會員、同一設施，是否已有 pending 狀態的訂單
-- 訂單成立前，需先後端檢查會員目前是否已有同一設施的有效票券（expire_date >= CURRENT_DATE）
CREATE TABLE ticket_order (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '訂單ID',
                         member_id BIGINT NOT NULL COMMENT '會員ID',

                         ticket_plan_id BIGINT NOT NULL COMMENT '票券方案ID',
                         origin_price INT NOT NULL COMMENT '原價快照，複製自當下的 ticket_plan.price',

                         reward_rate_id BIGINT NOT NULL COMMENT '比率ID，複製自當下的 ticket_plan.reward_rate_id',
                         original_reward_rate_value DECIMAL(10,1) NOT NULL COMMENT '比率快照，複製自當下的 ticket_plan.reward_rate_id',

                         point_redeemed INT NOT NULL DEFAULT 0 COMMENT '折抵的點數（取整數部分使用，剩餘小數點留在 balance）',
                         final_amount INT NOT NULL COMMENT '實際支付金額 = original_price - point_redeemed',

                         point_reward DECIMAL(10,1) NOT NULL DEFAULT 0.0 COMMENT '購買回饋點數 = original_price * reward_rate.value',

                         facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型（冗餘欄位，方便查詢 + 配合 UNIQUE 設計來避免對同設施有兩份以上的 pending ticket_order）',
                         status ENUM('PENDING', 'PAID', 'CANCELLED', 'REFUNDED') NOT NULL DEFAULT 'PENDING' COMMENT '訂單狀態',
                         is_pending TINYINT(1) GENERATED ALWAYS AS (IF(status = 'PENDING', 1, NULL)) VIRTUAL COMMENT '僅在 status=pending 時為 1，其他為 NULL，便於建立只對 pending 生效的唯一性約束',

                         expire_time DATETIME NOT NULL DEFAULT (CURRENT_TIMESTAMP + INTERVAL 15 MINUTE) COMMENT '訂單過期時間（建立後15分鐘內未付款則自動取消）', -- 但某些 MySQL 版本可能不支援此語法，保險起見應用層還是要負責設定
                         created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                         updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                         -- 外鍵約束
                         FOREIGN KEY (member_id) REFERENCES member(id),
                         FOREIGN KEY (ticket_plan_id) REFERENCES ticket_plan(id),
                         FOREIGN KEY (reward_rate_id) REFERENCES reward_rate(id), /** TODO: 這個 FK 是否取消關聯？因目的只是歷史快照，且避免聯級刪除 */

                         -- ⭐ 關鍵約束：同一會員、同一設施，在 pending 狀態下只能有一筆訂單
                         UNIQUE KEY uk_member_facility_pending (member_id, facility, is_pending) COMMENT '確保同設施在 pending 狀態下只有一筆訂單',

                         -- 索引
                         INDEX idx_member_status (member_id, status),
                         INDEX idx_created_time (created_time),
                         INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='訂單表';


-- ============================================
-- 8. 支付表
-- ============================================
CREATE TABLE payment (
                         id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '支付ID',
                         ticket_order_id BIGINT NOT NULL COMMENT '訂單ID',
                         method ENUM('ECPAY_CREDIT', 'ECPAY_ATM', 'ECPAY_CVS', 'POINT_ONLY') NOT NULL COMMENT '支付方式：綠界信用卡/ATM/超商代碼/純點數折抵',
                         amount INT NOT NULL COMMENT '支付金額，複製自 ticket_order.final_amount',
                         merchant_trade_no VARCHAR(50) COMMENT '特店交易編號（綠界）',
                         trade_no VARCHAR(50) COMMENT '綠界交易編號',
                         payment_time DATETIME COMMENT '實際付款時間（綠界回傳）',
                         status ENUM('PENDING', 'SUCCESS', 'FAILED', 'REFUNDED') NOT NULL DEFAULT 'PENDING' COMMENT '支付狀態',
                         error_message TEXT COMMENT '錯誤訊息（失敗時記錄）',
                         created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                         updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                         -- 外鍵約束
                         FOREIGN KEY (ticket_order_id) REFERENCES ticket_order(id),

                         -- 索引
                         INDEX idx_ticket_order (ticket_order_id),
                         INDEX idx_merchant_trade_no (merchant_trade_no),
                         INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='支付記錄表';


-- ============================================
-- 9. 已購票券表
-- ============================================
CREATE TABLE purchased_ticket (
                                  id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '票券ID',
                                  ticket_order_id BIGINT NOT NULL COMMENT '訂單ID',
                                  member_id BIGINT NOT NULL COMMENT '會員ID',
                                  ticket_plan_id BIGINT NOT NULL COMMENT '票券方案ID',
                                  facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型（冗餘欄位，方便查詢）',
                                  payment_time DATETIME NOT NULL COMMENT '購買時間（付款成功時間），複製自 payment.payment_time',
                                  start_date DATE NOT NULL COMMENT '生效日期（購買當下即生效）',
                                  expire_date DATE NOT NULL COMMENT '到期日期 = start_date + ticket_plan.period',
                                  status ENUM('INACTIVE', 'ACTIVE', 'EXPIRED', 'CANCELLED') NOT NULL DEFAULT 'ACTIVE' COMMENT '票券狀態（購買後即為active）',
                                  -- 新欄位：只在 status='active' 時為 1，其他為 NULL，便於建立只對 active 生效的唯一性約束||廢棄，在這邊約束已沒啥意義，直接後端在訂單成立前檢查就好
                                  -- is_actived TINYINT(1) GENERATED ALWAYS AS (CASE WHEN status='active' THEN 1 ELSE NULL END) VIRTUAL,

                                  -- 外鍵約束
                                  FOREIGN KEY (ticket_order_id) REFERENCES ticket_order(id),
                                  FOREIGN KEY (member_id) REFERENCES member(id),
                                  FOREIGN KEY (ticket_plan_id) REFERENCES ticket_plan(id),

                                  -- ⭐ 關鍵約束：同一會員、同一設施，只能有一張 active 的票||廢棄，在這邊約束已沒啥意義
#                                   UNIQUE KEY uk_member_facility_active (member_id, facility, is_actived)
#                                       COMMENT '確保同設施只有一張有效票',

                                  -- 索引
                                  INDEX idx_member_status (member_id, status),
                                  INDEX idx_expire_date (expire_date),
                                  INDEX idx_ticket_order (ticket_order_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='已購票券表';


-- ============================================
-- 10. 掃描器設備表
-- ============================================
CREATE TABLE scanner (
                         id VARCHAR(50) PRIMARY KEY COMMENT '掃描器ID，例如：gym_entry_001、swim_exit_002',
                         name VARCHAR(100) NOT NULL COMMENT '掃描器名稱，例如：健身房入口A、泳池出口B',
                         facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型',
                         purpose ENUM('ENTRY', 'EXIT') NOT NULL COMMENT '用途：ENTRY=入口、EXIT=出口',
                         created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',

                         -- 索引
                         INDEX idx_facility_purpose (facility, purpose)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='掃描器設備表（模擬實體機器）';


-- ============================================
-- 11. 出入場 QR Code 資訊表
-- ============================================
CREATE TABLE qr_info (
                               id VARCHAR(36) PRIMARY KEY COMMENT 'UUID，作為一次性 QR Code 的 token',
                               member_id BIGINT NOT NULL COMMENT '會員ID',
                               issued_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '發行時間',
                               expire_time DATETIME NOT NULL COMMENT '過期時間（issued_time + 15秒）',
                               is_used BOOLEAN NOT NULL DEFAULT FALSE COMMENT '是否已使用',

                               -- 外鍵約束
                               FOREIGN KEY (member_id) REFERENCES member(id),

                               -- 索引
                               INDEX idx_member (member_id),
                               INDEX idx_expire_time (expire_time),
                               INDEX idx_is_used (is_used)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入場 QR Code 資訊表（僅傳 token 到前端生成 QR Code）';


-- ============================================
-- 12. 入場記錄表
-- ============================================
CREATE TABLE entry_log (
                           id BIGINT PRIMARY KEY AUTO_INCREMENT COMMENT '入場記錄ID',
                           member_id BIGINT NOT NULL COMMENT '會員ID',
                           ticket_id BIGINT NOT NULL COMMENT '使用的票券ID',
                           facility ENUM('GYM', 'SWIM') NOT NULL COMMENT '場域類型',
                           entry_qr_info_id VARCHAR(36) NOT NULL COMMENT '進場使用的 QR Code ID',
                           entry_time DATETIME NOT NULL COMMENT '進場時間',
                           exit_qr_info_id VARCHAR(36) COMMENT '離場使用的 QR Code ID',
                           exit_time DATETIME COMMENT '離場時間（可能忘記刷離場）',
                           minutes INT COMMENT '使用分鐘數 = (exit_time - entry_time) / 60',
                           reward_rate_id BIGINT COMMENT '適用的回饋比率ID',
                           point_reward DECIMAL(10,1) COMMENT '獲得的點數 = minutes * reward_rate.value',
                           point_issued BOOLEAN NOT NULL DEFAULT FALSE COMMENT '點數是否已發放（防止重複發放）',
                           created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                           updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                           -- 外鍵約束
                           FOREIGN KEY (member_id) REFERENCES member(id),
                           FOREIGN KEY (ticket_id) REFERENCES purchased_ticket(id),
                           FOREIGN KEY (entry_qr_info_id) REFERENCES qr_info(id),
                           FOREIGN KEY (exit_qr_info_id) REFERENCES qr_info(id),
                           FOREIGN KEY (reward_rate_id) REFERENCES reward_rate(id),

                           -- 索引
                           INDEX idx_member_time (member_id, entry_time),
                           INDEX idx_ticket (ticket_id),
                           INDEX idx_facility (facility),
                           INDEX idx_point_issued (point_issued)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='入場記錄表';


-- ============================================
-- 13. 點數異動記錄表
-- ============================================
CREATE TABLE point_log (
                           id VARCHAR(36) PRIMARY KEY COMMENT 'UUID，同時作為給中央平台的 reference_id（冪等鍵）',
                           point_account_id BIGINT NOT NULL COMMENT '點數帳戶ID',
                           type ENUM('REWARD_PURCHASE', 'REWARD_ENTRY', 'IMPORT', 'REDEEM', 'EXPORT', 'SYSTEM_ADJUSTMENT') NOT NULL COMMENT '異動類型',
                           amount DECIMAL(10,1) NOT NULL COMMENT '異動金額（正數=增加，負數=減少）',
                           balance_after DECIMAL(10,1) NOT NULL COMMENT '異動後餘額（用於對帳）',
                           description VARCHAR(255) COMMENT '異動描述',
                           related_ticket_order_id BIGINT COMMENT '關聯的訂單ID（type=reward_purchase 或 redeem 時）',
                           related_entry_log_id BIGINT COMMENT '關聯的入場記錄ID（type=reward_entry 時）',
                           central_transaction_id VARCHAR(100) COMMENT '中央平台的交易ID（type=import 或 export 時，用於兩系統對帳）',
                           status ENUM('PENDING', 'COMPLETED', 'FAILED') NOT NULL DEFAULT 'PENDING' COMMENT '處理狀態',
                           created_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '建立時間',
                           updated_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新時間',

                           -- 外鍵約束
                           FOREIGN KEY (point_account_id) REFERENCES point_account(id),
                           FOREIGN KEY (related_ticket_order_id) REFERENCES ticket_order(id),
                           FOREIGN KEY (related_entry_log_id) REFERENCES entry_log(id),

                           -- 索引
                           INDEX idx_account_time (point_account_id, created_time),
                           INDEX idx_type (type),
                           INDEX idx_status (status),
                           INDEX idx_central_transaction (central_transaction_id),
                           INDEX idx_related_ticket_order (related_ticket_order_id),
                           INDEX idx_related_entry_log (related_entry_log_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_0900_ai_ci COMMENT='點數異動記錄表';


-- 手機號格式驗證
-- 如果需要嚴格驗證台灣手機號碼格式
# ALTER TABLE member
#     ADD CONSTRAINT chk_phone_format
#         CHECK (phone REGEXP '^09[0-9]{8}$');

-- Email 格式驗證
-- 建議在應用層驗證，但如果要在資料庫層加強：
# sqlALTER TABLE member
# ADD CONSTRAINT chk_email_format
# CHECK (email REGEXP '^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$');



-- 排程器（Scheduler）- 處理「狀態的即時性」
-- 時機：每天凌晨（例如 00:01）執行
-- 職責：負責「清理」過期的票券。
# UPDATE purchased_ticket
# SET status = 'EXPIRED'
# WHERE expire_date < CURRENT_DATE
#   AND status = 'ACTIVE';

-- 排程器（Scheduler）
-- 時機：例如每 5 分鐘執行一次
-- 職責：當使用者建立 PENDING 訂單但 15 分鐘內未付款，排程器會將其設為 CANCELLED。這會導致 is_pending 欄位變為 NULL，「鎖」被自動釋放，該使用者才能重新購買。
-- UPDATE ticket_order SET status = 'CANCELLED' WHERE status = 'PENDING' AND order_expire_time < NOW();
