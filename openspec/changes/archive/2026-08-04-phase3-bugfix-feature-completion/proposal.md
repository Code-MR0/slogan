# Phase 3 — Bug 修复与功能补齐

## Why

Phase 2（接口设计模块）实现完成后，gap 分析发现 9 个关键问题：前端 4 个页面因 `this.$http` 未注册导致崩溃不可用、后端表导出 Excel 流重复写入异常、工作台显示过时 MVP 数据、缺少分页支持、乐观锁、操作日志、版本 Diff/回滚 API、索引管理 UI 等核心功能缺口。这些问题直接影响平台可用性和用户体验，必须在此阶段集中修复和补齐。

## What Changes

### Bug 修复（第一组）

- ~~修复 `this.$http` 未注册导致接口页面崩溃~~ (代码已修复，无需改动)
- **修复表导出 Excel 流重复写入异常**：TblDesignController.export() 先 EasyExcel 写入、后 POI 重复写入导致流已关闭，去掉 EasyExcel 部分，统一用 POI 双 Sheet 导出
- **工作台统计修正**：Home.vue 去除硬编码的 MVP ticket 列表，`/api/home/stats` 增加 `apis` 和 `pendingApis` 统计

### 缺失功能（第二组）

- **列表接口统一加分页支持**：所有列表 Controller 支持 `pageNum`/`pageSize` 参数，前端 TableList、ApiList、UserManagement 显示分页组件
- **ApiDesignController 暴露版本 Diff/回滚 API**：将 `getVersions`/`getVersionDetail` 上提到接口声明，增加 `/apis/{id}/versions/diff` 和 `/apis/{id}/rollback` 端点
- **Service 层关键写操作补充操作日志**：创建/编辑/提交审核/审核通过/驳回/回滚 → 记录 operation_log，暴露 `/api/operations` 查询端点
- **增加乐观锁并发编辑保护**：表编辑 + 接口编辑保存时校验 `updatedTime`，冲突返回 HTTP 409 + 最新数据
- **表设计增加索引管理 UI**：TableEdit.vue 增加索引配置区域（普通索引/唯一索引），索引 DDL 生成拼接

### 前端代码质量（第三组）

- **Excel 导出逻辑从 Controller 下沉到 Service**：TblDesignController.export → TblDesignService.exportToExcel，ApiDesignController.export → ApiDesignService.exportToExcel

## Capabilities

### New Capabilities

- `pagination`: 列表接口分页支持 — 前后端统一分页参数（pageNum/pageSize），Entity/Service/Controller 三层改造
- `operation-log-audit`: 操作日志审计 — Service 层关键写操作自动记录，暴露专用查询端点
- `optimistic-lock`: 乐观锁并发编辑保护 — 保存时校验 updatedTime，冲突返回 HTTP 409
- `index-management-ui`: 索引管理 UI — TableEdit.vue 增加索引配置区域，DDL 生成拼入索引语句

### Modified Capabilities

- `api-design`: 新增版本 Diff/回滚 API 端点
- `table-design`: 修复 Excel 导出流异常，索引 UI 增强，分页支持
- `system-design.md`: 工作台统计修正（去除 MVP 进度，增加接口统计）

## Non-goals

- 不改动标准数据项管理模块（Phase 2 正常）
- 不改动审核流程逻辑（审核功能正常）
- 不改动用户认证体系
- 不改动前端样式/主题（仅修复功能 + 补齐关键能力）

## Impact

| 影响范围 | 文件 |
|----------|------|
| 前端 Vue | `ApiList.vue`, `ApiEdit.vue`, `MessageDesigner.vue`, `VersionHistory.vue`, `Home.vue`, `TableEdit.vue`, `TableList.vue`, `UserManagement.vue` |
| 后端 Controller | `TblDesignController.java`, `ApiDesignController.java`, `HomeController.java` |
| 后端 Service | `TblDesignService.java`, `ApiDesignService.java`, `OperationLogService.java` 及对应 impl |
| 后端 Entity/DTO | `OperationLog.java`, 新增分页相关 DTO，新增 `TblIndex.java` (已有) |
| 不影响 | 标准数据项模块、审核模块、认证模块 |
