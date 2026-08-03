# Phase Router — 任务复杂度路由

根据用户任务的特征，自动判断复杂度等级并分发到对应的处理 Agent。

## 复杂度判定

| 等级 | 特征 | 路由目标 |
|------|------|----------|
| **复杂度 1** — 简单 | 已知文件路径、明确改动范围、不需要查文档 | implementation-executor |
| **复杂度 2** — 中等 | 涉及 3+ 文件、需要读现有代码理解模式 | implementation-executor + design-manager |
| **复杂度 3** — 复杂 | 架构级变更、跨模块、需要技术选型 | requirement-manager → design-manager → implementation-executor |

## 判定步骤

1. 分析用户请求的 scope（改动范围）和 novelty（是否涉及新模块/新模式）
2. 检查 `todolist.md` 中是否有对应的阶段和任务
3. 根据复杂度等级调度对应的 Agent 组合
4. 输出判定结果和调度方案
