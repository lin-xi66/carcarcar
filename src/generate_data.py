"""
百万级订单数据生成脚本 (Python + Faker)
针对 car_rental 数据库，生成 100 万条 rentorder 记录

使用方式：
  pip install faker pymysql
  python generate_data.py
"""

import random
import sys
from faker import Faker
from pymysql import connect, cursors
from datetime import datetime, timedelta

# ========== 数据库配置 ==========
DB_CONFIG = {
    "host": "localhost",
    "port": 3306,
    "user": "root",
    "password": "lxc02.12.",
    "database": "car_rental",
    "charset": "utf8mb4",
    "cursorclass": cursors.DictCursor,
}

# ========== 生成参数 ==========
TARGET_ORDERS = 1_000_000      # 目标订单数
BATCH_SIZE = 5000               # 每批插入行数

# Faker 配置（中文）
fake = Faker("zh_CN")
Faker.seed(42)   # 可重现


def get_conn():
    return connect(**DB_CONFIG, connect_timeout=10, read_timeout=300, write_timeout=300)


def get_existing_counts(conn):
    """获取当前各表数据量"""
    with conn.cursor() as cur:
        cur.execute("SELECT COUNT(*) AS cnt FROM `user`")
        user_cnt = cur.fetchone()["cnt"]
        cur.execute("SELECT COUNT(*) AS cnt FROM rentorder")
        order_cnt = cur.fetchone()["cnt"]
        cur.execute("SELECT MAX(id) AS mid FROM `user`")
        max_user_id = cur.fetchone()["mid"] or 0
        cur.execute("SELECT COUNT(*) AS cnt FROM car")
        car_cnt = cur.fetchone()["cnt"]
        cur.execute("SELECT COUNT(*) AS cnt FROM employee")
        emp_cnt = cur.fetchone()["cnt"]
        cur.execute("SELECT COUNT(*) AS cnt FROM branch")
        branch_cnt = cur.fetchone()["cnt"]
    return user_cnt, order_cnt, max_user_id, car_cnt, emp_cnt, branch_cnt


def generate_order_no(order_id: int, start_date: datetime) -> str:
    return f"RO{start_date.strftime('%Y%m%d')}{order_id:08d}"


def build_order_batch(batch_id: int, batch_size: int, start_order_id: int,
                      max_user_id: int, car_cnt: int, emp_cnt: int, branch_cnt: int):
    """构建一个批次的订单数据"""
    order_rows = []
    for i in range(batch_size):
        order_id = start_order_id + batch_id * batch_size + i

        user_id = random.randint(1, max_user_id)
        car_id = random.randint(1, max(car_cnt, 1))
        emp_id = random.randint(1, max(emp_cnt, 1))
        branch_id = random.randint(1, max(branch_cnt, 1))

        start_dt = fake.date_time_between(start_date="-28m", end_date="+1m")
        rent_days = random.randint(1, 30)
        end_dt = start_dt + timedelta(days=rent_days)

        daily_rate = random.randint(100, 1200)
        total_amount = round(daily_rate * rent_days + random.uniform(-50, 200), 2)

        # status: 1=待取车, 2=租赁中, 3=已还车, 4=已取消
        status = random.choices([1, 2, 3, 4], weights=[10, 20, 60, 10])[0]

        order_no = generate_order_no(order_id, start_dt)
        order_rows.append((
            order_id, order_no, user_id, car_id,
            emp_id, start_dt, end_dt, total_amount, status, branch_id
        ))

    return order_rows


def generate_return_records(conn, start_order_id: int, total_orders: int,
                            emp_cnt: int):
    """订单全部插入完成后，统一生成还车记录"""
    print(f"\n[STEP 2] 生成还车记录 ...")

    # 获取所有 status=3 的订单
    with conn.cursor() as cur:
        cur.execute(
            "SELECT id, emp_id, rent_end_time FROM rentorder "
            "WHERE id >= %s AND status = 3",
            (start_order_id,)
        )
        completed_orders = cur.fetchall()

    print(f"  找到 {len(completed_orders):,} 条已还车订单")

    BATCH = 5000
    return_sql = (
        "INSERT INTO returnrecord "
        "(id, order_id, emp_id, return_time, mileage, damage_fee, overdue_days) "
        "VALUES (%s,%s,%s,%s,%s,%s,%s)"
    )

    # 30% 概率生成还车记录
    selected = [o for o in completed_orders if random.random() < 0.3]
    print(f"  将生成 {len(selected):,} 条还车记录")

    inserted = 0
    for i in range(0, len(selected), BATCH):
        chunk = selected[i:i + BATCH]
        rows = []
        for o in chunk:
            return_dt = o["rent_end_time"] + timedelta(days=random.randint(0, 3))
            mileage = random.randint(50, 5000)
            damage_fee = round(random.uniform(0, 2000), 2) if random.random() < 0.1 else 0.00
            overdue_days = random.randint(0, 7) if random.random() < 0.15 else 0
            rows.append((None, o["id"], o["emp_id"], return_dt, mileage, damage_fee, overdue_days))

        with conn.cursor() as cur:
            cur.executemany(return_sql, rows)
        conn.commit()
        inserted += len(chunk)
        if inserted % 10000 == 0 or inserted >= len(selected):
            print(f"  还车记录: {inserted:,}/{len(selected):,}")

    return inserted


def main():
    print("=" * 60)
    print("  汽车租赁系统 - Python Faker 百万级数据生成")
    print("=" * 60)

    conn = get_conn()
    print("[OK] 数据库连接成功")

    user_cnt, order_cnt, max_user_id, car_cnt, emp_cnt, branch_cnt = get_existing_counts(conn)
    print(f"[INFO] 当前: user={user_cnt}, rentorder={order_cnt}, "
          f"car={car_cnt}, employee={emp_cnt}, branch={branch_cnt}")

    orders_to_insert = max(0, TARGET_ORDERS - order_cnt)
    if orders_to_insert == 0:
        print("[SKIP] 订单数量已达标。")
        # 即使订单达标，也可以生成还车记录
        conn.close()
        return

    print(f"\n[STEP 1] 插入 {orders_to_insert:,} 条订单 ...")
    start_order_id = order_cnt + 1
    t0 = datetime.now()

    # ---------- 关闭约束加速 ----------
    with conn.cursor() as cur:
        cur.execute("SET FOREIGN_KEY_CHECKS = 0")
        cur.execute("SET UNIQUE_CHECKS = 0")
        try:
            cur.execute("SET GLOBAL innodb_flush_log_at_trx_commit = 0")
        except Exception:
            pass
        try:
            cur.execute("SET GLOBAL sync_binlog = 0")
        except Exception:
            pass
    conn.commit()

    try:
        batch_count = (orders_to_insert + BATCH_SIZE - 1) // BATCH_SIZE
        inserted = 0

        order_sql = (
            "INSERT INTO rentorder "
            "(id, order_no, user_id, car_id, emp_id, "
            " rent_start_time, rent_end_time, total_amount, status, branch_id) "
            "VALUES (%s,%s,%s,%s,%s,%s,%s,%s,%s,%s)"
        )

        for batch_id in range(batch_count):
            batch_size = min(BATCH_SIZE, orders_to_insert - inserted)
            order_rows = build_order_batch(
                batch_id, batch_size, start_order_id,
                max_user_id, car_cnt, emp_cnt, branch_cnt
            )

            with conn.cursor() as cur:
                cur.executemany(order_sql, order_rows)
            conn.commit()

            inserted += batch_size
            elapsed = (datetime.now() - t0).total_seconds()
            speed = inserted / elapsed if elapsed > 0 else 0
            pct = inserted / orders_to_insert * 100
            print(f"  进度: {inserted:,}/{orders_to_insert:,} "
                  f"({pct:.1f}%) - {elapsed:.1f}s - {speed:.0f} rows/s")

    finally:
        # ---------- 恢复约束 ----------
        with conn.cursor() as cur:
            try:
                cur.execute("SET GLOBAL innodb_flush_log_at_trx_commit = 1")
            except Exception:
                pass
            try:
                cur.execute("SET GLOBAL sync_binlog = 1")
            except Exception:
                pass
            cur.execute("SET UNIQUE_CHECKS = 1")
            cur.execute("SET FOREIGN_KEY_CHECKS = 1")
        conn.commit()

    # 更新 AUTO_INCREMENT
    with conn.cursor() as cur:
        cur.execute(f"ALTER TABLE rentorder AUTO_INCREMENT = {start_order_id + orders_to_insert}")
    conn.commit()
    print(f"[OK] 订单插入完成，耗时 {((datetime.now() - t0).total_seconds()):.1f}s")

    # ========== STEP 2: 生成还车记录 ==========
    try:
        return_count = generate_return_records(conn, start_order_id, orders_to_insert, emp_cnt)
    except Exception as e:
        print(f"[WARN] 还车记录生成失败: {e}")
        return_count = 0

    # ---------- 验证 ----------
    print("\n[STEP 3] 验证数据 ...")
    with conn.cursor() as cur:
        cur.execute("SELECT COUNT(*) AS cnt FROM rentorder")
        final_orders = cur.fetchone()["cnt"]
        cur.execute("SELECT COUNT(*) AS cnt FROM returnrecord")
        final_returns = cur.fetchone()["cnt"]

    total_elapsed = (datetime.now() - t0).total_seconds()
    print("=" * 60)
    print(f"  完成！共耗时 {total_elapsed:.1f}s")
    print(f"  rentorder:    {final_orders:,} 条")
    print(f"  returnrecord: {final_returns:,} 条")
    print("=" * 60)
    conn.close()


if __name__ == "__main__":
    main()
