#!/usr/bin/env node

// 检查 superpowers + gstack + openspec-cn CLI 是否可用
// 缺失时打印安装命令，用户可以在 Claude Code 中直接运行

import { existsSync } from 'node:fs';
import { homedir } from 'node:os';
import { join } from 'node:path';
import { execSync } from 'node:child_process';

const homeDir = homedir();
const skillsDir = join(homeDir, '.claude', 'skills');
const pluginsDir = join(homeDir, '.claude', 'plugins', 'cache');

// --- 工具检查函数 --- //

function hasCommand(cmd) {
  try { execSync(`which ${cmd}`, { stdio: 'ignore' }); return true; } catch { return false; }
}

// superpowers — 本地安装（.claude/skills/superpowers）或插件缓存
const spPaths = [
  join('.claude', 'skills', 'superpowers'),
  join(pluginsDir, 'superpowers-marketplace'),
  join(skillsDir, 'superpowers'),
];
const spInstalled = spPaths.some(p => existsSync(p));

// gstack — vendored 本地安装（.claude/skills/gstack）或全局 skills/plugins
const gsPaths = [
  join('.claude', 'skills', 'gstack'),
  join(skillsDir, 'gstack'),
  join(pluginsDir, 'gstack-marketplace'),
];
const gsInstalled = gsPaths.some(p => existsSync(p));

// OpenSpec — openspec-cn CLI（由 nvm 全局安装的 npm 包）
const opPaths = [
  join(homeDir, '.npm-global', 'node_modules', '@fission-ai', 'openspec'),
  join(homeDir, 'node_modules', '@fission-ai', 'openspec'),
];
const opInstalled = hasCommand('openspec-cn') || opPaths.some(p => existsSync(p));

const required = [];
if (!spInstalled) required.push({
  name: 'superpowers',
  installCmd: 'claude plugin install superpowers@superpowers-marketplace',
  desc: '大脑 — brainstorming / writing-plans / TDD / verification / debugging',
});
if (!gsInstalled) required.push({
  name: 'gstack',
  installCmd: 'claude plugin marketplace add gstack && claude plugin install gstack',
  desc: '手脚 — /office-hours / /browse / /qa / /review / /cso / /ship',
});
if (!opInstalled) required.push({
  name: 'OpenSpec',
  installCmd: 'npm install -g @fission-ai/openspec@latest',
  desc: '规范 — /opsx:propose / /opsx:archive 命令依赖 openspec-cn CLI',
});

if (required.length === 0) {
  process.exit(0);
}

console.log('');
console.log('══════════════════════════════════════════════');
console.log('  🚀 Create Vibe Workflow — 依赖检测');
console.log('══════════════════════════════════════════════');
console.log('');
console.log('❌ 缺少以下组件（工作流无法正常运行）：');
console.log('');
for (const dep of required) {
  console.log(`  📦 ${dep.name} — ${dep.desc}`);
  console.log(`     安装: ${dep.installCmd}`);
  console.log('');
}
console.log('  请在终端中运行上面的安装命令。');
console.log('  安装后重启 Claude Code 即可启用完整工作流。');
console.log('');
console.log('══════════════════════════════════════════════');
console.log('');
