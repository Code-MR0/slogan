# 审核发布流程 — 当前行为规格

## 概念

- **审核对象**：表设计 (targetType=TABLE) 和接口设计 (targetType=API)
- **审核流程**：提交 → 审核员通过/驳回 → 生成版本快照（通过时）

## 状态机

```
DRAFT ──提交审核──→ PENDING
  ↑                   ├── 审核通过 → PUBLISHED（生成版本快照）
  │                   └── 审核驳回 → REJECTED
  └─────────────────────────────────────┘（重新编辑后回到 DRAFT）
```

- Service 层每个状态变更前校验当前状态是否允许该操作
- 非法状态流转抛出 BusinessException

## 提交审核

- **条件**：状态为 DRAFT 或 REJECTED
- **校验**：
  - 表设计：至少有一个字段
  - 接口设计：至少有一个报文字段
- **确认**：前端弹窗确认"提交后不可编辑"
- **结果**：状态变为 PENDING

## 审核通过

- **条件**：状态为 PENDING
- **权限**：仅 reviewer 角色
- **确认**：前端弹窗确认，审核意见选填
- **结果**：
  - 状态变为 PUBLISHED
  - 生成版本号（主版本递增）
  - JSON 序列化当前设计写入版本快照表
  - 记录审核操作到审核表

## 审核驳回

- **条件**：状态为 PENDING
- **权限**：仅 reviewer 角色
- **确认**：前端弹窗确认，**驳回理由必填**
- **结果**：
  - 状态变为 REJECTED
  - 申请人可重新编辑

## 审核列表

- **筛选**：按待审核状态（PENDING）筛选，按审核对象类型（TABLE/API）分类
- **列表展示**：审核对象名称、提交人、提交时间、当前状态
- **入口**：审核中心页面 (`/review`)

## 批量审核

- **操作**：在审核列表中勾选多个待审核项 → 选择"批量通过"或"批量驳回" → 弹窗确认
- **实现**：遍历每个 targetId，逐个校验状态 → 逐个执行审核操作 → 返回成功/失败统计
- **API**：`POST /api/review/batch` — `{ targetType, ids:[], result: "PASS"|"REJECT", comment }`

## API 详细规格

| 端点 | 文档 |
|------|------|
| 待审核列表 | [GET /api/review/pending](../api/review/pending.md) |
| 表审核通过 | [POST /api/review/{designId}/approve](../api/review/approve.md) |
| 表审核驳回 | [POST /api/review/{designId}/reject](../api/review/reject.md) |
| 接口审核通过 | [POST /api/apis/{id}/approve](../api/apis/approve.md) |
| 接口审核驳回 | [POST /api/apis/{id}/reject](../api/apis/reject.md) |
| 表提交审核 | [POST /api/tables/{id}/submit-review](../api/tables/submit-review.md) |
| 接口提交审核 | [POST /api/apis/{id}/submit](../api/apis/submit.md) |
