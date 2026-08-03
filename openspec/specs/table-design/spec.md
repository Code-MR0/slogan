# 数据库表设计 — 当前行为规格

## 概念

- **表设计**：数据库表的在线设计方案，包含基本信息、字段列表、主键配置、索引配置。
- **字段来源约束**：所有字段必须从标准数据项中选择，不允许自定义非标字段。
- **外键约束**：禁止使用外键。

## 表基本信息

| 字段 | 必填 | 说明 |
|------|:--:|------|
| 库表编号 | ✓ | 唯一标识 |
| 模式名 (Schema) | | 数据库 schema |
| 表英文名 | ✓ | 表的英文标识 |
| 表中文名 | ✓ | 表的中文名称 |
| 所属系统 | ✓ | 归属的系统 ID |
| 数据库类型 | ✓ | MySQL / Oracle |
| 表注释 | | 业务说明 |

## 表设计编辑页

### 页面布局

- 全页面编辑（非弹窗），铺满内容区
- 顶部"返回列表"按钮
- 左边 38%：字段来源面板
- 右边自适应：当前字段列表

### 左侧面板 — 字段来源

两个 Tab 切换：

1. **标准数据项**：搜索（名称模糊/编号精确/分类筛选）→ 勾选字段 → 点击"添加选中"
2. **存量表**：选择已发布表 → 勾选其字段 → 添加到当前表

### 右侧面板 — 字段列表

表头：`#` `英文名` `中文名` `格式` `PK` `空` `默认值` `备注` `域` `操作`

- 从数据项添加时自动带出：英文名、中文名、数据格式（不可修改）
- 用户可配置：是否主键、是否可空、缺省值、自定义备注
- 支持 ↑↓ 按钮同层调整字段顺序
- 点击 👁 图标查看该字段关联的码值列表
- 删除字段需弹窗确认
- 同一字段不可重复添加

## 索引配置

参考 [DDL 生成](ddl-generation/) 子模块的索引配置部分。

## 表列表

### 筛选条件

- 所属系统：按系统 ID 筛选（受多租户隔离约束，只显示用户所属系统的表）
- 表名搜索：中英文模糊搜索
- 状态筛选：草稿 / 待审核 / 已发布 / 已驳回

### 列表展示

- 表格列：编号、表中文名、表英文名、所属系统、数据库类型、状态、版本、更新时间、操作

## Excel 导出

- 格式：.xlsx，2 个 Sheet 页
- Sheet 1 **库结构**：21 列，含管理批次、子系统信息、表基本信息、申请人信息等
- Sheet 2 **表结构**：28 列，含批次信息、表英文名/中文名、字段详情（英文名、中文名、数据格式、PK、可空等）
- 数据格式根据数据库类型自动匹配（Oracle 取 oracle_format，MySQL 取 mysql_format）
- 使用 Apache POI 自定义构建
- 草稿状态也可导出

## 状态流转

同全局状态机：DRAFT → PENDING → PUBLISHED/REJECTED → DRAFT

- **DRAFT**：可编辑所有内容，可删除
- **提交审核**：需弹窗确认，提交后状态变为 PENDING，不可编辑
- **审核通过**→ PUBLISHED：生成版本快照，不可编辑
- **审核驳回**→ REJECTED：可重新编辑，编辑后回到 DRAFT

## API 详细规格

| 端点 | 文档 |
|------|------|
| 列表 | [GET /api/tables](../api/tables/list.md) |
| 详情 | [GET /api/tables/{id}](../api/tables/detail.md) |
| 创建 | [POST /api/tables](../api/tables/create.md) |
| 更新 | [PUT /api/tables/{id}](../api/tables/update.md) |
| 删除 | [DELETE /api/tables/{id}](../api/tables/delete.md) |
| 字段列表 | [GET /api/tables/{id}/fields](../api/tables/fields/list.md) |
| 添加字段 | [POST /api/tables/{id}/fields](../api/tables/fields/add.md) |
| 更新字段 | [PUT /api/tables/{id}/fields/{fieldId}](../api/tables/fields/update.md) |
| 删除字段 | [DELETE /api/tables/{id}/fields/{fieldId}](../api/tables/fields/delete.md) |
| 移动字段 | [PUT /api/tables/{id}/fields/{fieldId}/move](../api/tables/fields/move.md) |
| DDL | [GET /api/tables/{id}/ddl](../api/tables/ddl.md) |
| 提交审核 | [POST /api/tables/{id}/submit-review](../api/tables/submit-review.md) |
| 导出 | [GET /api/tables/{id}/export](../api/tables/export.md) |
