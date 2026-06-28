CREATE DATABASE IF NOT EXISTS cafe_order_db
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_0900_ai_ci;

CREATE USER IF NOT EXISTS 'cafe_app'@'localhost' IDENTIFIED BY 'CafeApp@2026';
GRANT SELECT, INSERT, UPDATE, DELETE, EXECUTE ON cafe_order_db.* TO 'cafe_app'@'localhost';
FLUSH PRIVILEGES;

USE cafe_order_db;

SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS inventory_records;
DROP TABLE IF EXISTS order_items;
DROP TABLE IF EXISTS orders;
DROP TABLE IF EXISTS products;
DROP TABLE IF EXISTS product_categories;
DROP TABLE IF EXISTS users;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE users (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(40) NOT NULL UNIQUE,
  password_hash CHAR(64) NOT NULL,
  display_name VARCHAR(40) NOT NULL,
  role ENUM('ADMIN', 'OPERATOR') NOT NULL DEFAULT 'OPERATOR',
  status ENUM('ACTIVE', 'DISABLED') NOT NULL DEFAULT 'ACTIVE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE product_categories (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  name VARCHAR(40) NOT NULL UNIQUE,
  description VARCHAR(200) NOT NULL DEFAULT '',
  sort_order INT NOT NULL DEFAULT 0,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE products (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  category_id BIGINT NOT NULL,
  name VARCHAR(80) NOT NULL,
  description VARCHAR(240) NOT NULL DEFAULT '',
  price DECIMAL(10,2) NOT NULL,
  image_url VARCHAR(500) NOT NULL DEFAULT '',
  stock_quantity INT NOT NULL DEFAULT 0,
  warning_threshold INT NOT NULL DEFAULT 5,
  status ENUM('ON_SALE', 'OFF_SALE') NOT NULL DEFAULT 'ON_SALE',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_products_category
    FOREIGN KEY (category_id) REFERENCES product_categories(id),
  CONSTRAINT uk_products_name UNIQUE (name),
  CONSTRAINT ck_products_price CHECK (price >= 0),
  CONSTRAINT ck_products_stock CHECK (stock_quantity >= 0),
  CONSTRAINT ck_products_warning CHECK (warning_threshold >= 0)
) ENGINE=InnoDB;

CREATE TABLE orders (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_no VARCHAR(32) NOT NULL UNIQUE,
  operator_id BIGINT NOT NULL,
  customer_name VARCHAR(60) NOT NULL DEFAULT '到店顾客',
  status ENUM('PAID', 'PREPARING', 'READY', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'PAID',
  total_amount DECIMAL(10,2) NOT NULL,
  payment_method ENUM('CASH', 'WECHAT', 'ALIPAY', 'CARD') NOT NULL DEFAULT 'WECHAT',
  remark VARCHAR(240) NOT NULL DEFAULT '',
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  updated_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  CONSTRAINT fk_orders_operator
    FOREIGN KEY (operator_id) REFERENCES users(id),
  CONSTRAINT ck_orders_total CHECK (total_amount >= 0)
) ENGINE=InnoDB;

CREATE TABLE order_items (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  order_id BIGINT NOT NULL,
  product_id BIGINT NOT NULL,
  product_name VARCHAR(80) NOT NULL,
  unit_price DECIMAL(10,2) NOT NULL,
  quantity INT NOT NULL,
  line_amount DECIMAL(10,2) NOT NULL,
  CONSTRAINT fk_order_items_order
    FOREIGN KEY (order_id) REFERENCES orders(id) ON DELETE CASCADE,
  CONSTRAINT fk_order_items_product
    FOREIGN KEY (product_id) REFERENCES products(id),
  CONSTRAINT ck_order_items_unit_price CHECK (unit_price >= 0),
  CONSTRAINT ck_order_items_quantity CHECK (quantity > 0),
  CONSTRAINT ck_order_items_line_amount CHECK (line_amount >= 0)
) ENGINE=InnoDB;

CREATE TABLE inventory_records (
  id BIGINT PRIMARY KEY AUTO_INCREMENT,
  product_id BIGINT NOT NULL,
  operator_id BIGINT NOT NULL,
  change_type ENUM('IN', 'OUT', 'ADJUST') NOT NULL,
  quantity INT NOT NULL,
  before_quantity INT NOT NULL,
  after_quantity INT NOT NULL,
  reason VARCHAR(160) NOT NULL,
  created_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_inventory_product
    FOREIGN KEY (product_id) REFERENCES products(id),
  CONSTRAINT fk_inventory_operator
    FOREIGN KEY (operator_id) REFERENCES users(id),
  CONSTRAINT ck_inventory_quantity CHECK (quantity > 0),
  CONSTRAINT ck_inventory_before CHECK (before_quantity >= 0),
  CONSTRAINT ck_inventory_after CHECK (after_quantity >= 0)
) ENGINE=InnoDB;
