-- Transaction table migration for inventory and reporting
-- Run this after backing up database

-- Preserve legacy reporting fields and add the stock-tracking fields used by the app.
ALTER TABLE transactions
	ADD COLUMN IF NOT EXISTS product_id BIGINT NULL,
	ADD COLUMN IF NOT EXISTS quantity INT NULL,
	ADD COLUMN IF NOT EXISTS transaction_type VARCHAR(20) NULL,
	ADD COLUMN IF NOT EXISTS transaction_date DATETIME NULL,
	ADD COLUMN IF NOT EXISTS performed_by_user VARCHAR(100) NULL,
	ADD COLUMN IF NOT EXISTS amount DECIMAL(19,2) NULL,
	ADD COLUMN IF NOT EXISTS customer_name VARCHAR(255) NULL,
	ADD COLUMN IF NOT EXISTS payment_method VARCHAR(100) NULL,
	ADD COLUMN IF NOT EXISTS status VARCHAR(50) NULL,
	ADD COLUMN IF NOT EXISTS description VARCHAR(500) NULL,
	ADD COLUMN IF NOT EXISTS created_at DATETIME NULL,
	ADD COLUMN IF NOT EXISTS updated_at DATETIME NULL;

-- Backfill reasonable defaults for existing rows.
UPDATE transactions
SET
	transaction_date = COALESCE(transaction_date, created_at, NOW()),
	created_at = COALESCE(created_at, transaction_date, NOW()),
	updated_at = COALESCE(updated_at, NOW()),
	performed_by_user = COALESCE(performed_by_user, 'SYSTEM'),
	customer_name = COALESCE(customer_name, performed_by_user, 'SYSTEM'),
	payment_method = COALESCE(payment_method, 'INTERNAL'),
	status = COALESCE(status, 'COMPLETED'),
	description = COALESCE(description, CONCAT(COALESCE(transaction_type, 'TRANSACTION'), ' migration record')),
	quantity = COALESCE(quantity, 1),
	transaction_type = COALESCE(transaction_type, 'STOCK_IN'),
	amount = COALESCE(amount, 0)
WHERE 1 = 1;

