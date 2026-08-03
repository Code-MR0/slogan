# 版本管理 — 当前行为规格

## 概念

- **版本快照**：审核通过时对当前设计（基本信息 + 字段/报文树）进行 JSON 全量序列化并持久化
- **版本 Diff**：对比两个版本快照的差异，识别新增/删除/修改
- **版本回滚**：将当前设计恢复到指定历史版本的状态

## 版本策略

- **主表 + 快照表分离**：
  - 主表（tbl_design / api_design）始终存当前版本
  - 快照表（tbl_design_version / api_design_version）存所有历史版本
- **快照格式**：JSON 全量序列化（MEDIUMTEXT 类型），不使用差量存储
- **触发时机**：审核通过时自动生成版本快照

## 版本号规则

- **格式**：`V[主版本].[次版本]`，如 V1.0、V1.1、V2.0
- **主版本递增**：审核通过时主版本 +1，次版本归 0
- **回滚版本**：回滚生成新版本号（如当前 V2.0 → 回滚到 V1.0 → 生成 V2.1）
- 系统自动生成，用户不可修改

## 版本列表

- **查看入口**：表详情/接口详情页的"版本历史"按钮
- **列表展示**：版本号、创建时间、状态、审核信息
- **页面**：`VersionHistory.vue`（通用组件，表/接口共用）

## 版本详情

- 点击某版本 → 展示该版本的完整设计内容
- 从版本快照的 JSON 字段反序列化渲染

## 版本 Diff

### 实现方式

- 后端返回两个版本的完整快照 JSON
- 前端递归对比 + 渲染差异

### Diff 展示

- **布局**：左右分栏对比
- **差异高亮**：
  - 绿色背景：新增字段
  - 红色背景：删除字段
  - 黄色背景：修改属性
- **对比维度**：基本信息变更、报文字段增删改（接口）、字段增删改（表）

## 版本回滚

- **操作**：选择目标版本 → 点击"回滚"按钮 → 弹窗确认
- **实现**：
  1. 读取目标版本的 JSON 快照
  2. 覆盖当前主表数据（基本信息 + 字段/报文树）
  3. 生成新版本号
  4. 插入新版本快照（记录回滚操作）

## API 详细规格

| 端点 | 文档 |
|------|------|
| 表版本列表 | [GET /api/tables/{id}/versions](../api/version/list-tables.md) |
| 表版本详情 | [GET /api/tables/{id}/versions/{versionId}](../api/version/detail-tables.md) |
| 表版本 Diff | [GET /api/tables/{id}/versions/diff](../api/version/diff.md) |
| 表回滚 | [POST /api/tables/{id}/rollback](../api/version/rollback-tables.md) |
| 接口版本列表 | [GET /api/apis/{id}/versions](../api/apis/versions/list.md) |
| 接口版本详情 | [GET /api/apis/{id}/versions/{versionId}](../api/apis/versions/detail.md) |
| 接口回滚 | [POST /api/apis/{id}/rollback](../api/apis/versions/rollback.md) |
