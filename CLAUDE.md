<!-- WORKFLOW-START -->
<!-- 此区域由 create-vibe-workflow 自动生成，重跑 CLI 时会更新 -->

## AI 协作工具链

本项目由四个外部工具 + 本工作流衔接：

```
superpowers（大脑 — 怎么想）     gstack（手脚 — 怎么干）
  brainstorming                    /office-hours / /browse / /qa
  writing-plans                    /review / /cso / /ship
  TDD / verification / debugging   /context-save / /context-restore

OpenSpec（规范 — 怎么管）         Matt Pocock 技能（补充 — 怎么追问）
  /opsx:propose                    grill-me / to-prd
  /opsx:explore                    grill-with-docs
  /opsx:archive                    improve-codebase-architecture
                                   caveman / diagnose
```

> 完整工具链架构及五工具分工详见 `.claude/rules/development-workflow.md`

## 开工前铁律（每次对话必须执行）

**AI 在说任何话、做任何事之前，必须先读 `todolist.md`。**

1. 读到 → 检查"当前阶段" → 从该阶段开始，不得跳步
2. 没读到（文件不存在）→ 询问用户："要开始新功能吗？还是继续之前的工作？"
3. 想跳到下一层 → 先确认上层已完成（[x]）→ 更新阶段追踪 → 再前进
4. **上层未完成时跳过它直接写代码 = 违规**
5. **当`todolist.md`中所有阶段和任务均为`[x]`时**：输出一次完成摘要，然后**停止**。等待用户给出新任务。禁止重复验证（反复运行git status、git log、echo等）。
   > **例外**：用户明确要求的新分析/审计/审查/代码健康检查任务不受此限制。此类任务不需要创建 todolist 追踪。
6. **被要求"继续工作"但无未完成任务时**：报告"全部完成，没有剩余任务"，等待具体指令。禁止自行推断下一步做什么。

## 核心原则

1. **流程归 superpowers** — brainstorming、plan、TDD、verify、debug
2. **执行归 gstack** — browser、QA、review、cso、ship、护栏
3. **独立 reviewer** — 作者和审查者不在同一上下文互评
4. **证据优先** — 声明完成前必须有可验证证据
5. **歧义先 brainstorm** — 5 分钟理清需求，省 5 小时返工
6. **阶段不跳步** — 9 层按序推进，todolist 阶段追踪强制约束
7. **完成即停** — 当 `todolist.md` 中所有阶段和任务均为 `[x]` 时，输出一次完成摘要，然后**停止**。禁止重复验证。被要求"继续工作"但无未完成任务时，报告"全部完成"，等待具体指令。

## 详细参考

| 内容 | 文件 |
|------|------|
| 9 层开发工作流 + 路由裁决表 + 门禁规则 | `.claude/rules/development-workflow.md` |
| Agent 编排与并行执行 | `.claude/rules/agents.md` |
| Git 工作流与 commit 规范 | `.claude/rules/git-workflow.md` |
| 编码风格 | `.claude/rules/coding-style.md` |
| 安全规范 | `.claude/rules/security.md` |
| 测试规范 | `.claude/rules/testing.md` |
| 记忆系统 | `.claude/rules/memory.md` |
| 技术栈详情 | `MAIN.md` |

<!-- WORKFLOW-END -->
