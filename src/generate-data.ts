/**
 * 百万级数据生成脚本
 * 针对 itheima 数据库（汽车租赁系统）批量生成测试数据
 * - user 表：扩充至 100,000 条
 * - user_account 表：同步生成
 * - rentorder 表：扩充至 1,000,000 条
 * - returnrecord 表：约 30% 订单有还车记录
 *
 * 使用方式：npx tsx src/generate-data.ts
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

// ====== 配置参数 ======
const TARGET_USERS = 100_000;       // 目标用户数（含已有的 ~30 条）
const TARGET_ORDERS = 1_000_000;    // 目标订单数（含已有的 50 条）
const BATCH_SIZE = 5000;            // 每批插入数量
const RETURN_RECORD_RATIO = 0.3;    // 还车记录比例

// 现有数据范围
const EXISTING_USER_COUNT = 30;
const EXISTING_ORDER_COUNT = 50;
const EXISTING_EMPLOYEE_COUNT = 8;
const EXISTING_CAR_COUNT = 20;
const EXISTING_BRANCH_COUNT = 8;

const surnames = ['赵','钱','孙','李','周','吴','郑','王','冯','陈','褚','卫','蒋','沈','韩','杨','朱','秦','许','何','吕','施','张','孔','曹','严','华','金','魏','陶','姜','戚','谢','邹','柏','水','窦','章','苏','潘','葛','范','彭','鲁','韦','昌','马','苗','凤','花','方','俞','任','袁','柳','唐','罗','薛','雷','贺','倪','汤','滕','殷','罗','毕','郝','邬','安','常','乐','于','时','傅','卞','齐','康','伍','余','元','卜','顾','孟','黄','和','穆','萧','尹','姚','邵','湛','汪','祁','毛','禹','狄','米','贝','明','臧','计','成','戴','宋','茅','庞','熊','纪','舒','屈','项','祝','董','梁','杜','阮','蓝','闵','席','季','麻','强','路','童','詹','邱','骆','夏','蔡','田','樊','胡','凌','霍','虞','万','支','柯','管','卢','莫','经','房','裘','缪','干','解','应','宗','丁','宣','贲','邓','郁','单','杭','洪','包','诸','左','石','崔','吉','钮','龚','程','嵇','邢','滑','裴','陆','荣','翁','荀','羊','於','惠','甄','麴','加','封','芮','羿','储','靳','汲','邴','糜','松','井','段','富','巫','乌','焦','巴','弓','牧','隗','山','谷','车','侯','宓','蓬','全','郗','班','仰','秋','仲','伊','宫','宁','仇','栾','暴','甘','钭','厉','戎','祖','武','符','刘','景','詹','束','龙','叶','幸','司','韶','郜','黎','蓟','薄','印','宿','白','怀','蒲','邰','从','鄂','索','咸','籍','赖','卓','蔺','屠','蒙','池','乔','阴','郁','胥','能','苍','双','闻','莘','党','翟','谭','贡','劳','逄','姬','申','扶','堵','冉','宰','郦','雍','璩','桑','桂','濮','牛','寿','通','边','扈','燕','冀','郏','浦','尚','农','温','别','庄','晏','柴','瞿','阎','充','慕','连','茹','习','宦','艾','鱼','容','向','古','易','慎','戈','廖','庾','终','暨','居','衡','步','都','耿','满','弘','匡','国','文','寇','广','禄','阙','东','欧','殳','沃','利','蔚','越','夔','隆','师','巩','厍','聂','晁','勾','敖','融','冷','訾','辛','阚','那','简','饶','空','曾','毋','沙','乜','养','鞠','须','丰','巢','关','蒯','相','查','后','荆','红','游','竺','权','逯','盖','益','桓','公'];
const maleNames = ['伟','刚','勇','毅','俊','峰','强','军','平','保','东','文','辉','力','明','永','健','世','广','志','义','兴','良','海','山','仁','波','宁','贵','福','生','龙','元','全','国','胜','学','祥','才','发','武','新','利','清','飞','彬','富','顺','信','子','杰','涛','昌','成','康','星','光','天','达','安','岩','中','茂','进','林','有','坚','和','彪','博','诚','先','敬','震','振','壮','会','思','群','豪','心','邦','承','乐','绍','功','松','善','厚','庆','磊','民','友','裕','河','哲','江','超','浩','亮','政','谦','亨','奇','固','之','轮','翰','朗','伯','宏','言','若','鸣','朋','斌','梁','栋','维','启','克','伦','翔','旭','鹏','泽','晨','辰','士','建','家','致','树','炎','德','行','时','泰','盛','雄','琛','钧','冠','策','腾','楠','榕','风','航','弘'];
const femaleNames = ['秀','娟','英','华','慧','巧','美','娜','静','淑','惠','珠','翠','雅','芝','玉','萍','红','娥','玲','芬','芳','燕','彩','春','菊','兰','凤','洁','梅','琳','素','云','莲','真','环','雪','荣','爱','妹','霞','香','月','莺','媛','艳','瑞','凡','佳','嘉','琼','桂','娣','叶','璧','璐','娅','琦','晶','妍','茜','秋','珊','莎','锦','黛','青','倩','婷','姣','婉','娴','瑾','颖','露','瑶','怡','婵','雁','蓓','纨','仪','荷','丹','蓉','眉','君','琴','蕊','薇','菁','梦','岚','苑','婕','馨','瑗','琰','韵','融','园','艺','咏','卿','聪','澜','纯','毓','悦','昭','冰','爽','琬','茗','羽','希','宁','欣','飘','育','滢','馥','筠','柔','竹','霭','凝','晓','欢','霄','枫','芸','菲','寒','伊','亚','宜','可','姬','舒','影','荔','枝','思','丽'];
const cities = ['北京','上海','广州','深圳','成都','杭州','武汉','南京','重庆','西安','天津','苏州','郑州','长沙','东莞','沈阳','青岛','合肥','佛山','宁波'];

function randomPick<T>(arr: T[]): T {
  return arr[Math.floor(Math.random() * arr.length)];
}

function randomInt(min: number, max: number): number {
  return Math.floor(Math.random() * (max - min + 1)) + min;
}

function randomDate(start: Date, end: Date): Date {
  return new Date(start.getTime() + Math.random() * (end.getTime() - start.getTime()));
}

function generatePhone(): string {
  const prefixes = ['130','131','132','133','134','135','136','137','138','139',
                    '150','151','152','153','155','156','157','158','159',
                    '170','171','172','173','175','176','177','178',
                    '180','181','182','183','184','185','186','187','188','189'];
  return randomPick(prefixes) + String(randomInt(10000000, 99999999));
}

function generateIdCard(): string {
  const areaCodes = ['110101','310101','440106','440305','510107','330106','420102','320102','500103','610102'];
  let id = randomPick(areaCodes);
  const year = randomInt(1960, 2002);
  const month = String(randomInt(1, 12)).padStart(2, '0');
  const day = String(randomInt(1, 28)).padStart(2, '0');
  id += `${year}${month}${day}`;
  id += String(randomInt(100, 999));
  // 校验码
  const weights = [7,9,10,5,8,4,2,1,6,3,7,9,10,5,8,4,2];
  const checks = '10X98765432';
  let sum = 0;
  for (let i = 0; i < 17; i++) sum += parseInt(id[i]) * weights[i];
  id += checks[sum % 11];
  return id;
}

function generateDriverLicense(): string {
  const prefixes = ['A','B','C','D','E','F'];
  return randomPick(prefixes) + String(Date.now()) + String(randomInt(1000, 9999));
}

async function main() {
  console.log('='.repeat(60));
  console.log('  汽车租赁系统 - 百万级测试数据生成工具');
  console.log('='.repeat(60));

  const conn = await mysql.createConnection(DB_CONFIG);
  console.log('[OK] 数据库连接成功');

  // ====== 检查当前数据量 ======
  const [userRows] = await conn.query('SELECT COUNT(*) as cnt FROM `user`');
  const [orderRows] = await conn.query('SELECT COUNT(*) as cnt FROM rentorder');
  const currentUsers = (userRows as any)[0].cnt;
  const currentOrders = (orderRows as any)[0].cnt;
  console.log(`[INFO] 当前用户数: ${currentUsers}, 订单数: ${currentOrders}`);

  const usersToInsert = Math.max(0, TARGET_USERS - currentUsers);
  const ordersToInsert = Math.max(0, TARGET_ORDERS - currentOrders);

  // ====== 第一步：生成用户数据 ======
  if (usersToInsert > 0) {
    console.log(`\n[STEP 1] 生成 ${usersToInsert.toLocaleString()} 条用户数据...`);
    const startUserId = currentUsers + 1;
    let inserted = 0;
    const t0 = Date.now();

    // 准备 user_account 批量数据
    for (let batch = 0; batch * BATCH_SIZE < usersToInsert; batch++) {
      const batchStart = startUserId + batch * BATCH_SIZE;
      const batchEnd = Math.min(batchStart + BATCH_SIZE - 1, startUserId + usersToInsert - 1);
      const batchSize = batchEnd - batchStart + 1;

      const users: any[][] = [];
      const accounts: any[][] = [];

      for (let i = 0; i < batchSize; i++) {
        const userId = batchStart + i;
        const isMale = Math.random() > 0.5;
        const surname = randomPick(surnames);
        const givenName = isMale ? randomPick(maleNames) + (Math.random() > 0.5 ? randomPick(maleNames) : '') : randomPick(femaleNames) + (Math.random() > 0.5 ? randomPick(femaleNames) : '');
        const username = surname + givenName;
        const phone = generatePhone();
        const idCard = generateIdCard();
        const city = randomPick(cities);
        const createTime = randomDate(new Date('2024-01-01'), new Date('2026-05-01'));

        users.push([userId, username, phone, idCard, `驾照${String(userId).padStart(8,'0')}`, createTime]);

        accounts.push([null, userId, `user_${userId}`, 'e10adc3949bb59abbe56e057f20f883e', null]); // 密码123456的md5
      }

      await conn.query(
        'INSERT INTO `user` (id, username, phone, id_card, driver_license, create_time) VALUES ?',
        [users]
      );
      await conn.query(
        'ALTER TABLE `user_account` DISABLE KEYS; INSERT INTO `user_account` (id, user_id, login_account, login_password, privilege) VALUES ?; ALTER TABLE `user_account` ENABLE KEYS;',
        [accounts]
      );

      inserted += batchSize;
      if (inserted % 10000 === 0 || inserted >= usersToInsert) {
        const elapsed = ((Date.now() - t0) / 1000).toFixed(1);
        const speed = Math.round(inserted / (Date.now() - t0) * 1000);
        console.log(`  进度: ${inserted.toLocaleString()}/${usersToInsert.toLocaleString()} (${(inserted/usersToInsert*100).toFixed(1)}%) - ${elapsed}s - ${speed} rows/s`);
      }
    }

    // 更新 AUTO_INCREMENT
    await conn.query(`ALTER TABLE \`user\` AUTO_INCREMENT = ${startUserId + usersToInsert}`);
    console.log(`[OK] 用户数据生成完成，耗时 ${((Date.now() - t0)/1000).toFixed(1)}s`);
  } else {
    console.log('[SKIP] 用户数量已达标，跳过');
  }

  // ====== 第二步：生成订单数据 ======
  if (ordersToInsert > 0) {
    console.log(`\n[STEP 2] 生成 ${ordersToInsert.toLocaleString()} 条订单数据...`);

    // 获取实际用户数和ID范围
    const [maxUserRow] = await conn.query('SELECT MAX(id) as maxId FROM `user`');
    const maxUserId = (maxUserRow as any)[0].maxId || EXISTING_USER_COUNT;

    const startOrderId = currentOrders + 1;
    let inserted = 0;
    const t0 = Date.now();
    let returnRecords: any[][] = [];

    // 关闭外键检查以加速插入
    await conn.query('SET FOREIGN_KEY_CHECKS = 0');
    await conn.query('SET UNIQUE_CHECKS = 0');
    await conn.query('SET AUTOCOMMIT = 0');

    for (let batch = 0; batch * BATCH_SIZE < ordersToInsert; batch++) {
      const batchStart = startOrderId + batch * BATCH_SIZE;
      const batchEnd = Math.min(batchStart + BATCH_SIZE - 1, startOrderId + ordersToInsert - 1);
      const batchSize = batchEnd - batchStart + 1;

      const orders: any[][] = [];

      for (let i = 0; i < batchSize; i++) {
        const orderId = batchStart + i;
        const userId = randomInt(1, maxUserId);
        const carId = randomInt(1, EXISTING_CAR_COUNT);
        const empId = randomInt(1, EXISTING_EMPLOYEE_COUNT);
        const branchId = randomInt(1, EXISTING_BRANCH_COUNT);
        const status = Math.random() < 0.5 ? 3 : (Math.random() < 0.6 ? 2 : 1);

        // 随机生成 2024-01 ~ 2026-05 之间的租赁时间
        const startDate = randomDate(new Date('2024-01-01'), new Date('2026-05-01'));
        const rentDays = randomInt(1, 15);
        const endDate = new Date(startDate.getTime() + rentDays * 86400000);
        const dailyRent = randomInt(200, 1000);
        const totalAmount = (dailyRent * rentDays).toFixed(2);

        // 生成订单号: RO + 日期 + 序号
        const dateStr = startDate.toISOString().slice(0, 10).replace(/-/g, '');
        const orderNo = `RO${dateStr}${String(orderId).padStart(6, '0')}`;

        orders.push([orderId, orderNo, userId, carId, empId, startDate, endDate, totalAmount, status, branchId]);

        // 30% 的订单生成还车记录
        if (status === 3 && Math.random() < RETURN_RECORD_RATIO) {
          const mileage = randomInt(50, 5000);
          const damageFee = Math.random() > 0.9 ? randomInt(100, 2000) : 0;
          const overdueDays = Math.random() > 0.85 ? randomInt(1, 7) : 0;
          const returnTime = new Date(endDate.getTime() + randomInt(0, overdueDays + 1) * 86400000);
          returnRecords.push([null, orderId, empId, returnTime, mileage, damageFee, overdueDays]);
        }
      }

      await conn.query(
        'INSERT INTO rentorder (id, order_no, user_id, car_id, emp_id, rent_start_time, rent_end_time, total_amount, status, branch_id) VALUES ?',
        [orders]
      );

      // 定期提交
      if (returnRecords.length >= BATCH_SIZE) {
        await conn.query(
          'INSERT INTO returnrecord (id, order_id, emp_id, return_time, mileage, damage_fee, overdue_days) VALUES ?',
          [returnRecords]
        );
        returnRecords = [];
      }

      await conn.commit();
      inserted += batchSize;

      if (inserted % 50000 === 0 || inserted >= ordersToInsert) {
        const elapsed = ((Date.now() - t0) / 1000).toFixed(1);
        const speed = Math.round(inserted / (Date.now() - t0) * 1000);
        console.log(`  进度: ${inserted.toLocaleString()}/${ordersToInsert.toLocaleString()} (${(inserted/ordersToInsert*100).toFixed(1)}%) - ${elapsed}s - ${speed} rows/s`);
      }
    }

    // 插入剩余还车记录
    if (returnRecords.length > 0) {
      await conn.query(
        'INSERT INTO returnrecord (id, order_id, emp_id, return_time, mileage, damage_fee, overdue_days) VALUES ?',
        [returnRecords]
      );
    }

    await conn.query('SET AUTOCOMMIT = 1');
    await conn.query('SET UNIQUE_CHECKS = 1');
    await conn.query('SET FOREIGN_KEY_CHECKS = 1');

    // 更新 AUTO_INCREMENT
    await conn.query(`ALTER TABLE rentorder AUTO_INCREMENT = ${startOrderId + ordersToInsert}`);
    console.log(`[OK] 订单数据生成完成，耗时 ${((Date.now() - t0)/1000).toFixed(1)}s`);
  } else {
    console.log('[SKIP] 订单数量已达标，跳过');
  }

  // ====== 第三步：验证结果 ======
  console.log('\n[STEP 3] 验证数据...');
  const [finalUsers] = await conn.query('SELECT COUNT(*) as cnt FROM `user`');
  const [finalOrders] = await conn.query('SELECT COUNT(*) as cnt FROM rentorder');
  const [finalReturns] = await conn.query('SELECT COUNT(*) as cnt FROM returnrecord');
  const [finalAccounts] = await conn.query('SELECT COUNT(*) as cnt FROM user_account');

  console.log('\n' + '='.repeat(60));
  console.log('  数据生成完成 - 最终统计');
  console.log('='.repeat(60));
  console.log(`  用户表 (user):         ${(finalUsers as any)[0].cnt.toLocaleString()} 条`);
  console.log(`  用户账号 (user_account): ${(finalAccounts as any)[0].cnt.toLocaleString()} 条`);
  console.log(`  订单表 (rentorder):    ${(finalOrders as any)[0].cnt.toLocaleString()} 条`);
  console.log(`  还车记录 (returnrecord): ${(finalReturns as any)[0].cnt.toLocaleString()} 条`);
  console.log('='.repeat(60));

  await conn.end();
}

main().catch(err => {
  console.error('[ERROR]', err);
  process.exit(1);
});
