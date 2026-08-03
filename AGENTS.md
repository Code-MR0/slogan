# AGENTS.md — AI 协作入口

> 本文件是 AI 协作的导航枢纽。所有详细规则和流程定义委托到 `.claude/rules/` 目录。

## 快速启动

每次对话开始时，AI 必须：
1. 读 `CLAUDE.md` — 开工铁律 + 核心原则
2. 读 `todolist.md` — 检查当前阶段，从该阶段开始

## 规则索引

所有行为规则位于 `.claude/rules/`：

| 文件 | 内容 |
|------|------|
| [development-workflow.md](.claude/rules/development-workflow.md) | 9 层开发工作流 + 路由裁决表 + 门禁规则 + 会话恢复 |
| [agents.md](.claude/rules/agents.md) | Agent 编排：可用 Agent 列表 + 自动触发规则 + 并行执行 |
| [git-workflow.md](.claude/rules/git-workflow.md) | Git 工作流：commit 格式 + 粒度规范 + 分支策略 |
| [coding-style.md](.claude/rules/coding-style.md) | 编码风格规范 |
| [security.md](.claude/rules/security.md) | 安全规范 |
| [testing.md](.claude/rules/testing.md) | 测试规范 |
| [memory.md](.claude/rules/memory.md) | 记忆系统：读写规则 + 索引维护 |
| [hooks.md](.claude/rules/hooks.md) | 自动化钩子配置 |
| [patterns.md](.claude/rules/patterns.md) | 项目设计模式 |
| [performance.md](.claude/rules/performance.md) | 性能规范 |

## 项目骨架

| 目录 | 用途 | 详细说明 |
|------|------|----------|
| `code/backend/` | Spring Boot 后端 | `MAIN.md` |
| `code/frontend/` | Vue 前端 | `MAIN.md` |
| `.claude/` | AI 工作流核心 | 本目录 |
| `openspec/` | 规范驱动框架 | `openspec/config.yaml` |
| `wiki/` | 项目知识库 | `wiki/README.md` |
| `agent/` | AI 代理角色定义 | `agent/` |
| `requirement/` | 需求文档 | `requirement/` |
| `reference/` | 参考实现与素材 | `reference/` |
| `mcp/` | 外部工具配置 | `mcp/README.md` |
