# 操作日志审计

## ADDED Requirements

### Requirement: 关键写操作自动记录日志
系统 SHALL 在以下操作发生时自动记录操作日志：创建、编辑、提交审核、审核通过、驳回、回滚、导出、导入。每条日志 SHALL 包含：操作对象类型（TABLE/API）、操作对象 ID、操作人 ID、操作类型、操作说明、操作时间。

#### Scenario: 创建表设计时记录日志
- **WHEN** 用户创建一条新的表设计
- **THEN** 系统自动在 operation_log 表中插入一条记录，target_type=TABLE，operation_type="创建"

#### Scenario: 提交审核时记录日志
- **WHEN** 用户将接口设计提交审核
- **THEN** 系统自动在 operation_log 表中插入一条记录，target_type=API，operation_type="提交审核"

#### Scenario: 审核驳回时记录日志
- **WHEN** 审核员驳回一个表设计
- **THEN** 系统自动插入一条记录，operation_type="审核驳回"，operation_desc 包含审核意见

### Requirement: 操作日志查询端点
系统 SHALL 提供 `GET /api/operations` 端点用于查询操作日志。支持按 targetType、targetId、operationType 筛选，SHALL 按操作时间倒序排列。

#### Scenario: 查询某接口的操作历史
- **WHEN** 用户请求 `GET /api/operations?targetType=API&targetId=123`
- **THEN** 系统返回该接口的所有操作日志，按 operatedTime 倒序

#### Scenario: 按操作类型筛选
- **WHEN** 用户请求 `GET /api/operations?operationType=提交审核`
- **THEN** 系统返回所有"提交审核"类型的操作日志

### Requirement: 操作日志不可删除
操作日志 SHALL 仅支持查询，不提供删除或修改端点。日志数据保留期限为 1 年。

#### Scenario: 尝试删除操作日志
- **WHEN** 用户发送 DELETE 请求到 `/api/operations/{id}`
- **THEN** 系统返回 HTTP 405 Method Not Allowed
