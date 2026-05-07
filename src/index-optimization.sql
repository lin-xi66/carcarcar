-- ============================================================
-- 索引优化方案
-- 针对 itheima 汽车租赁数据库，在百万级数据场景下的索引优化
-- ============================================================

-- 优化前先查看当前索引情况
SHOW INDEX FROM rentorder;
SHOW INDEX FROM returnrecord;
SHOW INDEX FROM car;
SHOW INDEX FROM `user`;

-- ============================================================
-- 1. rentorder 表索引优化
-- ============================================================

-- 当前已有索引:
--   PRIMARY KEY (id)
--   UNIQUE KEY uk_order_no (order_no)
--   KEY idx_user (user_id)
--   KEY idx_car (car_id)
--   KEY idx_emp (emp_id)
--   KEY idx_order_status (status)
--   KEY idx_order_branch (branch_id)

-- 问题分析:
--   - selectAll 接口 ORDER BY rent_start_time DESC 但无该列索引
--   - selectByUserId 接口 WHERE user_id + ORDER BY rent_start_time DESC，无复合索引
--   - getTodayRevenue WHERE DATE(rent_start_time) = CURDATE()，日期函数导致索引失效
--   - getDailyOrderTrend GROUP BY DATE(rent_start_time)，同样日期函数问题
--   - selectEmployeeCompletedOrders 有 WHERE emp_id + ORDER BY rent_end_time DESC

-- 优化方案:

-- 1.1 复合索引: 用户订单查询 (user_id + rent_start_time)
-- 影响: selectByUserId 接口
CREATE INDEX idx_user_renttime ON rentorder(user_id, rent_start_time DESC);

-- 1.2 复合索引: 状态查询 + 时间排序 (status + rent_start_time)
-- 影响: selectByStatus, selectAll
CREATE INDEX idx_status_renttime ON rentorder(status, rent_start_time DESC);

-- 1.3 复合索引: 员工订单查询 (emp_id + status + rent_end_time)
-- 影响: selectEmployeeCompletedOrders
CREATE INDEX idx_emp_status_endtime ON rentorder(emp_id, status, rent_end_time DESC);

-- 1.4 复合索引: 订单管理列表 (status + user_id + car_id) 覆盖常见筛选
-- 影响: selectAll
CREATE INDEX idx_status_user_car ON rentorder(status, user_id, car_id);

-- 1.5 函数索引: 日期范围查询 (MySQL 8.0+)
-- 注意: 需要 MySQL 8.0.13+ 支持，解决 DATE() 函数导致索引失效
-- 影响: getTodayRevenue, getOrdersByDate, getDailyOrderTrend
CREATE INDEX idx_rent_date ON rentorder((DATE(rent_start_time)));

-- 1.6 复合索引: 月度统计 (rent_start_time + status + total_amount) 覆盖月度统计查询
-- 影响: getMonthlyOrdersStats, getRentalTrendDailyData 等
CREATE INDEX idx_time_status_amount ON rentorder(rent_start_time, status, total_amount);


-- ============================================================
-- 2. returnrecord 表索引优化
-- ============================================================

-- 当前已有索引:
--   PRIMARY KEY (id)
--   UNIQUE KEY uk_order_record (order_id)
--   KEY idx_emp_record (emp_id)

-- 问题分析:
--   - selectReturnRecords ORDER BY return_time DESC 无索引
--   - selectEmployeeReturnRecords WHERE emp_id + ORDER BY return_time DESC 无复合索引

-- 优化方案:

-- 2.1 复合索引: 员工还车记录查询
CREATE INDEX idx_emp_returntime ON returnrecord(emp_id, return_time DESC);


-- ============================================================
-- 3. car 表索引优化
-- ============================================================

-- 当前已有索引:
--   PRIMARY KEY (id)
--   UNIQUE KEY uk_plate (plate_number)

-- 问题分析:
--   - selectPopularCars JOIN rentorder ON car_id + rent_start_time 条件
--   - 无 car_type、status 的单列索引（过滤条件常用）

-- 优化方案:

-- 3.1 索引: 车型筛选
CREATE INDEX idx_car_type ON car(car_type);

-- 3.2 索引: 车辆状态筛选
CREATE INDEX idx_car_status ON car(status);


-- ============================================================
-- 4. user 表索引优化
-- ============================================================

-- 当前已有索引:
--   PRIMARY KEY (id)
--   UNIQUE KEY uk_phone (phone)
--   UNIQUE KEY uk_id_card (id_card)

-- 问题分析:
--   - selectManagerUserList LEFT JOIN rentorder 并 GROUP BY user.id
--   - 用户名/手机号 LIKE 模糊查询无法用索引

-- 优化方案:
-- user 表索引已较充分，主要优化 JOIN 涉及的 order 表索引


-- ============================================================
-- 5. 执行计划验证（优化后检查）
-- ============================================================

-- 5.1 验证用户订单查询是否命中复合索引
EXPLAIN
SELECT r.id, r.order_no, c.brand, c.model
FROM rentorder r
LEFT JOIN car c ON c.id = r.car_id
WHERE r.user_id = 1
ORDER BY r.rent_start_time DESC;

-- 5.2 验证订单管理列表查询
EXPLAIN
SELECT r.id, r.order_no, c.brand, u.username
FROM rentorder r
LEFT JOIN car c ON c.id = r.car_id
LEFT JOIN `user` u ON u.id = r.user_id
WHERE r.status = 3
ORDER BY r.rent_start_time DESC
LIMIT 0, 10;

-- 5.3 验证仪表盘统计查询
EXPLAIN
SELECT
  COUNT(*) as total,
  SUM(CASE WHEN status = 1 THEN 1 ELSE 0 END) as pending,
  SUM(CASE WHEN status = 2 THEN 1 ELSE 0 END) as active,
  SUM(CASE WHEN status = 3 THEN 1 ELSE 0 END) as completed
FROM rentorder;

-- 5.4 验证今日营收查询
EXPLAIN
SELECT IFNULL(SUM(total_amount), 0) as revenue
FROM rentorder
WHERE DATE(rent_start_time) = CURDATE()
  AND status IN (2, 3);

-- 5.5 验证热门车辆查询
EXPLAIN
SELECT
  c.id, c.brand, c.model, COUNT(r.id) as rent_count
FROM car c
LEFT JOIN rentorder r ON r.car_id = c.id
  AND r.rent_start_time >= DATE_SUB(NOW(), INTERVAL 7 DAY)
GROUP BY c.id
ORDER BY rent_count DESC
LIMIT 10;

-- 5.6 验证月度客户统计（最复杂的查询之一）
EXPLAIN
SELECT
  (SELECT COUNT(DISTINCT r.user_id) FROM rentorder r
   WHERE DATE(r.rent_start_time) BETWEEN '2026-04-01' AND '2026-04-30') as all,
  (SELECT COUNT(*) FROM (
      SELECT r.user_id, MIN(DATE(r.rent_start_time)) AS first_date
      FROM rentorder r GROUP BY r.user_id
  ) t WHERE t.first_date BETWEEN '2026-04-01' AND '2026-04-30') as new;
