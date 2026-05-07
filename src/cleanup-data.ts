/**
 * 清理测试数据脚本
 * 恢复到原始数据状态（保留基础数据）
 *
 * 使用方式：npx tsx src/cleanup-data.ts
 */

import mysql from 'mysql2/promise';

const DB_CONFIG = {
  host: 'localhost',
  port: 3306,
  user: 'root',
  password: 'lxc02.12.',
  database: 'car_rental',
  charset: 'utf8mb4',
};

async function main() {
  console.log('='.repeat(60));
  console.log('  清理测试数据 - 恢复原始数据');
  console.log('='.repeat(60));

  const conn = await mysql.createConnection(DB_CONFIG);
  console.log('[OK] 数据库连接成功');

  await conn.query('SET FOREIGN_KEY_CHECKS = 0');

  // 删除测试生成的数据（保留原始 ID <= 30 的用户和 ID <= 50 的订单）
  console.log('\n[1] 清理 returnrecord...');
  const [rr] = await conn.query('DELETE FROM returnrecord WHERE order_id > 50');
  console.log(`  删除 ${(rr as any).affectedRows} 条`);

  console.log('[2] 清理 rentorder...');
  const [ro] = await conn.query('DELETE FROM rentorder WHERE id > 50');
  console.log(`  删除 ${(ro as any).affectedRows} 条`);

  console.log('[3] 清理 user_account...');
  const [ua] = await conn.query("DELETE FROM user_account WHERE user_id > 30");
  console.log(`  删除 ${(ua as any).affectedRows} 条`);

  console.log('[4] 清理 user...');
  const [us] = await conn.query('DELETE FROM `user` WHERE id > 30');
  console.log(`  删除 ${(us as any).affectedRows} 条`);

  await conn.query('SET FOREIGN_KEY_CHECKS = 1');

  // 重置 AUTO_INCREMENT
  await conn.query('ALTER TABLE rentorder AUTO_INCREMENT = 51');
  await conn.query('ALTER TABLE `user` AUTO_INCREMENT = 31');

  // 验证
  const [users] = await conn.query('SELECT COUNT(*) as cnt FROM `user`');
  const [orders] = await conn.query('SELECT COUNT(*) as cnt FROM rentorder');
  console.log('\n[OK] 清理完成');
  console.log(`  用户: ${(users as any)[0].cnt} 条`);
  console.log(`  订单: ${(orders as any)[0].cnt} 条`);

  await conn.end();
}

main().catch(err => {
  console.error('[ERROR]', err);
  process.exit(1);
});
