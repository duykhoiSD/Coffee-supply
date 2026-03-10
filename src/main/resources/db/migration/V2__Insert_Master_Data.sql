-- V2__Insert_Master_Data.sql
-- Cấu hình Dữ liệu F&B gốc (Dữ liệu Audit sẽ tự nhận Default 'SYSTEM')

INSERT INTO categories (id, parent_id, name, slug, is_topping, status) VALUES
('a0000000-0000-0000-0000-000000000001', NULL, 'Cà Phê Pha Máy', 'ca-phe-pha-may', FALSE, 'ACTIVE'),
('a0000000-0000-0000-0000-000000000002', NULL, 'Topping Ngon', 'topping-ngon', TRUE, 'ACTIVE');

INSERT INTO products (id, category_id, name, slug, description, has_variants, status) VALUES
('b0000000-0000-0000-0000-000000000001', 'a0000000-0000-0000-0000-000000000001', 'Cà Phê Latte', 'ca-phe-latte', 'Latte chuẩn vị Ý', TRUE, 'ACTIVE'),
('b0000000-0000-0000-0000-000000000002', 'a0000000-0000-0000-0000-000000000002', 'Trân Châu Trắng', 'tran-chau-trang', 'Trân châu giòn', FALSE, 'ACTIVE');

INSERT INTO product_variants (id, product_id, sku, name, price, is_default, status) VALUES
('c0000000-0000-0000-0000-000000000001', 'b0000000-0000-0000-0000-000000000001', 'LATTE-HOT-M', 'Size M Nóng', 45000.00, TRUE, 'ACTIVE'),
('c0000000-0000-0000-0000-000000000002', 'b0000000-0000-0000-0000-000000000001', 'LATTE-HOT-L', 'Size L Nóng', 55000.00, FALSE, 'ACTIVE'),
('c0000000-0000-0000-0000-000000000003', 'b0000000-0000-0000-0000-000000000002', 'TC-TRANG', 'Phần Tiêu Chuẩn', 10000.00, TRUE, 'ACTIVE');

INSERT INTO ingredients (id, sku, name, base_unit, status) VALUES
('d0000000-0000-0000-0000-000000000001', 'ING-MILK-01', 'Sữa Tươi Thanh Trùng', 'ml', 'ACTIVE'),
('d0000000-0000-0000-0000-000000000002', 'ING-BEAN-ARA', 'Hạt Cà Phê Arabica', 'shot', 'ACTIVE');

INSERT INTO variant_ingredients (variant_id, ingredient_id, quantity) VALUES
('c0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000001', 150.000),
('c0000000-0000-0000-0000-000000000001', 'd0000000-0000-0000-0000-000000000002', 1.000),
('c0000000-0000-0000-0000-000000000002', 'd0000000-0000-0000-0000-000000000001', 200.000),
('c0000000-0000-0000-0000-000000000002', 'd0000000-0000-0000-0000-000000000002', 2.000);

INSERT INTO product_addons (product_id, addon_product_id, max_quantity) VALUES
('b0000000-0000-0000-0000-000000000001', 'b0000000-0000-0000-0000-000000000002', 2);

REFRESH MATERIALIZED VIEW CONCURRENTLY mv_pos_menu_catalog;