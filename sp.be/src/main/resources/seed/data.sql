-- Dữ liệu hàng hoá ban đầu: danh mục, mặt hàng, ảnh, 3 đợt nhập. Không có đơn bán.
-- Sản phẩm và ảnh là thật, giá bán/giá nhập tham khảo, nhà cung cấp và đợt nhập là mô phỏng để demo.
-- BE tự chạy file này khi chưa có danh mục nào (DataSeeder). Ngày nhập và hạn dùng tính theo ngày chạy.

CREATE TEMP TABLE seed_category (slug text, name text, description text) ON COMMIT DROP;
INSERT INTO seed_category VALUES
    ('sua', 'Sữa & chế phẩm', 'Sữa tươi, sữa lúa mạch, phô mai'),
    ('mi', 'Mì ăn liền', 'Mì gói, mì trộn'),
    ('gia-vi', 'Gia vị & dầu ăn', 'Dầu ăn, nước tương, tương ớt'),
    ('do-uong', 'Đồ uống', 'Nước suối, nước ngọt, nước tăng lực'),
    ('banh-keo', 'Bánh kẹo', 'Bánh, snack, kẹo');

CREATE TEMP TABLE seed_product (code text, name text, slug text, unit text, price numeric, cost numeric) ON COMMIT DROP;
INSERT INTO seed_product VALUES
    ('SUA001', 'Sữa tươi Vinamilk 100% không đường 1L', 'sua', 'hộp', 35000, 29500),
    ('SUA002', 'Sữa tươi TH true Milk ít đường 1L', 'sua', 'hộp', 36000, 30500),
    ('SUA003', 'Phô mai Vinamilk 120g', 'sua', 'hộp', 38000, 31000),
    ('SUA004', 'Sữa lúa mạch Milo 180ml', 'sua', 'hộp', 8000, 6500),
    ('SUA005', 'Bột Milo 400g', 'sua', 'hũ', 72000, 61000),
    ('MI001', 'Mì Hảo Hảo tôm chua cay', 'mi', 'gói', 4500, 3600),
    ('MI002', 'Mì Hảo Hảo gà', 'mi', 'gói', 4500, 3600),
    ('MI003', 'Mì Hảo Hảo chay', 'mi', 'gói', 4500, 3600),
    ('MI004', 'Mì khoai tây Omachi sườn hầm', 'mi', 'gói', 8500, 6900),
    ('MI005', 'Mì trộn Omachi xốt Spaghetti', 'mi', 'gói', 12000, 9500),
    ('GV001', 'Dầu ăn Neptune Light 1L', 'gia-vi', 'chai', 55000, 47000),
    ('GV002', 'Dầu ăn Neptune Light 2L', 'gia-vi', 'chai', 108000, 94000),
    ('GV003', 'Nước tương Chin-su 500ml', 'gia-vi', 'chai', 18000, 14500),
    ('GV004', 'Nước tương Tam Thái Tử 500ml', 'gia-vi', 'chai', 15000, 12000),
    ('GV005', 'Tương ớt Chin-su 250g', 'gia-vi', 'chai', 14000, 11000),
    ('GV006', 'Tương ớt Chin-su 1kg', 'gia-vi', 'chai', 38000, 31000),
    ('DU001', 'Nước suối Aquafina 500ml', 'do-uong', 'chai', 5000, 3800),
    ('DU002', 'Soda Aquafina 320ml', 'do-uong', 'lon', 8000, 6300),
    ('DU003', 'Nước tăng lực Sting dâu 320ml', 'do-uong', 'lon', 10000, 8000),
    ('DU004', 'Nước tăng lực Number 1 (lốc 6 chai)', 'do-uong', 'lốc', 55000, 47000),
    ('BK001', 'Bánh Orion ChocoPie hộp 6 cái', 'banh-keo', 'hộp', 32000, 26000),
    ('BK002', 'Bánh quy sữa Cosy Marie', 'banh-keo', 'gói', 25000, 20000),
    ('BK003', 'Bánh xốp Cosy kem dâu', 'banh-keo', 'gói', 8000, 6200),
    ('BK004', 'Bánh ống Oreo Wafer Roll 54g', 'banh-keo', 'hộp', 15000, 12000),
    ('BK005', 'Snack Oishi bắp ngọt', 'banh-keo', 'gói', 7000, 5500),
    ('BK006', 'Snack Oishi Pillows', 'banh-keo', 'gói', 10000, 8000),
    ('BK007', 'Kẹo Alpenliebe caramel hũ', 'banh-keo', 'hũ', 45000, 37000);

CREATE TEMP TABLE seed_receipt (batch int, days_ago int, supplier text) ON COMMIT DROP;
INSERT INTO seed_receipt VALUES
    (1, 75, 'Đại lý sỉ Hoàng Gia'),
    (2, 25, 'Nhà phân phối Thành Đạt'),
    (3, 3, 'Đại lý sữa Minh Phát');

CREATE TEMP TABLE seed_lot (code text, batch int, quantity int, expiry_in int) ON COMMIT DROP;
INSERT INTO seed_lot VALUES
    ('GV002', 1, 8, 400),
    ('GV006', 1, 15, 220),
    ('BK007', 1, 12, 280),
    ('MI001', 2, 120, 150),
    ('MI002', 2, 60, 150),
    ('MI003', 2, 40, 140),
    ('MI004', 2, 60, 160),
    ('MI005', 2, 6, 120),
    ('GV001', 2, 24, 420),
    ('GV003', 2, 30, 380),
    ('GV004', 2, 30, 360),
    ('GV005', 2, 40, 300),
    ('DU001', 2, 96, 330),
    ('DU002', 2, 48, 300),
    ('DU003', 2, 96, 270),
    ('DU004', 2, 12, 250),
    ('BK001', 2, 30, 180),
    ('BK002', 2, 25, 200),
    ('BK003', 2, 20, 9),
    ('BK004', 2, 5, 210),
    ('BK005', 2, 8, -3),
    ('BK006', 2, 40, 90),
    ('SUA001', 3, 36, 150),
    ('SUA002', 3, 36, 140),
    ('SUA003', 3, 20, 10),
    ('SUA004', 3, 96, 12),
    ('SUA005', 3, 10, 300),
    ('BK005', 3, 40, 120);

CREATE TEMP TABLE seed_tag (code text, tag text) ON COMMIT DROP;
INSERT INTO seed_tag VALUES
    ('MI001', 'BEST_SELLER'),
    ('DU003', 'BEST_SELLER'),
    ('SUA001', 'BEST_SELLER'),
    ('MI005', 'NEW'),
    ('BK004', 'NEW'),
    ('BK001', 'FEATURED');

INSERT INTO catalog.categories (createdat, updatedat, name, description, imagekey)
SELECT now(), now(), name, description, 'categories/seed/' || slug || '.jpg' FROM seed_category;

INSERT INTO catalog.products (createdat, updatedat, active, code, name, price, stockquantity, unit, categoryid, discountpercent)
SELECT now(), now(), true, p.code, p.name, p.price, (SELECT sum(l.quantity) FROM seed_lot l WHERE l.code = p.code), p.unit, c.id, 0
FROM seed_product p
JOIN seed_category s ON s.slug = p.slug
JOIN catalog.categories c ON c.name = s.name;

INSERT INTO catalog.product_images (createdat, updatedat, productid, objectkey, sortorder)
SELECT now(), now(), id, 'products/' || code || '/seed.jpg', 1 FROM catalog.products WHERE code IN (SELECT code FROM seed_product);

INSERT INTO catalog.product_tags (productid, tag)
SELECT p.id, t.tag FROM seed_tag t JOIN catalog.products p ON p.code = t.code;

INSERT INTO inventory.import_receipts (createdat, updatedat, code, suppliername, note, totalamount, createdby)
SELECT now() - make_interval(days => r.days_ago), now() - make_interval(days => r.days_ago),
       'PN' || to_char(current_date - r.days_ago, 'YYYYMMDD') || '-001', r.supplier, 'Dữ liệu mẫu',
       (SELECT sum(l.quantity * p.cost) FROM seed_lot l JOIN seed_product p ON p.code = l.code WHERE l.batch = r.batch),
       (SELECT min(id) FROM auth.users)
FROM seed_receipt r;

INSERT INTO inventory.import_receipt_items (createdat, updatedat, receiptid, productid, quantity, importprice, expirydate)
SELECT h.createdat, h.createdat, h.id, p.id, l.quantity, s.cost, current_date + l.expiry_in
FROM seed_lot l
JOIN seed_receipt r ON r.batch = l.batch
JOIN inventory.import_receipts h ON h.code = 'PN' || to_char(current_date - r.days_ago, 'YYYYMMDD') || '-001'
JOIN catalog.products p ON p.code = l.code
JOIN seed_product s ON s.code = l.code;

-- Mỗi dòng nhập là một lô trong kho
INSERT INTO inventory.stock_lots (createdat, updatedat, productid, receiptitemid, remainingquantity, importprice, expirydate)
SELECT createdat, createdat, productid, id, quantity, importprice, expirydate FROM inventory.import_receipt_items;
