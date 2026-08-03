#!/usr/bin/env node

/**
 * code-edit-guard.mjs — 编辑代码时提案门禁
 *
 * 触发: PostToolUse hook (Edit / Write 工具)
 * 职责: 检查 openspec/changes/ 是否有活跃提案
 * 力度: 无提案时打印醒目的红色警告（事后提醒，hook 不能阻止工具执行）
 */

import { readdirSync, existsSync } from 'node:fs';
import { join, dirname, extname, basename } from 'node:path';
import { fileURLToPath } from 'node:url';

const __dirname = dirname(fileURLToPath(import.meta.url));
const root = join(__dirname, '..', '..');

// ── 解析 hook 输入（PostToolUse 通过参数传入 JSON） ──

let toolCall;
try {
  toolCall = JSON.parse(process.argv[2] || '{}');
} catch {
  process.exit(0);
}

const toolName = toolCall.tool_name;
if (toolName !== 'Edit' && toolName !== 'Write') process.exit(0);

const input = typeof toolCall.input === 'string'
  ? JSON.parse(toolCall.input || '{}')
  : (toolCall.input || {});

const filePath = input.file_path || input.path || input.notebook_path || '';
if (!filePath) process.exit(0);

// ── 排除非代码文件 ──

const codeExtensions = ['.java', '.vue', '.xml', '.js', '.ts'];
const configExtensions = ['.yml', '.yaml', '.sql', '.properties'];
const ext = extname(filePath).toLowerCase();
const isCodeFile = codeExtensions.includes(ext);
const isConfigFile = configExtensions.includes(ext);
if (!isCodeFile && !isConfigFile) process.exit(0);

// 排除白名单目录/文件
const excludedPrefixes = [
  'todolist.md', '.claude/', 'memory/', 'openspec/',
  'dist/', 'node_modules/', '.git/', 'wiki/', 'requirement/', 'reference/',
];
const normalizedPath = filePath.replace(root + '/', '');
if (excludedPrefixes.some(e => normalizedPath.startsWith(e))) process.exit(0);

// ── 检查活跃提案 ──

const changesDir = join(root, 'openspec', 'changes');
let activeProposals = [];
if (existsSync(changesDir)) {
  activeProposals = readdirSync(changesDir, { withFileTypes: true })
    .filter(d => d.isDirectory() && d.name !== 'archive' && !d.name.startsWith('.'))
    .map(d => d.name);
}

// 有提案 → 静默通过
if (activeProposals.length > 0) process.exit(0);

// ── 配置文件：弱提醒 ──

if (isConfigFile) {
  console.log('');
  console.log(`  ⚠️  编辑配置文件: ${normalizedPath}`);
  console.log('  openspec/changes/ 下无活跃提案 — 可跳过，但建议记录功能配置变更');
  console.log('');
  process.exit(0);
}

// ── 代码文件：强告警 ──

const fileDisplay = normalizedPath.length > 51
  ? normalizedPath.slice(0, 49) + '..'
  : normalizedPath;

console.log('');
console.log('╔══════════════════════════════════════════════════════════════════╗');
console.log('║                                                                  ║');
console.log('║  🚫 层3 变更提案门禁                                              ║');
console.log('║                                                                  ║');
console.log(`║  刚编辑了: ${fileDisplay}`.padEnd(68) + '║');
console.log('║                                                                  ║');
console.log('║  openspec/changes/ 下无活跃变更提案。                              ║');
console.log('║  请先运行: /opsx:propose <change-name>                            ║');
console.log('║                                                                  ║');
console.log('║  例外（无需提案可跳过）:                                           ║');
console.log('║   · 单文件小修小改 (< 50 行)                                      ║');
console.log('║   · todolist.md / memory/ / .claude/ 下的文件                     ║');
console.log('║   · 紧急 bug 修复 (用户明确说跳过流程)                             ║');
console.log('║                                                                  ║');
console.log('╚══════════════════════════════════════════════════════════════════╝');
console.log('');
