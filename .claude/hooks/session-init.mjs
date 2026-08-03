#!/usr/bin/env node

/**
 * session-init.mjs — 会话启动状态播报
 *
 * 触发: SessionStart hook
 * 职责: 解析 todolist.md → 播报当前阶段 + 活跃提案 + 下一步指引
 * 力度: 方向灯（不阻塞，纯信息）
 */

import { readFileSync, readdirSync, existsSync } from 'node:fs';
import { join, dirname } from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = dirname(fileURLToPath(import.meta.url));
const root = join(__dirname, '..', '..');

// ── 工具函数 ──

function read(path) {
  try { return readFileSync(path, 'utf-8'); } catch { return null; }
}

function isActiveProposal(dirName) {
  return dirName !== 'archive' && !dirName.startsWith('.');
}

// ── 1. 解析 todolist.md ──

const todolistPath = join(root, 'todolist.md');
const todolistContent = read(todolistPath);

if (!todolistContent) {
  console.log('');
  console.log('┌──────────────────────────────────────────────────────────────────┐');
  console.log('│                                                                  │');
  console.log('│   📋 未找到 todolist.md                                          │');
  console.log('│                                                                  │');
  console.log('│   要开始新功能吗？还是继续之前的工作？                               │');
  console.log('│   新功能: /opsx:propose <change-name>                              │');
  console.log('│                                                                  │');
  console.log('└──────────────────────────────────────────────────────────────────┘');
  console.log('');
  process.exit(0);
}

// 解析阶段追踪
const lines = todolistContent.split('\n');
let currentLayer = -1;
let currentLayerText = '';
const phases = [];

for (const line of lines) {
  const match = line.match(/-\s*\[([x ])\]\s*(层\d)/);
  if (match) {
    const done = match[1] === 'x';
    const label = line.replace(/-\s*\[[x ]\]\s*/, '').trim();
    phases.push({ done, label, raw: line });
    if (line.includes('← 当前')) {
      currentLayer = phases.length;
      currentLayerText = label;
    }
  }
}

// ── 2. 解析 openspec/changes/ ──

const changesDir = join(root, 'openspec', 'changes');
let activeProposals = [];
if (existsSync(changesDir)) {
  activeProposals = readdirSync(changesDir, { withFileTypes: true })
    .filter(d => d.isDirectory() && isActiveProposal(d.name))
    .map(d => d.name);
}

// ── 3. 解析 P0 任务 ──

const tasks = [];
let inP0 = false;
for (const line of lines) {
  if (line.includes('P0') && line.includes('任务')) { inP0 = true; continue; }
  if (line.includes('P1') && line.includes('任务')) { inP0 = false; continue; }
  if (line.startsWith('##') && !line.includes('P0')) { inP0 = false; continue; }
  if (inP0) {
    const m = line.match(/-\s*\[([x ])\]\s*(.+)/);
    if (m) {
      tasks.push({ done: m[1] === 'x', text: m[2].trim() });
    }
  }
}

// ── 4. 标题 ──

const titleMatch = /^#\s+(.+)/m;
const title = (todolistContent.match(titleMatch) || [])[1] || '当前变更';

// ── 5. 输出 ──

// 全部完成的情况
const allDone = phases.length > 0 && phases.every(p => p.done);

if (allDone && tasks.length === 0) {
  console.log('');
  console.log('┌──────────────────────────────────────────────────────────────────┐');
  console.log('│                                                                  │');
  console.log('│   📋 全部完成 — 等待新任务                                        │');
  console.log('│                                                                  │');
  console.log('│   收到新任务后:                                                   │');
  console.log('│     1. /opsx:propose <change-name>                               │');
  console.log('│     2. brainstorming → writing-plans → TDD                       │');
  console.log('│                                                                  │');
  console.log('└──────────────────────────────────────────────────────────────────┘');
  console.log('');
  process.exit(0);
}

if (allDone) {
  // 阶段全完成但还有 P0 任务 — 异常状态
  // pass through to normal output
}

console.log('');
console.log('┌──────────────────────────────────────────────────────────────────┐');
console.log(`│                                                                  │`);
console.log(`│   📋 ${trimTo(title, 60)}`.padEnd(68) + '│');

// 阶段进度
const phaseLines = [];
for (let i = 0; i < phases.length; i++) {
  const p = phases[i];
  const check = p.done ? '✅' : (currentLayer === i + 1 ? '◉' : '○');
  const marker = currentLayer === i + 1 ? ' ← 当前' : '';
  phaseLines.push(`│   ${check} ${trimTo(p.label.replace(' ← 当前', ''), 55)}${marker}`);
}

if (phaseLines.length <= 5) {
  console.log('│                                                                  │');
  for (const line of phaseLines) {
    console.log(line.padEnd(68) + '│');
  }
} else {
  // 太多层，只显示当前层前后
  console.log('│                                                                  │');
  const currentIdx = currentLayer - 1;
  const start = Math.max(0, Math.min(currentIdx, phases.length - 5));
  const end = Math.min(phases.length, start + 5);
  if (start > 0) console.log(`│   ... (${start} 层已跳过)`.padEnd(69) + '│');
  for (let i = start; i < end; i++) {
    const p = phases[i];
    const check = p.done ? '✅' : (currentLayer === i + 1 ? '◉' : '○');
    const marker = currentLayer === i + 1 ? ' ← 当前' : '';
    console.log(`│   ${check} ${trimTo(p.label.replace(' ← 当前', ''), 55)}${marker}`.padEnd(68) + '│');
  }
  if (end < phases.length) console.log(`│   ... (${phases.length - end} 层剩余)`.padEnd(69) + '│');
}

// 活跃提案
console.log('│                                                                  │');
if (activeProposals.length === 0) {
  console.log('│   📝 活跃提案: 0 个                                              │');
  if (currentLayer >= 3) {
    console.log('│   ⚠️  编辑代码前，必须先 /opsx:propose                           │');
  }
} else {
  console.log(`│   📝 活跃提案: ${activeProposals.length} 个`.padEnd(69) + '│');
  for (const name of activeProposals) {
    console.log(`│      ▸ ${trimTo(name, 58)}`.padEnd(69) + '│');
  }
}

// P0 任务
if (tasks.length > 0) {
  console.log('│                                                                  │');
  console.log(`│   📋 P0 任务 (${tasks.filter(t => t.done).length}/${tasks.length})`.padEnd(69) + '│');
  const pendingTasks = tasks.filter(t => !t.done);
  const displayTasks = pendingTasks.length > 0 ? pendingTasks : tasks;
  for (let i = 0; i < Math.min(displayTasks.length, 5); i++) {
    const t = displayTasks[i];
    const icon = t.done ? '✅' : '○';
    console.log(`│      ${icon} ${trimTo(t.text, 56)}`.padEnd(69) + '│');
  }
  if (pendingTasks.length > 5) {
    console.log(`│      ... 还有 ${pendingTasks.length - 5} 个`.padEnd(69) + '│');
  }
}

// 当前约束（根据 currentLayer）
console.log('│                                                                  │');
console.log('│   🔒 当前约束                                                    │');

if (currentLayer <= 3) {
  console.log('│      层3门禁: 无活跃提案时禁止编辑代码文件                         │');
}
if (currentLayer === 5) {
  console.log('│      层5门禁: 计划审核通过前禁止进入层6                            │');
  console.log('│      需运行: /plan-ceo-review + /plan-eng-review + grill-with-docs│');
}
if (currentLayer === 6) {
  console.log('│      层6 TDD: 写实现代码前必须先加载 TDD skill                     │');
  console.log('│      层3门禁: 活跃提案必须就位                                     │');
}
if (currentLayer === 8) {
  console.log('│      层8: arch-gate → /review → /cso（按适用性）                  │');
  console.log('│      层8: 提交前 7 项检查全通过才能 commit                         │');
}

console.log('│                                                                  │');
console.log('│   💡 下一步                                                     │');

// 给出具体下一步指引
let nextStep = '';
if (!allDone && currentLayer > 0) {
  const undonePhase = phases.find(p => !p.done);
  if (undonePhase) {
    if (undonePhase.label.includes('层3')) {
      nextStep = '运行 /opsx:propose <change-name>';
    } else if (undonePhase.label.includes('层4')) {
      nextStep = '运行 superpowers:brainstorming';
    } else if (undonePhase.label.includes('层5')) {
      nextStep = '运行 superpowers:writing-plans';
    } else if (undonePhase.label.includes('层6')) {
      if (activeProposals.length === 0) {
        nextStep = '先 /opsx:propose，再加载 TDD skill 开始编码';
      } else {
        nextStep = '加载 TDD skill → 按 todolist 逐个 [ ] 任务推进';
      }
    } else if (undonePhase.label.includes('层7')) {
      nextStep = '运行 gstack:/browse 验证浏览器效果';
    } else if (undonePhase.label.includes('层8')) {
      nextStep = '运行 arch-gate → /review → /cso → 提交前 7 项检查';
    } else if (undonePhase.label.includes('层9')) {
      nextStep = '运行 /ship → /opsx:archive';
    }
  }
}

if (tasks.some(t => !t.done)) {
  const firstPending = tasks.find(t => !t.done);
  if (firstPending && activeProposals.length > 0 && currentLayer <= 6) {
    nextStep = `实现: ${trimTo(firstPending.text, 50)}`;
  }
}

console.log(`│      ${trimTo(nextStep, 58)}`.padEnd(69) + '│');
console.log('│                                                                  │');
console.log('└──────────────────────────────────────────────────────────────────┘');
console.log('');

// ── 辅助 ──

function trimTo(s, max) {
  if (!s) return '';
  return s.length > max ? s.slice(0, max - 2) + '..' : s;
}
