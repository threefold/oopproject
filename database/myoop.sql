-- ============================================================
-- Pre-Loved Marketplace System (with Reward/Points Function)
-- Database: myoop  |  MySQL / MariaDB (XAMPP phpMyAdmin)
-- Paste this WHOLE FILE into phpMyAdmin > SQL tab > Go
-- ============================================================

DROP DATABASE IF EXISTS myoop;
CREATE DATABASE myoop;
USE myoop;

-- ---------- TABLE 1: users ----------
CREATE TABLE users (
    user_id        INT AUTO_INCREMENT PRIMARY KEY,
    name           VARCHAR(100) NOT NULL,
    email          VARCHAR(100) NOT NULL UNIQUE,
    password       VARCHAR(100) NOT NULL,
    role           VARCHAR(20)  NOT NULL DEFAULT 'buyer',   -- 'buyer' or 'seller'
    points_balance INT          NOT NULL DEFAULT 0,
    balance        DOUBLE       NOT NULL DEFAULT 0.00,      -- buyer's money balance (RM)
    is_deleted     TINYINT      NOT NULL DEFAULT 0          -- soft delete flag
);

-- ---------- TABLE 2: items ----------
CREATE TABLE items (
    item_id        INT AUTO_INCREMENT PRIMARY KEY,
    seller_id      INT NOT NULL,
    title          VARCHAR(100) NOT NULL,
    category       VARCHAR(50)  NOT NULL,   -- Electronics / Clothing / Books
    item_condition VARCHAR(20)  NOT NULL,   -- New / Like New / Used / Worn
    price          DOUBLE       NOT NULL,
    reward_points  INT          NOT NULL DEFAULT 0,        -- seller sets this (RM1 = 1 point)
    status         VARCHAR(20)  NOT NULL DEFAULT 'available',  -- 'available' or 'sold'
    is_deleted     TINYINT      NOT NULL DEFAULT 0,
    FOREIGN KEY (seller_id) REFERENCES users(user_id)
);

-- ---------- TABLE 3: transactions ----------
CREATE TABLE transactions (
    tx_id           INT AUTO_INCREMENT PRIMARY KEY,
    buyer_id        INT    NOT NULL,
    item_id         INT    NOT NULL,
    original_price  DOUBLE NOT NULL,
    points_redeemed INT    NOT NULL DEFAULT 0,
    discount_amount DOUBLE NOT NULL DEFAULT 0,
    final_price     DOUBLE NOT NULL,
    points_earned   INT    NOT NULL DEFAULT 0,
    tx_date         DATETIME NOT NULL,
    is_deleted      TINYINT NOT NULL DEFAULT 0,
    FOREIGN KEY (buyer_id) REFERENCES users(user_id),
    FOREIGN KEY (item_id)  REFERENCES items(item_id)
);

-- ---------- TABLE 4: reward_logs ----------
CREATE TABLE reward_logs (
    log_id        INT AUTO_INCREMENT PRIMARY KEY,
    user_id       INT NOT NULL,
    tx_id         INT NULL,              -- NULL when the change is not from a purchase
    change_amount INT NOT NULL,          -- positive = earn, negative = redeem
    reason        VARCHAR(100) NOT NULL,
    created_at    DATETIME NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id),
    FOREIGN KEY (tx_id)  REFERENCES transactions(tx_id)
);

-- ============================================================
-- SAMPLE SEED DATA (password is plain text on purpose:
-- this is a Year 2 OOP demo, not a security module)
-- ============================================================
INSERT INTO users (name, email, password, role, points_balance, balance) VALUES
('David Goh',     'david@test.com',  '1234',  'seller', 0,   0.00),
('Alice Tan',    'alice@test.com',  '1234',  'seller', 150, 0.00),
('Bob Lim',      'bob@test.com',    '1234',  'buyer',  80,  500.00),
('Charlie Wong', 'charlie@test.com','1234',  'buyer',  40,  100.00);

INSERT INTO items (seller_id, title, category, item_condition, price, reward_points) VALUES
(2, 'iPhone 11 64GB',        'Electronics', 'Used',     1200.00, 1200),
(2, 'Samsung Monitor 24"',   'Electronics', 'Like New', 350.00, 350),
(1, 'Sony Headphones',       'Electronics', 'Used',      150.00, 150),
(2, 'Uniqlo Denim Jacket',   'Clothing',    'Like New',   60.00, 60),
(1, 'Nike T-Shirt Size L',   'Clothing',    'Worn',       15.00, 15),
(2, 'OOP Java Textbook',     'Books',       'Used',       45.00, 45),
(1, 'BITP 3113 Notes Pack',  'Books',       'New',        20.00, 20);

-- One completed sample transaction (Bob bought the textbook with 40 points).
-- points_earned now comes from the seller-set reward_points column
INSERT INTO transactions (buyer_id, item_id, original_price, points_redeemed, discount_amount, final_price, points_earned, tx_date) VALUES
(3, 6, 45.00, 40, 4.00, 41.00, 45, '2026-12-20 14:30:00');

UPDATE items SET status = 'sold' WHERE item_id = 6;

INSERT INTO reward_logs (user_id, tx_id, change_amount, reason, created_at) VALUES
(3, 1, -40, 'Points redeemed at checkout', '2026-12-20 14:30:00'),
(3, 1, 45,  'Points earned from purchase', '2026-12-20 14:30:00');

SELECT 'Database myoop created successfully!' AS message;
