CREATE DATABASE IF NOT EXISTS payment_service;
USE payment_service;

-- Ensure idempotency on (user_id, order_id) at the database level
CREATE TABLE IF NOT EXISTS payments (
  id BIGINT NOT NULL AUTO_INCREMENT,
  order_id VARCHAR(255) NOT NULL,
  user_id BIGINT NOT NULL,
  amount DECIMAL(10,2) NOT NULL,
  created_at DATETIME NOT NULL,
  updated_at DATETIME NULL,
  PRIMARY KEY (id),
  UNIQUE KEY uk_payments_user_order (user_id, order_id)
);