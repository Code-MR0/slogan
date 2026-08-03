---
name: ask-matt
description: 技能路由器。不知道该用哪个 skill 时，用此技能获取当前场景的最佳流程建议。
disable-model-invocation: true
---

# Ask Matt（技能路由器）

你不需要记住所有 skill，问就行。

本项目的 skill 体系由四个工具组成，完整流程定义见 `AGENTS.md` 和 `.claude/rules/development-workflow.md`。

## 主流程：想法 → 发布

大部分工作沿此路径推进：

1. **`grill-me` 或 `grill-with-docs`** — 追问清楚想法。有代码库用 `grill-with-docs`（会更新 `wiki/` 下的 ADR），没有代码库用 `grill-me`。
2. **分支 — 需要可运行的答案吗？** 如果某个问题需要实际跑代码才能判断（状态逻辑、UI 效果），可以在同一个会话里写个快速原型验证一下。
3. **分支 — 是多阶段构建吗？**
   - **是** → `/opsx:propose` 生成提案（proposal + design + tasks），然后 `superpowers:writing-plans` 拆分任务。
   - **否** → 直接在 `todolist-management` 追踪下编码。
4. **`superpowers:test-driven-development`** — RED → GREEN → REFACTOR，写代码前必先加载 TDD skill。每个任务编码完成后跑 `gstack:review` 审查。

### 上下文卫生

需求到计划阶段保持在一个上下文窗口中。编码阶段每个独立任务可以刷新上下文。

## 接入路径

从特定起点汇入主流程：

- **Bug 或报错** → `superpowers:systematic-debugging` 或 `gstack:investigate`。先复现 → 定位 → 修复 → 回归测试。如果根因发现是代码架构没有留好测试接缝，修完后跑 `improve-codebase-architecture`。
- **模糊的需求想法** → `gstack:office-hours`（YC 六问：用户痛点？最小切口？），然后进入主流程步骤1。
- **积压的 issue/需求** → 先用 `gstack:triage` 分类，产出可执行的任务后，进入主流程步骤3。
- **巨大的模糊需求（超过一次对话能处理）** → 先用 `/opsx:explore` 探索代码现状，再用 `/opsx:propose` 拆分为多个变更提案。

## 代码库健康

日常维护，非功能开发：

- **`improve-codebase-architecture`** — 空闲时跑一次，扫描模块深化机会，生成 HTML 报告。挑一个深化点，拿回到主流程从步骤1开始。
- **`architecture-gate`** — 架构三问：模块边界 / 依赖方向 / 模式一致性。每次提交前自动触发。
- **`domain-modeling`** — 发现术语模糊或概念冲突时使用，更新领域模型和架构决策记录。

## 底层词汇

运行在其他技能之下，提供重复使用的方法论：

- **`domain-modeling`** — 维护项目领域语言：挑战模糊术语、记录架构决策。`grill-with-docs` 会自动驱动它。
- **`coding-standards`** — 编码规范参考，`tdd-workflow` 和 `gstack:review` 都会引用。
- **`caveman`** — 精简沟通模式，去掉 AI 废话。

## 跨会话

- **`gstack:context-save`** — 保存当前进度。
- **`gstack:context-restore`** — 恢复上次进度（自动读 `todolist.md` + git log）。
- **`strategic-compact`** — 在同一会话内压缩上下文，用于阶段之间的有意识休息点。

## 独立功能

不依赖主流程，随时可用：

- **`grill-me`** — 追问式访谈，用于"想清楚一个方案/设计"，不写文件。
- **`to-prd`** — 将对话内容自动整理为 PRD。
- **`search-first`** — 写代码前先搜索已有实现和最佳实践。
- **`security-review`** — 提交前安全检查清单。
- **`verification-loop`** — 完成前自检：运行验证命令，确认结果再声明完成。
- **`diagnose`** — 严格诊断循环，不跳过任何步骤。
