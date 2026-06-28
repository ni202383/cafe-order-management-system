USE cafe_order_db;

SET FOREIGN_KEY_CHECKS = 0;
TRUNCATE TABLE inventory_records;
TRUNCATE TABLE order_items;
TRUNCATE TABLE orders;
TRUNCATE TABLE products;
TRUNCATE TABLE product_categories;
TRUNCATE TABLE users;
SET FOREIGN_KEY_CHECKS = 1;

INSERT INTO users (id, username, password_hash, display_name, role, status) VALUES
(1, 'admin', SHA2('admin123', 256), '店长', 'ADMIN', 'ACTIVE'),
(2, 'barista', SHA2('barista123', 256), '吧台店员', 'OPERATOR', 'ACTIVE');

INSERT INTO product_categories (id, name, description, sort_order) VALUES
(1, '咖啡', '意式咖啡、冷萃和风味拿铁', 10),
(2, '茶饮', '茶基底饮品和低糖饮品', 20),
(3, '轻食', '沙拉、可颂和贝果三明治', 30),
(4, '甜点', '蛋糕、提拉米苏和烘焙点心', 40);

INSERT INTO products
(id, category_id, name, description, price, image_url, stock_quantity, warning_threshold, status) VALUES
(1, 1, '经典拿铁', '双份浓缩搭配绵密奶泡，口感柔和。', 28.00, 'https://images.unsplash.com/photo-1541167760496-1628856ab772?auto=format&fit=crop&w=600&q=80', 38, 8, 'ON_SALE'),
(2, 1, '冰美式', '清爽低负担，适合午后提神。', 22.00, 'https://images.unsplash.com/photo-1517701604599-bb29b565090c?auto=format&fit=crop&w=600&q=80', 42, 8, 'ON_SALE'),
(3, 1, '生椰拿铁', '椰乳香气明显，入口顺滑。', 32.00, 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?auto=format&fit=crop&w=600&q=80', 6, 8, 'ON_SALE'),
(4, 1, '冷萃咖啡', '12小时低温萃取，酸度轻盈。', 30.00, 'https://images.unsplash.com/photo-1461023058943-07fcbe16d735?auto=format&fit=crop&w=600&q=80', 14, 6, 'ON_SALE'),
(5, 2, '抹茶拿铁', '抹茶粉和牛奶融合，甜度适中。', 29.00, 'https://images.unsplash.com/photo-1515823064-d6e0c04616a7?auto=format&fit=crop&w=600&q=80', 18, 6, 'ON_SALE'),
(6, 2, '柠檬红茶', '现切柠檬搭配锡兰红茶。', 24.00, 'https://images.unsplash.com/photo-1556679343-c7306c1976bc?auto=format&fit=crop&w=600&q=80', 26, 6, 'ON_SALE'),
(7, 2, '蜜桃乌龙', '清甜蜜桃香和乌龙茶底。', 26.00, 'https://images.unsplash.com/photo-1544787219-7f47ccb76574?auto=format&fit=crop&w=600&q=80', 22, 6, 'ON_SALE'),
(8, 3, '牛油果鸡胸沙拉', '牛油果、鸡胸肉和综合生菜。', 39.00, 'https://images.unsplash.com/photo-1512621776951-a57141f2eefd?auto=format&fit=crop&w=600&q=80', 9, 5, 'ON_SALE'),
(9, 3, '火腿芝士可颂', '酥脆可颂夹火腿和芝士。', 31.00, 'https://images.unsplash.com/photo-1555507036-ab1f4038808a?auto=format&fit=crop&w=600&q=80', 4, 5, 'ON_SALE'),
(10, 3, '贝果三明治', '贝果、炒蛋、生菜和烟熏火腿。', 34.00, 'https://images.unsplash.com/photo-1550507992-eb63ffee0847?auto=format&fit=crop&w=600&q=80', 12, 5, 'ON_SALE'),
(11, 4, '巴斯克蛋糕', '焦香外层和绵密芝士内馅。', 33.00, 'https://images.unsplash.com/photo-1565958011703-44f9829ba187?auto=format&fit=crop&w=600&q=80', 7, 4, 'ON_SALE'),
(12, 4, '提拉米苏', '咖啡酒香和马斯卡彭奶酪。', 35.00, 'https://images.unsplash.com/photo-1571877227200-a0d98ea607e9?auto=format&fit=crop&w=600&q=80', 3, 4, 'ON_SALE'),
(13, 4, '蓝莓麦芬', '蓝莓果粒和松软蛋糕体。', 18.00, 'https://images.unsplash.com/photo-1607958996333-41aef7caefaa?auto=format&fit=crop&w=600&q=80', 16, 5, 'ON_SALE');

INSERT INTO orders
(id, order_no, operator_id, customer_name, status, total_amount, payment_method, remark, created_at, updated_at) VALUES
(1, 'CF202606180001', 2, '林同学', 'COMPLETED', 60.00, 'WECHAT', '少冰', '2026-06-18 09:18:00', '2026-06-18 09:33:00'),
(2, 'CF202606180002', 2, '陈老师', 'READY', 73.00, 'ALIPAY', '蛋糕打包', '2026-06-18 10:05:00', '2026-06-18 10:20:00'),
(3, 'CF202606180003', 1, '到店顾客', 'PREPARING', 65.00, 'WECHAT', '可颂加热', '2026-06-18 11:26:00', '2026-06-18 11:30:00'),
(4, 'CF202606180004', 2, '王女士', 'PAID', 90.00, 'CARD', '不要吸管', '2026-06-18 12:08:00', '2026-06-18 12:08:00');

INSERT INTO order_items
(order_id, product_id, product_name, unit_price, quantity, line_amount) VALUES
(1, 1, '经典拿铁', 28.00, 1, 28.00),
(1, 3, '生椰拿铁', 32.00, 1, 32.00),
(2, 8, '牛油果鸡胸沙拉', 39.00, 1, 39.00),
(2, 10, '贝果三明治', 34.00, 1, 34.00),
(3, 9, '火腿芝士可颂', 31.00, 1, 31.00),
(3, 10, '贝果三明治', 34.00, 1, 34.00),
(4, 2, '冰美式', 22.00, 1, 22.00),
(4, 11, '巴斯克蛋糕', 33.00, 1, 33.00),
(4, 12, '提拉米苏', 35.00, 1, 35.00);

INSERT INTO inventory_records
(product_id, operator_id, change_type, quantity, before_quantity, after_quantity, reason, created_at) VALUES
(1, 1, 'IN', 40, 0, 40, '早班补货', '2026-06-18 08:12:00'),
(3, 1, 'OUT', 2, 8, 6, '订单出库', '2026-06-18 09:18:00'),
(8, 1, 'IN', 10, 0, 10, '轻食备货', '2026-06-18 08:30:00'),
(9, 2, 'OUT', 1, 5, 4, '订单出库', '2026-06-18 11:26:00'),
(12, 2, 'OUT', 1, 4, 3, '订单出库', '2026-06-18 12:08:00'),
(13, 1, 'ADJUST', 2, 14, 16, '盘点调整', '2026-06-18 13:20:00');
