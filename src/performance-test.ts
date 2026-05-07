/**
 * API 性能测试脚本
 * 针对汽车租赁系统的关键接口进行：
 * 1. 单请求响应时间测试（冷启动 + 热启动）
 * 2. 并发压力测试（不同并发级别）
 * 3. 索引优化前后对比
 *
 * 使用方式：npx tsx src/performance-test.ts
 */

const BASE_URL = 'http://localhost:8080/api';

interface TestResult {
  url: string;
  label: string;
  minMs: number;
  maxMs: number;
  avgMs: number;
  p50Ms: number;
  p95Ms: number;
  p99Ms: number;
  totalMs: number;
  requests: number;
  successCount: number;
  errorCount: number;
  qps: number;
}

// 延迟函数
function sleep(ms: number): Promise<void> {
  return new Promise(resolve => setTimeout(resolve, ms));
}

// 执行单次请求并计时
async function singleRequest(url: string): Promise<{ ok: boolean; status: number; time: number }> {
  const start = performance.now();
  try {
    const res = await fetch(url);
    const time = performance.now() - start;
    return { ok: res.ok, status: res.status, time };
  } catch (e) {
    const time = performance.now() - start;
    return { ok: false, status: 0, time };
  }
}

// 单接口性能测试
async function testEndpoint(
  url: string,
  label: string,
  rounds: number = 50
): Promise<TestResult> {
  console.log(`  测试: ${label}`);
  console.log(`  URL:  ${url}`);
  console.log(`  次数: ${rounds}`);

  const times: number[] = [];
  let successCount = 0;
  let errorCount = 0;

  // 预热 3 次
  for (let i = 0; i < 3; i++) {
    await singleRequest(url);
  }

  const totalStart = performance.now();

  for (let i = 0; i < rounds; i++) {
    const result = await singleRequest(url);
    times.push(result.time);
    if (result.ok) successCount++;
    else errorCount++;
    // 每次间隔 50ms 避免过于激进
    await sleep(50);
  }

  const totalMs = performance.now() - totalStart;
  times.sort((a, b) => a - b);

  return {
    url,
    label,
    minMs: times[0],
    maxMs: times[times.length - 1],
    avgMs: times.reduce((s, t) => s + t, 0) / times.length,
    p50Ms: times[Math.floor(times.length * 0.50)],
    p95Ms: times[Math.floor(times.length * 0.95)],
    p99Ms: times[Math.floor(times.length * 0.99)],
    totalMs,
    requests: rounds,
    successCount,
    errorCount,
    qps: (rounds / totalMs) * 1000,
  };
}

// 并发测试
async function concurrentTest(
  url: string,
  label: string,
  concurrency: number,
  rounds: number = 100
): Promise<TestResult> {
  console.log(`  并发测试: ${label}`);
  console.log(`  URL: ${url}`);
  console.log(`  并发数: ${concurrency}, 总请求: ${rounds}`);

  const times: number[] = [];
  let successCount = 0;
  let errorCount = 0;
  let completed = 0;

  const totalStart = performance.now();

  // 分批发送
  const batches = Math.ceil(rounds / concurrency);
  for (let b = 0; b < batches; b++) {
    const batchSize = Math.min(concurrency, rounds - completed);
    const promises: Promise<{ ok: boolean; time: number }>[] = [];

    for (let i = 0; i < batchSize; i++) {
      promises.push(
        (async () => {
          const start = performance.now();
          try {
            const res = await fetch(url);
            const time = performance.now() - start;
            return { ok: res.ok, time };
          } catch {
            const time = performance.now() - start;
            return { ok: false, time };
          }
        })()
      );
    }

    const results = await Promise.all(promises);
    for (const r of results) {
      times.push(r.time);
      if (r.ok) successCount++;
      else errorCount++;
      completed++;
    }

    // 批次间短暂间隔
    if (b < batches - 1) await sleep(200);
  }

  const totalMs = performance.now() - totalStart;
  times.sort((a, b) => a - b);

  return {
    url,
    label,
    minMs: times[0],
    maxMs: times[times.length - 1],
    avgMs: times.reduce((s, t) => s + t, 0) / times.length,
    p50Ms: times[Math.floor(times.length * 0.50)],
    p95Ms: times[Math.floor(times.length * 0.95)],
    p99Ms: times[Math.floor(times.length * 0.99)],
    totalMs,
    requests: rounds,
    successCount,
    errorCount,
    qps: (rounds / totalMs) * 1000,
  };
}

// 打印结果表格
function printResults(results: TestResult[]): string {
  const lines: string[] = [];
  lines.push('');
  lines.push('┌────────────────────────────────────────────────────────────────────────────────────────────────────────────────────────┐');
  lines.push('│                                                            性能测试报告                                                            │');
  lines.push('├──────────────────────┬──────────┬──────────┬──────────┬──────────┬──────────┬──────────┬──────────┬──────────┤');
  lines.push('│ 接口                 │ 最小(ms) │ 平均(ms) │ P50(ms)  │ P95(ms)  │ P99(ms)  │ 最大(ms) │ QPS      │ 成功率   │');
  lines.push('├──────────────────────┼──────────┼──────────┼──────────┼──────────┼──────────┼──────────┼──────────┼──────────┤');

  for (const r of results) {
    const label = r.label.padEnd(20);
    const successRate = ((r.successCount / r.requests) * 100).toFixed(1) + '%';
    lines.push(
      `│ ${label} │ ${r.minMs.toFixed(0).padStart(8)} │ ${r.avgMs.toFixed(0).padStart(8)} │ ${r.p50Ms.toFixed(0).padStart(8)} │ ${r.p95Ms.toFixed(0).padStart(8)} │ ${r.p99Ms.toFixed(0).padStart(8)} │ ${r.maxMs.toFixed(0).padStart(8)} │ ${r.qps.toFixed(1).padStart(8)} │ ${successRate.padStart(8)} │`
    );
  }

  lines.push('└──────────────────────┴──────────┴──────────┴──────────┴──────────┴──────────┴──────────┴──────────┴──────────┘');
  lines.push('');
  return lines.join('\n');
}

async function runAllTests(phase: string): Promise<TestResult[]> {
  const results: TestResult[] = [];

  console.log(`\n${'='.repeat(60)}`);
  console.log(`  ${phase}`);
  console.log('='.repeat(60));

  // ====== 1. 基础接口测试 ======
  console.log('\n--- 1. 基础接口单次响应时间 (50次) ---');

  results.push(await testEndpoint(
    `${BASE_URL}/cars`,
    '车辆列表',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/cars/1`,
    '车辆详情(主键查询)',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/cars/popular?limit=10`,
    '热门车辆(关联查询)',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/users/1/profile`,
    '用户信息',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/orders/user/1`,
    '用户订单(关联+子查询)',
    50
  ));

  // ====== 2. 管理端核心接口 ======
  console.log('\n--- 2. 管理端核心接口 (50次) ---');

  results.push(await testEndpoint(
    `${BASE_URL}/orders/manager/list?page=1&size=10`,
    '订单列表-分页(三表JOIN)',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/orders/manager/list?page=50&size=10&status=3`,
    '订单列表-条件筛选',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/orders/search?phone=13800138001`,
    '订单搜索(手机号)',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/manager/dashboard/stats`,
    '仪表盘统计(COUNT+SUM)',
    50
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/orders/status?status=2`,
    '按状态查订单(三表JOIN)',
    50
  ));

  // ====== 3. 复杂聚合查询 ======
  console.log('\n--- 3. 复杂聚合查询 (30次) ---');

  results.push(await testEndpoint(
    `${BASE_URL}/manager/dashboard/revenue`,
    '今日营收(SUM+DATE过滤)',
    30
  ));

  results.push(await testEndpoint(
    `${BASE_URL}/orders/employee/my-records?employeeId=2&page=1&size=50`,
    '员工订单(EXISTS子查询)',
    30
  ));

  // ====== 4. 并发压力测试 ======
  console.log('\n--- 4. 并发压力测试 ---');

  results.push(await concurrentTest(
    `${BASE_URL}/cars`,
    '并发-车辆列表(10并发)',
    10, 100
  ));

  results.push(await concurrentTest(
    `${BASE_URL}/orders/manager/list?page=1&size=10`,
    '并发-订单列表(10并发)',
    10, 100
  ));

  results.push(await concurrentTest(
    `${BASE_URL}/orders/manager/list?page=1&size=10`,
    '并发-订单列表(50并发)',
    50, 200
  ));

  results.push(await concurrentTest(
    `${BASE_URL}/orders/manager/list?page=1&size=10`,
    '并发-订单列表(100并发)',
    100, 300
  ));

  results.push(await concurrentTest(
    `${BASE_URL}/manager/dashboard/stats`,
    '并发-仪表盘(50并发)',
    50, 200
  ));

  return results;
}

async function main() {
  console.log('='.repeat(60));
  console.log('  汽车租赁系统 - API 性能测试工具');
  console.log('='.repeat(60));
  console.log(`  目标: ${BASE_URL}`);
  console.log(`  时间: ${new Date().toLocaleString()}`);

  // 检查服务是否可用
  console.log('\n[CHECK] 检查后端服务...');
  const healthCheck = await singleRequest(`${BASE_URL}/health`);
  if (!healthCheck.ok) {
    console.log('[WARN] 健康检查失败，但继续执行测试...');
    console.log(`  状态码: ${healthCheck.status}, 耗时: ${healthCheck.time.toFixed(0)}ms`);
  } else {
    console.log(`[OK] 服务正常运行 (${healthCheck.time.toFixed(0)}ms)`);
  }

  // 阶段1: 当前状态测试（优化前）
  const beforeResults = await runAllTests('[ 阶段1: 优化前基线测试 ]');
  const beforeReport = printResults(beforeResults);
  console.log(beforeReport);

  console.log('\n[INFO] 优化前测试完成。');
  console.log('[INFO] 如果需要执行优化后的对比测试，请先应用索引优化，然后重新运行。');
  console.log('[INFO] 优化 SQL: 参考 src/index-optimization.sql');

  // 输出 JSON 格式结果供 HTML 报告使用
  const summary = {
    timestamp: new Date().toISOString(),
    phase: '优化前基线测试',
    baseUrl: BASE_URL,
    results: beforeResults.map(r => ({
      label: r.label,
      minMs: +r.minMs.toFixed(2),
      maxMs: +r.maxMs.toFixed(2),
      avgMs: +r.avgMs.toFixed(2),
      p50Ms: +r.p50Ms.toFixed(2),
      p95Ms: +r.p95Ms.toFixed(2),
      p99Ms: +r.p99Ms.toFixed(2),
      qps: +r.qps.toFixed(2),
      successRate: +((r.successCount / r.requests) * 100).toFixed(1),
      requests: r.requests,
      errors: r.errorCount,
    })),
  };

  // 将结果写入 JSON 文件
  const fs = await import('fs');
  fs.writeFileSync(
    'C:/Users/27722/Desktop/database_homework-test1/test-results-before.json',
    JSON.stringify(summary, null, 2)
  );
  console.log('[OK] 测试结果已保存到 test-results-before.json');
}

main().catch(err => {
  console.error('[ERROR]', err);
  process.exit(1);
});
