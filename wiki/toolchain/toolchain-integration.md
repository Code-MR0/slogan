# AI 工具链整合说明

> 受众：项目维护者。解释三个工具如何组成完整的开发流水线、每层调用什么 skill、产出什么。

## 核心理念

| 工具 | 角色 | 生命周期 |
|------|------|----------|
| **create-vibe-app** | 骨架 — 项目怎么长 | 一次性生成，之后不再参与 |
| **create-vibe-workflow** | 纪律 — 流程怎么跑 | 每次对话生效，持续约束 AI 行为 |
| **OpenSpec** | 记忆 — 每次修改怎么不乱 | 每次功能走一圈，增量积累 |

三者是"且"的关系，职责不重叠。

---

## 9 层工作流：逐层详解

一个功能从想法到上线，每层有明确的 skill、产出、门禁。

### 层1: 需求验证

| 项目 | 内容 |
|------|------|
| **调用** | `gstack:/office-hours`（备选：`/opsx:explore`） |
| **职责** | 确认问题真实存在，YC 六问：用户现在怎么解决的？痛点多深？最小切口？ |
| **产出** | 决策记录（做 / 不做 / 最小实验） |
| **门禁** | 无 |
| **跳过** | 纯技术任务（Bug 修复、重构、依赖升级） |

### 层2: 想法追问

| 项目 | 内容 |
|------|------|
| **调用** | `grill-me`（有代码库用 `grill-with-docs`） |
| **职责** | 逐层追问：功能范围、用户角色、边界情况、优先级、约束条件 |
| **产出** | 结构化需求总结（P0 / P1 / 边界情况 / 待确认） |
| **门禁** | 无 |
| **可选** | `to-prd` — 将对话整理为 PRD 文档 |

### 层3: 需求规格

| 项目 | 内容 |
|------|------|
| **调用** | `/opsx:propose <change-name>` |
| **职责** | 把需求写成结构化文档，锁定基线 |
| **产出** | `openspec/changes/<name>/proposal.md`（做什么、为什么） |
| | `openspec/changes/<name>/design.md`（产品设计：交互、UX、功能行为） |
| | `openspec/changes/<name>/tasks.md`（实现步骤清单） |
| **门禁** | **变更提案门禁**：无活跃 change 时，禁止编辑代码。必须询问用户是否 `/opsx:propose`，拒绝则只能文字讨论 |
| **跳过** | 单文件小修小改（< 50 行） |

### 🚧 层3→层4 交接

propose 完成后提示：
> "变更提案已就绪。进入层4（方案设计）：`superpowers:brainstorming`"

### 层4: 方案设计

| 项目 | 内容 |
|------|------|
| **调用** | `superpowers:brainstorming` |
| **职责** | 2-3 种技术方案对比，选最优路径。探索项目上下文 → 追问 → 推荐方案 → 展示 → 文档化 |
| **产出** | `openspec/changes/<name>/tech-design.md`（技术方案：架构、组件、数据流、错误处理、测试策略） |
| **门禁** | **人类确认门禁**（铁律）：展示方案 → 等待用户明确说"可以" → 继续。未确认 = 禁止进入层5 |

### 层5: 计划拆分

| 项目 | 内容 |
|------|------|
| **调用** | `superpowers:writing-plans` |
| **职责** | 把技术方案拆成 bite-size 任务（每个 2-5 分钟），不写占位符，每步有代码+验证命令 |
| **产出** | `openspec/changes/<name>/plan.md`（实施计划） |
| | `todolist.md`（阶段追踪 + 任务清单，由 `todolist-management` 自动生成） |

### 🚧 层5→层6 审核门禁

| 审核维度 | 调用 | 审查什么 | 跳过条件 |
|----------|------|----------|----------|
| CEO 视角 | `gstack:/plan-ceo-review` | 战略/范围是否正确、是否过度设计 | — |
| 工程视角 | `gstack:/plan-eng-review` | 架构/数据流/边界情况/测试策略 | — |
| 设计视角 | `gstack:/plan-design-review` | UI/UX 设计合理性 | 纯后端/无 UI 项目 |
| 文档审查 | `grill-with-docs` | 方案是否覆盖所有需求、无隐藏假设 | — |

> 快捷方式：`/autoplan` 一键串行跑完以上全部。

### 层6: 编码测试

| 项目 | 内容 |
|------|------|
| **调用** | `superpowers:test-driven-development`（主）+ `superpowers:subagent-driven-development`（并行执行） |
| **职责** | RED → GREEN → REFACTOR |
| **产出** | Java 代码 + JUnit 测试（`mvn test` 绿色） |
| **门禁** | **TDD 铁律**：写代码前必加载 TDD skill。没有失败测试前不写实现 |
| **调试** | 遇到 bug → `superpowers:systematic-debugging`；构建失败 → `build-error-resolver` agent |

### 层7: 浏览器验证

| 项目 | 内容 |
|------|------|
| **调用** | `gstack:/browse` + `gstack:/qa`（或 `gstack:/qa-only`） |
| **职责** | 在真实 Chromium 中验证功能、端到端测试 |
| **产出** | 浏览器截图、QA 报告 |
| **跳过** | 纯后端 / 无 UI 变更 |

### 层8: 审查安全

三层审查，逐层收紧：

| 阶段 | 调用 | 审查内容 |
|------|------|----------|
| 8a 架构 | `architecture-gate`（自动） | 模块边界 / 依赖方向 / 模式一致性（三问检查） |
| 8a+ 深度审计 | `improve-codebase-architecture` | 模块深化机会，生成 HTML 报告 + 重构优先级矩阵 |
| 8b 代码审查 | `gstack:/review` | SQL 安全性、信任边界、副作用、错误处理 |
| 8b+ 文档审查 | `grill-with-docs` | 逐条对照方案检查需求覆盖，发现遗漏/矛盾/假设 |
| 8c 安全审查 | `gstack:/cso`（仅 auth/finance/system） | 密钥考古、供应链、OWASP Top 10 |

### 🚧 提交前总闸

全部 7 项通过才能 commit 或 `/ship`：

| # | 检查项 | 通过标准 |
|---|--------|----------|
| 1 | TDD | TDD skill 已加载 + `mvn test` 全绿 |
| 2 | 代码审查 | `/review` 通过，无 CRITICAL |
| 3 | 架构检查 | `architecture-gate` + `improve-codebase-architecture` 通过 |
| 4 | 安全审查 | `/cso` 通过（仅适用模块） |
| 5 | 文档审查 | `grill-with-docs` 通过，无遗漏/矛盾 |
| 6 | 文档反写 | 改了什么文档就同步了什么 |
| 7 | 进度追踪 | `todolist.md` 对应任务已勾选 |

### 层9: 发布归档

| 项目 | 内容 |
|------|------|
| **调用** | `gstack:/ship` → `/opsx:archive` |
| **职责** | 标准化发布 + 变更归档 |
| **产出** | PR / merge → `openspec/changes/archive/YYYY-MM-DD-<name>/`；delta specs 合入主规范 |

### 跨层辅助

| 场景 | 调用 |
|------|------|
| 保存进度 | `gstack:/context-save` |
| 恢复进度 | `gstack:/context-restore` + 读 `todolist.md` |
| 上下文压缩 | `strategic-compact` |
| 危险操作防护 | `gstack:/careful` / `gstack:/guard` |

---

## 一个变更的完整产出物

```
openspec/changes/<name>/
├── proposal.md          # 层3: 做什么、为什么（OpenSpec）
├── design.md            # 层3: 产品设计（OpenSpec）
├── tasks.md             # 层3: 实现步骤清单（OpenSpec）
├── tech-design.md       # 层4: 技术方案（superpowers brainstorming）
└── plan.md              # 层5: 实施计划（superpowers writing-plans）
```

---

## 工具与 9 层映射

```
层1: /office-hours        → gstack
层2: grill-me             → Matt Pocock 技能
层3: /opsx:propose        → OpenSpec
层4: brainstorming        → superpowers
层5: writing-plans        → superpowers
层5: /plan-*-review       → gstack
层6: TDD + subagent-dev   → superpowers
层7: /browse + /qa        → gstack
层8: arch-gate/review/cso → architecture-gate + gstack
层9: /ship → /opsx:archive → gstack + OpenSpec
```

---

## 目录所有权

```
slogan/
├── .claude/          ← create-vibe-workflow 管辖（每次对话生效）
│   ├── rules/            AI 行为约束（9 层流程、编码规范等）
│   ├── skills/           可调用技能（项目 + superpowers + gstack）
│   ├── commands/opsx/    OpenSpec 桥接命令
│   ├── hooks/            自动化钩子
│   └── memory/           会话记忆
│
├── openspec/         ← OpenSpec 管辖（每次功能走一圈）
│   ├── specs/            当前系统行为的事实来源
│   └── changes/          变更提案 + tech-design + plan + 归档
│
├── wiki/             ← 项目维护（长期知识）
│   ├── architecture/     架构设计文档（"为什么这么设计"）
│   ├── toolchain/        本文件
│   ├── guides/           开发者操作手册
│   └── reference/ddl/    数据库 DDL 参考
│
├── code/backend/     业务代码（Spring Boot）
├── code/frontend/    业务代码（Vue 2）
├── requirement/      原始需求材料
└── mcp/              MCP 外部工具配置
```

---

## 新成员 onboarding

1. [MAIN.md](../../MAIN.md) — 项目是什么、怎么跑
2. 本文件 — 理解工具链架构和 9 层流程
3. [guides/commands-and-scenarios.md](../guides/commands-and-scenarios.md) — 命令清单
4. 实际操作一个功能，走完整圈（层1→层9）
