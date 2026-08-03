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

## 技能索引

所有技能位于 `.claude/skills/`：

| 名称 | 类型 | 用途 |
|------|------|------|
| `ask-matt` | 路由 | 技能路由器：不知道该用哪个 skill 时向它求助 |
| `domain-modeling` | 方法论 | 领域建模：构建统一语言、记录架构决策 |
| `grill-me` | 追问 | 想法追问，逐层深入 |
| `grill-with-docs` | 追问+文档 | 追问同时构建领域模型和 ADR |
| `improve-codebase-architecture` | 架构 | 扫描模块深化机会，生成 HTML 报告 |
| `tdd-workflow` | 编码 | TDD 流程：RED → GREEN → REFACTOR |
| `caveman` | 沟通 | 精简沟通模式 |
| `diagnose` | 调试 | 严格诊断循环 |
| `to-prd` | 文档 | 对话转 PRD |
| `todolist-management` | 追踪 | 进度追踪与中断恢复 |
| `architecture-gate` | 架构 | 架构一致性三问检查 |
| `security-review` | 安全 | 提交前安全检查清单 |
| `verification-loop` | 验证 | 6 阶段验证闭环 |
| `strategic-compact` | 优化 | 上下文策略压缩 |
| `search-first` | 研究 | 研究优先于编码 |
| `coding-standards` | 规范 | 编码规范参考 |
| `backend-patterns` / `frontend-patterns` | 规范 | 后端/前端开发模式 |
| `database-migrations` / `postgres-patterns` | 规范 | 数据库迁移/PostgreSQL 模式 |
| `e2e-testing` | 测试 | 端到端自动化测试 |

gstack 技能（50+ 个）位于 `.claude/skills/gstack/`，使用场景详见 `wiki/commands-and-scenarios.md`。

## 项目骨架

| 目录 | 用途 | 详细说明 |
|------|------|----------|
| `code/backend/` | Spring Boot 后端 | `MAIN.md` |
| `code/frontend/` | Vue 前端 | `MAIN.md` |
| `.claude/` | AI 工作流核心 | 本目录 |
| `openspec/` | 规范驱动框架 | `openspec/config.yaml` |
| `wiki/` | 项目知识库 | `wiki/README.md` |
| `requirement/` | 需求文档 | `requirement/` |
| `reference/` | 参考实现与素材 | `reference/` |
| `mcp/` | 外部工具配置 | `mcp/README.md` |

> 根目录的 `MAIN.md`、`AGENTS.md` 使用全大写命名，这是 create-vibe-app 骨架的标准约定，用于在视觉上与项目内 kebab-case 文件形成目录级区分。
