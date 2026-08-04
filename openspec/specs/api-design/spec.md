# 接口设计 — 当前行为规格

## 概念

- **接口设计**：服务接口的在线设计方案，包含基本信息和请求/响应报文结构。
- **报文**：接口的入参（请求）和出参（响应），采用树形嵌套结构。

## 接口基本信息

| 字段 | 必填 | 说明 |
|------|:--:|------|
| 服务码 | ✓ | 唯一标识，9 位长 |
| 服务名称(中文) | ✓ | 接口中文名 |
| 服务名称(英文) | | 接口英文名 |
| 服务版本 | | 版本号，最大 10 位 |
| 所属组件 | | 接口归属的组件 |
| 所属系统 | ✓ | 归属的系统 ID |
| 服务类别 | | 组件服务 / 代理服务 |
| 通讯协议 | | HTTP / TUXEDO / TCP/IP 等 |
| 服务优先级 | | 数字 |
| 服务流量控制 | | 数字 |
| 是否可冲正 | | 是/否 |
| 服务可用状态 | | 可用/不可用 |
| 服务信息描述 | | 业务说明 |

## 接口编辑页

### 页面结构

- 顶部：接口基本信息表单（14 个属性）
- 中部：操作按钮（保存、提交审核、导出 Excel）
- 下部：请求报文 + 响应报文，两个 Tab 切换，每个 Tab 内为树形报文设计区域

报文树的详细设计和字段操作见 [报文树](message-tree/) 子模块。

## 接口列表

### 筛选条件

- 所属系统：按系统 ID 筛选（受多租户隔离约束）
- 服务名称搜索：中英文模糊搜索
- 状态筛选：草稿 / 待审核 / 已发布 / 已驳回

### 列表展示

- 表格列：服务码、服务名称、所属系统、服务类别、通讯协议、状态、版本、更新时间、操作

## Excel 导出

- 格式：.xlsx，1 个 Sheet（联机服务接口）
- 内容：基本信息区域 + 请求报文区域 + 响应报文区域（中间用分隔行隔开）
- 报文字段以树形展开：
  - 单值字段无前缀
  - 数组字段前缀 `[LIST]`
  - 对象字段前缀 `[OBJ]`
- 字段类型标识在"栏位项目名称"列中
- 使用 Apache POI 自定义构建
- 草稿状态也可导出

## 状态流转

同全局状态机：DRAFT → PENDING → PUBLISHED/REJECTED

- **DRAFT**：可编辑所有内容，可删除
- **提交审核**：需弹窗确认 + 校验至少有一个报文字段
- **审核通过**→ PUBLISHED：生成版本快照（含基本信息 + 完整报文树 JSON）
- **审核驳回**→ REJECTED：可重新编辑

## API 详细规格

| 端点 | 文档 |
|------|------|
| 列表 | [GET /api/apis](../api/apis/list.md) |
| 详情 | [GET /api/apis/{id}](../api/apis/detail.md) |
| 创建 | [POST /api/apis](../api/apis/create.md) |
| 更新 | [PUT /api/apis/{id}](../api/apis/update.md) |
| 删除 | [DELETE /api/apis/{id}](../api/apis/delete.md) |
| 提交审核 | [POST /api/apis/{id}/submit](../api/apis/submit.md) |
| 审核通过 | [POST /api/apis/{id}/approve](../api/apis/approve.md) |
| 审核驳回 | [POST /api/apis/{id}/reject](../api/apis/reject.md) |
| 导出 | [GET /api/apis/{id}/export](../api/apis/export.md) |

报文字段相关 API 见 [报文树 API 规格](#报文树-api-规格)。

## Purpose

在线数据库与接口设计平台中接口设计模块的当前行为规格与需求。

## Requirements

### Requirement: 版本 Diff/回滚 API 端点
接口设计模块 SHALL 暴露以下版本管理 REST 端点：
- `GET /api/apis/{id}/versions` — 版本列表
- `GET /api/apis/{id}/versions/{versionId}` — 版本详情
- `GET /api/apis/{id}/versions/diff?v1={v1}&v2={v2}` — 两个版本对比
- `POST /api/apis/{id}/versions/{versionId}/rollback` — 回滚到指定版本

#### Scenario: 查看接口版本列表
- **WHEN** 用户请求 `GET /api/apis/{id}/versions`
- **THEN** 系统返回该接口的所有历史版本（按版本号降序），每个版本包含版本号、创建时间、快照摘要

#### Scenario: 版本对比
- **WHEN** 用户请求 `GET /api/apis/{id}/versions/diff?v1=V1.0&v2=V2.0`
- **THEN** 系统返回两个版本的差异（新增字段/删除字段/修改属性的字段列表）

#### Scenario: 版本回滚
- **WHEN** 用户请求 `POST /api/apis/{id}/versions/V1.0/rollback`
- **THEN** 系统将当前接口数据替换为 V1.0 版本快照内容，生成新版本号（如 V2.1），返回操作结果

### Requirement: ApiDesignController 实现类方法上提到接口
ApiDesignServiceImpl 中已有的 `getVersions` 和 `getVersionDetail` 方法 SHALL 在 ApiDesignService 接口中声明，并通过 ApiDesignController 暴露为 REST 端点。

#### Scenario: 接口声明中包含版本方法
- **WHEN** 编译 ApiDesignService.java
- **THEN** 接口中包含 `getVersions(Long apiId)` 和 `getVersionDetail(Long versionId)` 方法声明
