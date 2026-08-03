# 命令与使用场景指南

> 本文档列出了项目中所有可用的命令和技能，以及常见开发场景的完整使用流程。

## 命令清单

### OpenSpec 命令（3个）

| 命令 | 用途 |
|------|------|
| `/opsx:propose` | 将需求想法转化为结构化规格文档（proposal + design + tasks），写入 `openspec/changes/` |
| `/opsx:explore` | 只读探索模式：分析问题、研究代码、比较方案，不修改任何文件 |
| `/opsx:archive` | 将已完成的变更归档到 `openspec/changes/archive/`，增量合并 specs |

### Workflow 技能（22个）

| 名称 | 用途 |
|------|------|
| `ask-matt` | 技能路由器：不知道该用哪个 skill 时向它求助 |
| `domain-modeling` | 领域建模：构建统一语言、记录架构决策 |
| `grill-me` | 想法追问，逐层深入，一次一个问题 |
| `to-prd` | 对话内容自动整理为 PRD |
| `superpowers:brainstorming` | 方案设计/头脑风暴，2-3 种技术方案对比 |
| `superpowers:writing-plans` | 实施计划拆分，拆成 2-5 分钟可完成的任务 |
| `todolist-management` | 进度追踪与中断恢复，自动生成 `todolist.md` |
| `superpowers:test-driven-development` | TDD 编码流程：RED → GREEN → REFACTOR |
| `superpowers:systematic-debugging` | 系统性调试：二分定位、假设验证 |
| `architecture-gate` | 架构一致性三问检查：模块边界/依赖方向/模式一致性 |
| `improve-codebase-architecture` | 深度架构审计：接缝分析、依赖方向、重构优先级矩阵 |
| `grill-with-docs` | 对照文档审查：逐条检查方案是否覆盖所有需求 |
| `caveman` | 精简沟通模式，去掉 AI 废话 |
| `diagnose` | 严格诊断循环，不跳过任何步骤 |
| `security-review` | 提交前安全检查清单 |
| `verification-loop` | 6 阶段验证闭环 |
| `superpowers:verification-before-completion` | 完成前自检：运行验证命令，确认输出再声明完成 |
| `superpowers:finishing-a-development-branch` | 分支收尾：确定如何集成工作 |
| `strategic-compact` | 上下文策略压缩 |
| `search-first` | 研究优先于编码：先搜索已有实现再写代码 |
| `e2e-testing` | 端到端自动化测试 |
| `backend-patterns` / `frontend-patterns` / `database-migrations` / `postgres-patterns` / `coding-standards` | 领域规范参考 |

### gstack 技能（50+ 个）

#### 需求与规划

| 名称 | 用途 |
|------|------|
| `/office-hours` | 需求验证：YC 六问，确认值不值得做 |
| `/spec` | 五阶段规格生成 → GitHub Issue |
| `/autoplan` | 一键串行：CEO + 工程 + 设计 + 文档审查 |
| `/plan-ceo-review` | 计划审核：战略/范围视角，是否过度设计 |
| `/plan-eng-review` | 计划审核：架构/数据流/边界情况/测试策略 |
| `/plan-design-review` | 计划审核：UI/UX 设计合理性 |
| `/plan-devex-review` | 计划审核：开发者体验/API 设计 |
| `/plan-tune` | 调整问题频率偏好 |

#### 编码与审查

| 名称 | 用途 |
|------|------|
| `/review` | 代码审查：PR/diff 结构性检查（SQL 安全、竞态条件、信任边界等） |
| `/cso` | 安全审查：OWASP Top 10 + STRIDE |
| `/investigate` | 系统性根因调试 |

#### 浏览器与 QA

| 名称 | 用途 |
|------|------|
| `/browse` | 浏览器操作：打开页面、截图、交互 |
| `/qa` | QA 测试：发现 bug 自动修复 |
| `/qa-only` | QA 测试：只报告不修复 |
| `/open-gstack-browser` | 启动 GStack 专用浏览器 |
| `/connect-chrome` | 连接 Chrome DevTools 调试 |
| `/setup-browser-cookies` | 配置浏览器认证 Cookie |

#### 发布与部署

| 名称 | 用途 |
|------|------|
| `/ship` | 发布：merge base → review → bump → changelog → push → PR |
| `/land-and-deploy` | 发布 + 部署 + canary 验证一条龙 |
| `/setup-deploy` | 一次性部署配置 |
| `/canary` | 发布后监控与验证 |
| `/landing-report` | 发布报告 |

#### 设计

| 名称 | 用途 |
|------|------|
| `/design-consultation` | 设计系统从零搭建 |
| `/design-review` | 视觉设计审查 + 修复循环 |
| `/design-shotgun` | 多方向视觉设计探索 |
| `/design-html` | HTML 设计生成 |
| `/diagram` | 图表/流程图生成 |

#### 文档

| 名称 | 用途 |
|------|------|
| `/document-generate` | 从零生成文档（教程/操作指南/参考/解释） |
| `/document-release` | 发布后文档同步更新 |
| `/retro` | 周回顾：发布了什么、学到了什么 |

#### 上下文与安全

| 名称 | 用途 |
|------|------|
| `/context-save` | 保存当前进度 |
| `/context-restore` | 恢复上次进度 |
| `/careful` / `/guard` | 安全模式/护栏：限制危险操作 |
| `/freeze` / `/unfreeze` | 限制编辑到指定目录 |
| `/health` | 代码质量仪表盘 |
| `/benchmark` | 性能回归检测 |
| `/learn` | 查看 gstack 积累的项目经验 |

#### 高级

| 名称 | 用途 |
|------|------|
| `/pair-agent` | 双 Agent 协作 |
| `/skillify` | 将对话模式转化为可复用 skill |
| `/scrape` | 网页内容抓取 |
| `/make-pdf` | PDF 生成 |
| `/supabase` | Supabase 数据库操作 |

---

## 常见使用场景流程

### 场景 1：从零开始做新功能

```
用户: "我想加一个数据导出功能"

层1 需求验证    → /opsx:explore            "先看看现有代码怎么导出的"
层2 想法追问    → grill-me                  "导出格式？权限？数据量？"
                → to-prd                   （可选）自动整理对话为 PRD
层3 需求规格    → /opsx:propose             "生成 openspec/changes/data-export/"
层4 方案设计    → superpowers:brainstorming "2-3 种技术方案对比"
                → 🚧 人类确认
层5 计划拆分    → superpowers:writing-plans "拆成具体任务"
                → 🚧 /autoplan              "一键 CEO+工程+设计 审核"
层6 编码测试    → superpowers:test-driven-development  "RED → GREEN → REFACTOR"
                → todolist-management       "自动追踪进度"
层7 浏览器验证  → /browse + /qa             "打开页面验证"
层8 审查安全    → architecture-gate         "架构三问"
                → improve-codebase-architecture "深度审计"
                → /review                   "代码审查"
                → grill-with-docs           "文档对照审查"
                → /cso                      "安全检查（仅 auth/finance 模块）"
                → 🚧 6 项清单全通过
层9 发布归档    → /ship                     "发布"
                → /opsx:archive             "归档到 openspec/specs/"
```

### 场景 2：修 Bug

```
用户: "数据项导入报错了"

层1 (纯技术任务，跳过需求验证)
层3 (跳过规格)
层4 (跳过方案)

诊断阶段    → /investigate               "系统性根因分析"
            → diagnose                   "严格诊断循环"
            → /opsx:explore              "只读探索相关代码"

修复阶段    → superpowers:test-driven-development  "先写复现测试"
            → superpowers:systematic-debugging     "二分定位"

验证审查    → /browse + /qa              "浏览器验证修复"
            → /review                    "审查修复代码"
            → 🚧 6 项清单通过

发布        → /ship                      "发布修复"
            → /opsx:archive
```

### 场景 3：只做代码审查（不改代码）

```
用户: "帮我看看最近的改动有没有问题"

→ /review                     "对当前分支 diff 全面审查"
→ architecture-gate           "架构一致性检查"
→ security-review             "安全检查"
→ /cso                        "OWASP/STRIDE 审查"
```

### 场景 4：重构现有代码

```
用户: "把用户模块重构一下"

→ /opsx:explore               "探索现有代码结构和依赖"
→ superpowers:brainstorming   "设计方案"
→ 🚧 人类确认
→ superpowers:writing-plans   "拆分重构步骤"
→ superpowers:test-driven-development  "保持测试通过的重构"
→ /review + improve-codebase-architecture  "验证重构效果"
→ /ship
```

### 场景 5：验证一个想法值不值得做

```
用户: "要不要给系统加个 AI 分析功能？"

→ /office-hours               "YC 六问：用户痛点？最小切口？"
→ grill-me                    "追问细节"
→ 出口决策：做 / 不做 / 最小实验
```

### 场景 6：多模块并行开发

```
用户: "同时做用户模块和支付模块"

→ superpowers:brainstorming               "统一方案"
→ superpowers:writing-plans               "按模块拆分任务"
→ superpowers:dispatching-parallel-agents "并行派发独立子代理"
→ superpowers:subagent-driven-development "各自 TDD 编码"
→ /review + /qa                           "汇总审查"
→ /ship
```

### 场景 7：发布后维护

```
用户: "刚发布了，看看线上情况"

→ /canary                     "发布后监控"
→ /retro                      "周回顾"
→ /context-save               "保存进度"
→ /document-release           "同步文档"
```

---

## 快捷组合

| 常见动作 | 快捷方式 |
|----------|----------|
| "帮我全部审查一遍" | `/autoplan`（一键 CEO+工程+设计+文档审查） |
| "保存当前进度，明天继续" | `/context-save` |
| "上次做到哪了" | `/context-restore`（自动读 todolist.md + git log） |
| "这个 PR 能发布了吗" | `/ship`（自动 merge → review → bump → changelog → push） |
| "部署 + 验证" | `/land-and-deploy`（merge → deploy → canary verify） |
