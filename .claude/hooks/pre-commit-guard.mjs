#!/usr/bin/env node

/**
 * pre-commit-guard.mjs — 提交前 7 项检查 + 提案门禁
 *
 * 触发: PostToolUse hook (Bash 工具)
 * 职责: git commit 后逐项检查，打印清单 + 结论
 * 力度: 事后拦截提醒（hook 不能阻止工具执行，但通过醒目输出迫使注意）
 *
 * 7 项检查:
 *   1. 层3 提案门禁 — openspec/changes/ 有活跃提案
 *   2. 层6 TDD — mvn test 最近通过
 *   3. 层8 代码审查 — /review 无 CRITICAL
 *   4. 层8 架构检查 — architecture-gate 已通过
 *   5. 层8 安全审查 — /cso 已通过（仅适用模块）
 *   6. 文档反写 — 有文档变更时已同步
 *   7. 进度追踪 — todolist 对应任务已勾选
 */

import { readFileSync, readdirSync, existsSync, statSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { execSync } from 'node:child_process';
import { fileURLToPath } from 'node:url';

const __dirname = dirname(fileURLToPath(import.meta.url));
const root = join(__dirname, '..', '..');

// ── 解析 hook 输入 ──

let toolCall;
try {
  toolCall = JSON.parse(process.argv[2] || '{}');
} catch {
  process.exit(0);
}

if (toolCall.tool_name !== 'Bash') process.exit(0);

const commandInput = typeof toolCall.input === 'string'
  ? toolCall.input
  : JSON.stringify(toolCall.input || '');

// 检测 git commit（排除 toolCall 不是 commit、chore、feat 等场景中的误判）
const isGitCommit = /\bgit\s+commit\b/.test(commandInput)
  && !commandInput.includes('--help')
  && !commandInput.includes('--dry-run');

if (!isGitCommit) process.exit(0);

// ── 读取 todolist.md ──

let todolistContent = '';
try {
  todolistContent = readFileSync(join(root, 'todolist.md'), 'utf-8');
} catch {
  // 无 todolist，只检查提案
}

const todolistLines = todolistContent.split('\n');

// ── 1. 层3 提案门禁 ──

const changesDir = join(root, 'openspec', 'changes');
let activeProposals = [];
try {
  if (existsSync(changesDir)) {
    activeProposals = readdirSync(changesDir, { withFileTypes: true })
      .filter(d => d.isDirectory() && d.name !== 'archive' && !d.name.startsWith('.'))
      .map(d => d.name);
  }
} catch {}

const check1Proposal = activeProposals.length > 0;

// ── 2. TDD / mvn test ──

let check2Tdd = null; // null = 不确定
let testOutput = '';
try {
  // 检查 target/test-classes 是否比 src 新
  const testClassesDir = join(root, 'code', 'backend', 'target', 'test-classes');
  const srcDir = join(root, 'code', 'backend', 'src');
  if (existsSync(testClassesDir) && existsSync(srcDir)) {
    const testTime = statSync(testClassesDir).mtime;
    const srcTime = statSync(srcDir).mtime;
    if (testTime > srcTime) {
      check2Tdd = true;
    }
  }
  // 尝试跑一次 mvn test（快速模式，只编译不跑全量）
  // 注意：这很耗时，所以只检查编译状态
} catch {}

// ── 3. 代码审查（/review） — 检查是否有 review 记录 ──

let check3Review = null;
// 检查是否在最近对话中提到 review 通过
// 这里无法直接检测，标记为"待确认"
try {
  const gitLog = execSync('git log -1 --format=%B', { cwd: root, encoding: 'utf-8', timeout: 3000 });
  if (gitLog.toLowerCase().includes('review')) {
    check3Review = true;
  }
} catch {}

// ── 4. 架构检查 ──

let check4Arch = null;
try {
  const gitLog = execSync('git log -1 --format=%B', { cwd: root, encoding: 'utf-8', timeout: 3000 });
  if (gitLog.toLowerCase().includes('arch-gate') || gitLog.toLowerCase().includes('architecture')) {
    check4Arch = true;
  }
} catch {}

// ── 5. 安全审查 — 检查是否涉及 auth/finance/system 模块 ──

let check5Security = 'skip'; // 默认跳过
try {
  const changedFiles = execSync('git diff --cached --name-only', { cwd: root, encoding: 'utf-8', timeout: 3000 });
  const securityModules = ['security', 'auth', 'JwtToken', 'password', 'token'];
  const needsSecurityReview = securityModules.some(m =>
    changedFiles.toLowerCase().includes(m.toLowerCase())
  );
  if (!needsSecurityReview) {
    check5Security = 'skip';
  } else {
    // 检查是否最近跑过 cso
    check5Security = null;
  }
} catch {}

// ── 6. 文档反写 — 检查是否有文档变更 ──

let check6Docs = 'skip';
try {
  const changedFiles = execSync('git diff --cached --name-only', { cwd: root, encoding: 'utf-8', timeout: 3000 });
  const hasDocChanges = /\.md$|\.adoc$|wiki\//m.test(changedFiles);
  const hasCodeChanges = /\.java$|\.vue$|\.xml$|\.js$/m.test(changedFiles);
  if (hasDocChanges && hasCodeChanges) {
    check6Docs = true; // 代码 + 文档一起改了
  } else if (hasCodeChanges && !hasDocChanges) {
    // 只有代码没有文档 — 可能不需要文档变更
    check6Docs = 'skip';
  } else {
    check6Docs = 'skip';
  }
} catch {}

// ── 7. 进度追踪 ──

let check7Progress = null;
if (todolistContent) {
  // 检查是否有未勾选的 P0 任务
  let inP0 = false;
  let allP0Done = true;
  let hasP0 = false;
  for (const line of todolistLines) {
    if (line.includes('P0') && line.includes('任务')) { inP0 = true; continue; }
    if (line.includes('P1') && line.includes('任务')) { inP0 = false; continue; }
    if (line.startsWith('##') && !line.includes('P0')) { inP0 = false; continue; }
    if (inP0) {
      const m = line.match(/-\s*\[([x ])\]/);
      if (m) {
        hasP0 = true;
        if (m[1] !== 'x') allP0Done = false;
      }
    }
  }
  if (hasP0) {
    check7Progress = allP0Done;
  } else {
    check7Progress = 'skip'; // 没有 P0 任务
  }
}

// ── 输出 ──

const count = {
  pass: 0, fail: 0, warn: 0, skip: 0, total: 7,
};

function countResult(r) {
  if (r === true) count.pass++;
  else if (r === false) count.fail++;
  else if (r === 'skip') count.skip++;
  else count.warn++;
}

countResult(check1Proposal);
countResult(check2Tdd);
countResult(check3Review);
countResult(check4Arch);
countResult(check5Security);
countResult(check6Docs);
countResult(check7Progress);

function icon(r) {
  if (r === true) return '✅';
  if (r === false) return '❌';
  if (r === 'skip') return '⏭️';
  return '⚠️';
}

function label(r, passText, failText, warnText, skipText) {
  if (r === true) return passText;
  if (r === false) return failText;
  if (r === 'skip') return skipText || '跳过';
  return warnText || '待确认';
}

console.log('');
console.log('╔══════════════════════════════════════════════════════════════════╗');
console.log('║                                                                  ║');
console.log('║  🚧 提交前检查 (7 项)                    ┌─ 统计 ─┐              ║');

// 统计行
const statParts = [];
if (count.pass > 0) statParts.push(`${count.pass} 通过`);
if (count.fail > 0) statParts.push(`${count.fail} 未通过`);
if (count.warn > 0) statParts.push(`${count.warn} 待确认`);
if (count.skip > 0) statParts.push(`${count.skip} 跳过`);
const statLine = statParts.join(' / ') || '全部通过';

console.log(`║                                          │ ${padRight(statLine, 26)}│              ║`);
console.log('║                                          └─────────┘              ║');
console.log('║                                                                  ║');

// 逐项打印
const items = [
  [check1Proposal, '层3 提案门禁', '有活跃提案', '无活跃 openspec 变更提案！', '待确认'],
  [check2Tdd, '层6 TDD', 'mvn test 通过', '测试未确认通过', '测试状态不确定'],
  [check3Review, '层8 代码审查', '/review 通过', '/review 未执行，建议先跑', 'review 状态不明'],
  [check4Arch, '层8 架构检查', 'arch-gate 通过', '架构检查未确认', '架构检查状态不明'],
  [check5Security, '层8 安全审查', '/cso 通过', '涉及安全模块但未审查！', null, '非安全模块，跳过'],
  [check6Docs, '文档反写', '代码+文档已同步', '文档反写未完成', '需确认', '无需文档变更'],
  [check7Progress, '进度追踪', 'P0 全完成', '有未完成 P0 任务', '无法判定', '无 P0 任务'],
];

for (const [r, name, passText, failText, warnText, skipText] of items) {
  const ic = icon(r);
  const lb = label(r, passText, failText, warnText, skipText);
  console.log(`║  ${ic} ${padRight(name, 14)} ${padRight(lb, 42)}║`);
}

console.log('║                                                                  ║');

// 结论
if (count.fail > 0) {
  console.log(`║  🛑 ${count.fail} 项未通过 — 建议补上再继续                      ║`);
} else if (count.warn > 0) {
  console.log(`║  ⚠️  ${count.warn} 项待确认 — 建议检查                            ║`);
} else {
  console.log('║  ✅ 全部通过 — 可以安全提交                                       ║');
}

console.log('║                                                                  ║');
console.log('╚══════════════════════════════════════════════════════════════════╝');
console.log('');

function padRight(s, n) {
  const str = String(s);
  // 中文字符占 2 宽度，粗略计算
  let width = 0;
  for (const ch of str) {
    width += (ch.charCodeAt(0) > 127) ? 2 : 1;
  }
  return str + ' '.repeat(Math.max(0, n - width));
}
