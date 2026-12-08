-- Nâng cấp CSDL đã tạo trước ngày 07/12/2026. Chạy một lần (chạy lại cũng không sao), CSDL tạo mới thì không cần.
-- Hibernate (hbm2ddl=update) tự thêm bảng và cột mới, nhưng không tự đổi ràng buộc enum và độ dài cột cũ.

BEGIN;

-- Trạng thái đơn theo tài liệu: PENDING, PAID, CANCELLED
ALTER TABLE sales.orders DROP CONSTRAINT IF EXISTS orders_status_check;
UPDATE sales.orders SET status = 'PAID' WHERE status = 'SUCCESS';
UPDATE sales.orders SET status = 'CANCELLED' WHERE status = 'FAILED';
ALTER TABLE sales.orders ADD CONSTRAINT orders_status_check CHECK (status IN ('PENDING', 'PAID', 'CANCELLED'));

-- Tên mặt hàng tối đa 200 ký tự
ALTER TABLE catalog.products ALTER COLUMN name TYPE varchar(200);

-- Mô tả danh mục tối đa 255 ký tự (mô tả dài hơn bị cắt)
ALTER TABLE catalog.categories ALTER COLUMN description TYPE varchar(255) USING left(description, 255);

-- Thêm phương thức chuyển khoản SePay
ALTER TABLE sales.orders DROP CONSTRAINT IF EXISTS orders_paymentmethod_check;
ALTER TABLE sales.orders ADD CONSTRAINT orders_paymentmethod_check CHECK (paymentmethod IN ('CASH', 'PAYOS', 'VNPAY', 'SEPAY'));
ALTER TABLE sales.payments DROP CONSTRAINT IF EXISTS payments_method_check;
ALTER TABLE sales.payments ADD CONSTRAINT payments_method_check CHECK (method IN ('CASH', 'PAYOS', 'VNPAY', 'SEPAY'));

COMMIT;
