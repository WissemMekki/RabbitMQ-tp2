-- ============================================================
-- TP2 : DB Sync with RabbitMQ — MySQL Setup Script
-- ============================================================

-- ── 1. Branch Office 1 (East) ───────────────────────────────
CREATE DATABASE IF NOT EXISTS bo1_db;
USE bo1_db;

CREATE TABLE IF NOT EXISTS product_sales (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    sale_date  VARCHAR(20),
    product    VARCHAR(100),
    qty        INT,
    cost       DECIMAL(10,2),
    amt        DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost, 2)) STORED,
    tax        DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost * 0.07, 2)) STORED,
    total      DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost * 1.07, 2)) STORED
);

INSERT INTO product_sales (sale_date, product, qty, cost) VALUES
('1-Apr', 'Paper', 73, 12.95),
('2-Apr', 'Pens',  14,  2.19),
('3-Apr', 'Paper', 21, 12.95);


-- ── 2. Branch Office 2 (West) ───────────────────────────────
CREATE DATABASE IF NOT EXISTS bo2_db;
USE bo2_db;

CREATE TABLE IF NOT EXISTS product_sales (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    sale_date  VARCHAR(20),
    product    VARCHAR(100),
    qty        INT,
    cost       DECIMAL(10,2),
    amt        DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost, 2)) STORED,
    tax        DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost * 0.07, 2)) STORED,
    total      DECIMAL(10,2) GENERATED ALWAYS AS (ROUND(qty * cost * 1.07, 2)) STORED
);

INSERT INTO product_sales (sale_date, product, qty, cost) VALUES
('1-Apr', 'Paper', 33, 12.95),
('2-Apr', 'Pens',  40,  2.19),
('3-Apr', 'Paper', 10, 12.95);

-- ── 3. Head Office ───────────────────────────────────────────
CREATE DATABASE IF NOT EXISTS ho_db;
USE ho_db;

CREATE TABLE IF NOT EXISTS product_sales (
    id         INT AUTO_INCREMENT PRIMARY KEY,
    sale_date  VARCHAR(20),
    region     VARCHAR(50),
    product    VARCHAR(100),
    qty        INT,
    cost       DECIMAL(10,2),
    amt        DECIMAL(10,2),
    tax        DECIMAL(10,2),
    total      DECIMAL(10,2),
    source_bo  VARCHAR(20)
);

-- ── Verify ───────────────────────────────────────────────────
SELECT 'BO1 (no region — routing key carries it):' AS info;
SELECT * FROM bo1_db.product_sales;

SELECT 'BO2 (no region — routing key carries it):' AS info;
SELECT * FROM bo2_db.product_sales;

SELECT 'HO (empty until sync runs):' AS info;
SELECT * FROM ho_db.product_sales;
