USE cafe_order_db;

SELECT 'users' AS metric, COUNT(*) AS value FROM users
UNION ALL SELECT 'categories', COUNT(*) FROM product_categories
UNION ALL SELECT 'products', COUNT(*) FROM products
UNION ALL SELECT 'orders', COUNT(*) FROM orders
UNION ALL SELECT 'order_items', COUNT(*) FROM order_items
UNION ALL SELECT 'inventory_records', COUNT(*) FROM inventory_records;

SELECT
  p.name,
  p.stock_quantity,
  p.warning_threshold
FROM products p
WHERE p.stock_quantity <= p.warning_threshold
ORDER BY p.stock_quantity ASC, p.name ASC;

SELECT
  o.order_no,
  o.status,
  o.total_amount AS header_total,
  SUM(oi.line_amount) AS item_total
FROM orders o
JOIN order_items oi ON oi.order_id = o.id
GROUP BY o.id, o.order_no, o.status, o.total_amount
ORDER BY o.id;

SELECT
  DATE(o.created_at) AS sale_date,
  COUNT(*) AS order_count,
  SUM(o.total_amount) AS revenue
FROM orders o
WHERE o.status <> 'CANCELLED'
GROUP BY DATE(o.created_at)
ORDER BY sale_date;
