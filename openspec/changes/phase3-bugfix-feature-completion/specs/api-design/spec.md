# 接口设计 — 变更规格

## MODIFIED Requirements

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

## ADDED Requirements

### Requirement: ApiDesignController 实现类方法上提到接口
ApiDesignServiceImpl 中已有的 `getVersions` 和 `getVersionDetail` 方法 SHALL 在 ApiDesignService 接口中声明，并通过 ApiDesignController 暴露为 REST 端点。

#### Scenario: 接口声明中包含版本方法
- **WHEN** 编译 ApiDesignService.java
- **THEN** 接口中包含 `getVersions(Long apiId)` 和 `getVersionDetail(Long versionId)` 方法声明
