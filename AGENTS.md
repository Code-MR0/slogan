# AGENTS.md — AI 协作配置与路由裁决表

> 本文件定义了 AI 协作工具链的配置和任务路由规则。
> 三层工具：superpowers（大脑）、gstack（手脚）、OpenSpec（规范）。

## 工具链

```
superpowers（大脑 — 怎么想）
  brainstorming / writing-plans / TDD / verification / debugging

gstack（手脚 — 怎么干）
  /office-hours / /browse / /qa / /review / /cso / /ship

OpenSpec（规范 — 怎么管）
  /opsx:propose / /opsx:explore / /opsx:archive
```

## 路由裁决表

| 任务 | 工具 |
|------|------|
| 验证需求 / 探讨想法 | `gstack /office-hours` |
| 追问需求细节 | `grill-me` skill |
| 对话整理成 PRD | `to-prd` skill |
| 把需求写成规格 | `/opsx:propose` |
| 方案设计 / 头脑风暴 | `superpowers brainstorming` |
| 写实施计划 | `superpowers writing-plans` |
| 进度追踪（自动） | `todolist-management` skill |
| 写代码（TDD） | `superpowers test-driven-development` |
| 调试 bug | `superpowers systematic-debugging` |
| 浏览器操作 / QA | `gstack /browse` / `/qa` |
| 架构一致性（自动） | `architecture-gate` skill |
| 代码审查 | `gstack /review` |
| 安全审查 | `gstack /cso` |
| 完成前自检 | `superpowers verification-before-completion` |
| 收尾分支 | `superpowers finishing-a-development-branch` |
| 发布 | `gstack /ship` |
| 归档 | `/opsx:archive` |
| 保存 / 恢复进度 | `gstack /context-save` / `/context-restore` |

## 9 层完整链路

```
层1: 需求验证  → /office-hours                  "值不值得做？"
层2: 想法追问  → grill-me                       "具体怎么做？"
层3: 需求规格  → /opsx:propose                  "写成规格文档"
层4: 方案设计  → superpowers brainstorming      "技术怎么实现？"
       🚧 人类确认：展示方案 → 等待确认 → 继续
层5: 计划拆分  → superpowers writing-plans      "拆成几步？"
       🚧 计划审核：/plan-ceo-review + /plan-eng-review + grill-with-docs
层6: 编码测试  → superpowers TDD                "实际干活"
       🚧 TDD 铁律：写代码前必加载 TDD skill
层7: 浏览器验证 → gstack /browse + /qa          "看到真的页面"
层8: 审查安全  → arch-gate → /review → /cso     "架构对吗？代码呢？安全吗？"
       🚧 提交前总闸：6 项检查清单全通过才能 commit/ship
层9: 发布归档  → gstack /ship → /opsx:archive    "上线 + 记录"
```

## 开工铁律

每次对话开始时，AI 必须先执行：
1. 读 `todolist.md` → 检查"当前阶段" → 从该阶段开始，不得跳步
2. 上层未完成时跳过它直接写代码 = 违规
3. 当所有阶段均为 `[x]` 时，输出完成摘要，停止，等待用户指令
