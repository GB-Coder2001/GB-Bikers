-- =============================================
-- GB "BIKERS" PITSHOP — MYSQL DATABASE SCHEMA
-- Database: gb_bikers_db
-- =============================================

CREATE DATABASE IF NOT EXISTS gb_bikers_db
  CHARACTER SET utf8mb4
  COLLATE utf8mb4_unicode_ci;

USE gb_bikers_db;

-- =============================================
-- TABLE: users
-- =============================================
CREATE TABLE IF NOT EXISTS users (
  id             BIGINT          NOT NULL AUTO_INCREMENT,
  name           VARCHAR(100)    NOT NULL,
  email          VARCHAR(150)    NOT NULL UNIQUE,
  phone          VARCHAR(15)     NOT NULL,
  password       VARCHAR(255)    NOT NULL COMMENT 'BCrypt hashed',
  role           ENUM('CUSTOMER','ADMIN') NOT NULL DEFAULT 'CUSTOMER',
  is_active      TINYINT(1)      NOT NULL DEFAULT 1,
  created_at     DATETIME        NOT NULL DEFAULT CURRENT_TIMESTAMP,
  last_login     DATETIME        NULL,
  PRIMARY KEY (id),
  INDEX idx_users_email (email),
  INDEX idx_users_role  (role)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: products
-- =============================================
CREATE TABLE IF NOT EXISTS products (
  id              BIGINT           NOT NULL AUTO_INCREMENT,
  name            VARCHAR(200)     NOT NULL,
  brand           VARCHAR(100)     NOT NULL,
  category        ENUM('parts','gear','tyres','oils','accessories') NOT NULL,
  price           DECIMAL(10,2)    NOT NULL,
  original_price  DECIMAL(10,2)    NULL,
  badge           ENUM('new','hot','sale','') NULL DEFAULT '',
  description     TEXT             NULL,
  emoji           VARCHAR(10)      NULL,
  in_stock        TINYINT(1)       NOT NULL DEFAULT 1,
  stock_quantity  INT              NOT NULL DEFAULT 0,
  created_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at      DATETIME         NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  INDEX idx_products_category  (category),
  INDEX idx_products_brand     (brand),
  INDEX idx_products_in_stock  (in_stock),
  FULLTEXT idx_products_search (name, brand)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: orders
-- =============================================
CREATE TABLE IF NOT EXISTS orders (
  id               BIGINT       NOT NULL AUTO_INCREMENT,
  order_number     VARCHAR(30)  NOT NULL UNIQUE,
  user_id          BIGINT       NOT NULL,
  total_amount     DECIMAL(10,2) NOT NULL,
  status           ENUM('PENDING','CONFIRMED','PROCESSING','SHIPPED','DELIVERED','CANCELLED')
                               NOT NULL DEFAULT 'PENDING',
  shipping_address TEXT         NULL,
  payment_method   VARCHAR(50)  NULL DEFAULT 'COD',
  created_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  UNIQUE KEY uq_order_number (order_number),
  CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE RESTRICT,
  INDEX idx_orders_user    (user_id),
  INDEX idx_orders_status  (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: order_items
-- =============================================
CREATE TABLE IF NOT EXISTS order_items (
  id           BIGINT        NOT NULL AUTO_INCREMENT,
  order_id     BIGINT        NOT NULL,
  product_id   BIGINT        NOT NULL,
  quantity     INT           NOT NULL,
  unit_price   DECIMAL(10,2) NOT NULL,
  total_price  DECIMAL(10,2) NOT NULL,
  PRIMARY KEY (id),
  CONSTRAINT fk_order_items_order   FOREIGN KEY (order_id)   REFERENCES orders(id)   ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product FOREIGN KEY (product_id) REFERENCES products(id) ON DELETE RESTRICT,
  INDEX idx_order_items_order   (order_id),
  INDEX idx_order_items_product (product_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: payment_transactions
-- Records each dummy payment attempt made from the
-- "PAY NOW" button on a product, or cart checkout.
-- =============================================
CREATE TABLE IF NOT EXISTS payment_transactions (
  id               BIGINT        NOT NULL AUTO_INCREMENT,
  order_id         BIGINT        NULL,
  txn_id           VARCHAR(50)   NOT NULL UNIQUE,
  method           ENUM('UPI','CARD','COD') NOT NULL,
  amount           DECIMAL(10,2) NOT NULL,
  status           ENUM('SUCCESS','FAILED','PENDING') NOT NULL DEFAULT 'SUCCESS',
  created_at       DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE SET NULL,
  INDEX idx_payment_txn    (txn_id),
  INDEX idx_payment_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: service_bookings
-- =============================================
CREATE TABLE IF NOT EXISTS service_bookings (
  id             BIGINT      NOT NULL AUTO_INCREMENT,
  customer_name  VARCHAR(100) NOT NULL,
  phone          VARCHAR(15)  NOT NULL,
  bike_model     VARCHAR(100) NOT NULL,
  service_type   VARCHAR(100) NOT NULL,
  booking_date   DATE         NOT NULL,
  notes          TEXT         NULL,
  status         ENUM('PENDING','CONFIRMED','IN_PROGRESS','COMPLETED','CANCELLED')
                             NOT NULL DEFAULT 'PENDING',
  created_at     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  INDEX idx_bookings_date   (booking_date),
  INDEX idx_bookings_status (status),
  INDEX idx_bookings_phone  (phone)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- TABLE: contact_messages
-- =============================================
CREATE TABLE IF NOT EXISTS contact_messages (
  id          BIGINT        NOT NULL AUTO_INCREMENT,
  name        VARCHAR(100)  NOT NULL,
  phone       VARCHAR(15)   NOT NULL,
  email       VARCHAR(150)  NULL,
  subject     VARCHAR(100)  NOT NULL,
  message     TEXT          NOT NULL,
  is_read     TINYINT(1)    NOT NULL DEFAULT 0,
  created_at  DATETIME      NOT NULL DEFAULT CURRENT_TIMESTAMP,
  PRIMARY KEY (id),
  INDEX idx_contact_read (is_read)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4;

-- =============================================
-- SEED DATA: Admin User
-- Password: admin123 (BCrypt hashed)
-- =============================================
INSERT IGNORE INTO users (name, email, phone, password, role) VALUES
  ('Admin', 'admin@gbbikers.in', '9840012345',
   '$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy', 'ADMIN');

-- =============================================
-- SEED DATA: Products
-- =============================================
INSERT IGNORE INTO products (name, brand, category, price, original_price, badge, emoji, stock_quantity, in_stock) VALUES
  ('Pro Performance Exhaust',   'Yoshimura',   'parts',       8999.00, 11999.00, 'hot',  '🔧', 15, 1),
  ('Full-Face Racing Helmet',   'Steelbird',   'gear',        4499.00,  5999.00, 'new',  '⛑️', 25, 1),
  ('Michelin Pilot Power Tyre', 'Michelin',    'tyres',       6200.00,  7500.00, '',     '🛞', 30, 1),
  ('Engine Flush Oil',          'Castrol',     'oils',         399.00,   499.00, 'sale', '🛢️', 100, 1),
  ('Universal Bike Cover',      'Oxford',      'accessories', 1299.00,  1799.00, '',     '🏍️', 40, 1),
  ('KTM Air Filter Kit',        'KTM',         'parts',       2100.00,  2800.00, 'new',  '⚙️', 20, 1),
  ('Riding Gloves — Pro Series','Alpinestars', 'gear',        2499.00,  3299.00, 'hot',  '🧤', 35, 1),
  ('MRF Mogrip Tyres (R)',      'MRF',         'tyres',       3800.00,  4500.00, '',     '🛞', 22, 1),
  ('Motul 7100 4T 10W40',       'Motul',       'oils',         899.00,  1099.00, 'sale', '🛢️', 80, 1),
  ('Handlebar Grip Set',        'ProGrip',     'accessories',  699.00,   999.00, '',     '🎛️', 60, 1),
  ('Brake Pad Set (Front)',      'EBC',         'parts',       1400.00,  1800.00, '',     '🔩', 28, 1),
  ('Riding Jacket — Mesh',      'Rynox',       'gear',        6999.00,  9499.00, 'new',  '🧥', 18, 1);

-- =============================================
-- VIEW: Order Summary
-- =============================================
CREATE OR REPLACE VIEW v_order_summary AS
SELECT
  o.id           AS order_id,
  o.order_number,
  u.name         AS customer_name,
  u.email,
  u.phone,
  o.total_amount,
  o.status,
  o.payment_method,
  o.created_at,
  COUNT(oi.id)   AS total_items
FROM orders o
JOIN users u         ON o.user_id   = u.id
LEFT JOIN order_items oi ON oi.order_id = o.id
GROUP BY o.id, o.order_number, u.name, u.email, u.phone,
         o.total_amount, o.status, o.payment_method, o.created_at;

-- =============================================
-- VIEW: Product Sales Stats
-- =============================================
CREATE OR REPLACE VIEW v_product_sales AS
SELECT
  p.id,
  p.name,
  p.brand,
  p.category,
  p.price,
  p.stock_quantity,
  COALESCE(SUM(oi.quantity), 0) AS total_sold,
  COALESCE(SUM(oi.total_price), 0) AS revenue
FROM products p
LEFT JOIN order_items oi ON oi.product_id = p.id
LEFT JOIN orders o ON o.id = oi.order_id AND o.status != 'CANCELLED'
GROUP BY p.id, p.name, p.brand, p.category, p.price, p.stock_quantity;
