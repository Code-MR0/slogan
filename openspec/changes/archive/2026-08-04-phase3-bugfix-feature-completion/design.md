# Phase 3 技术设计方案

## Context

Phase 2 完成接口设计模块后，gap 分析发现 9 个问题横跨前端 Vue 2、后端 Controller/Service 层、Excel 导出等多个子模块。所有改动在现有架构（Spring Boot 2.7 + MyBatis-Plus + Vue 2 + Element UI）内进行，不引入新依赖。

## Goals / Non-Goals

**Goals:**
- 修复 4 个前端页面 `this.$http` 崩溃 → 全部改用 `import request from '@/utils/request'`
- 修复表导出 Excel 流重复写入 → 统一 POI 双 Sheet 方案
- 工作台统计去掉过时 MVP 数据，增加接口统计
- 列表接口统一加分页（PageHelper + 前端 el-pagination）
- ApiDesignController 暴露版本 Diff/回滚 API
- Service 层写操作补充操作日志（AOP 切面）
- 编辑保存增加乐观锁校验（updatedTime 版本号）
- TableEdit.vue 增加索引配置 UI
- Excel 导出逻辑从 Controller 下沉到 Service

**Non-Goals:**
- 不引入新的第三方依赖
- 不改动标准数据项管理模块
- 不改动审核流程逻辑
- 不改动用户认证体系

## Decisions

### D1: `this.$http` 修复方案

**决策**：前端所有页面统一使用 `import request from '@/utils/request'`，直接调用封装好的 Axios 实例。

**理由**：项目已存在 `@/utils/request` 模块（封装了 JWT 拦截器 + 统一错误处理），`this.$http` 在 main.js 中未注册为全局属性，导致 `TypeError: Cannot read properties of undefined`。改用一个已运行的 request 工具是零风险的修复。

**替代方案**：在 main.js 中注册 `Vue.prototype.$http = axios` — 拒绝了，因为 request 模块已有 JWT 拦截器和 baseURL 配置，直接用 request 更好。

### D2: Excel 导出流修复

**决策**：去掉 `TblDesignController.export()` 中的 EasyExcel 写入部分，统一用 POI 构建双 Sheet 导出（`HSSFWorkbook`）。

**理由**：当前代码流向是：EasyExcel.write(response.getOutputStream()) → response.getOutputStream() 关闭 → POI workbook.write(response.getOutputStream()) 再次写入，导致流已关闭异常。POI 构建双 Sheet 已经有完整实现，EasyExcel 部分多余。

### D3: 分页实现方案

**决策**：后端使用 MyBatis-Plus `Page<T>` + PageHelper，前端使用 Element UI `<el-pagination>`。

**理由**：MyBatis-Plus 天然支持 Page 对象，无需引入额外分页插件。前端 el-pagination 已随 Element UI 引入。

**参数约定**：
- 请求参数：`pageNum`（默认 1）、`pageSize`（默认 10）
- 响应格式：`{ records: [], total: N, pageNum: N, pageSize: N }`

**涉及文件**：
- 后端：TblDesignController、ApiDesignController、SysUserController、HomeController 的 list 方法
- 前端：TableList.vue、ApiList.vue、UserManagement.vue

### D4: 操作日志方案

**决策**：使用 Spring AOP 切面 `@OperationLog` 注解，在 Service 层方法上标注需要记录的操作。切面通过 `@Around` 织入，写入 `operation_log` 表。

**理由**：AOP 方案不侵入业务代码，新增一个操作类型只需加注解。比在每个 Service 方法中手动调用 logService 更简洁。

**注解设计**：
```java
@OperationLog(targetType = "TABLE", operationType = "创建")
public TblDesign create(TableDesignRequest req) { ... }
```

**记录的操作**：创建、编辑、提交审核、审核通过、驳回、回滚、导出、导入。

### D5: 乐观锁方案

**决策**：前端保存时传 `updatedTime`（上次加载数据时获取），后端 Service 层保存前查询数据库当前 `updated_time`，比对不一致时返回 HTTP 409 + 最新数据。

**理由**：不需要修改数据库表结构（已有 `updated_time` 字段）。保持 "独立草稿" 机制（当前用户编辑覆盖自己的草稿），只在检测到**他人**已更新时拒绝。

**并发流程**：
1. 用户 A 加载编辑页 → 获取 updatedTime=T1
2. 用户 B 修改后保存 → updatedTime=T2
3. 用户 A 提交保存（携带 updatedTime=T1）→ 后端校验 T1 != T2 → HTTP 409 → 前端提示"数据已被他人更新"，显示最新内容

### D6: 版本 Diff/回滚 API

**决策**：将 `getVersions`/`getVersionDetail` 方法从 `ApiDesignServiceImpl` 中提取，通过 `ApiDesignController` 暴露为 REST 端点。新增 `diff` 和 `rollback` 端点。

**端点设计**：
- `GET /api/apis/{id}/versions` — 版本列表
- `GET /api/apis/{id}/versions/{versionId}` — 版本详情
- `GET /api/apis/{id}/versions/diff?v1={v1}&v2={v2}` — 两个版本对比
- `POST /api/apis/{id}/versions/{versionId}/rollback` — 回滚到指定版本

### D7: 索引管理 UI

**决策**：TableEdit.vue 右侧面板中，在字段列表下方增加"索引配置"区域。使用 Element UI `<el-table>` 内联编辑。

**字段**：索引名称、索引类型（普通/唯一）、包含字段（多选下拉）。

**DDL 生成**：MySQL `INDEX idx_name (col1, col2)` / Oracle `CREATE INDEX idx_name ON table_name (col1, col2)`。

### D8: Excel 导出下沉到 Service

**决策**：Controller 中的 export 方法逻辑移至 Service 层，Controller 仅负责获取 HttpServletResponse 和调用 Service。

**理由**：遵循分层架构原则 — Controller 不应包含业务逻辑（Excel 构建是业务逻辑）。便于单元测试和复用。

## Risks / Trade-offs

| 风险 | 缓解 |
|------|------|
| 前端改动多文件可能遗漏引用 | 全局搜索 `this.$http` 确保无遗漏 |
| AOP 切面可能影响性能 | 操作日志是写操作（频率低），AOP 开销可忽略 |
| 乐观锁误报（用户快速连续保存） | 前端保存成功后刷新 updatedTime |
| 分页改造后前端列表加载逻辑变更 | 保持向后兼容：不传 pageNum 时返回全部数据 |

## Impact Analysis

| 模块 | 影响文件数 | 影响类型 |
|------|-----------|----------|
| 前端 Vue | 8 个 | 修复崩溃 + 分页组件 + 索引 UI |
| 后端 Controller | 3 个 | 分页参数 + 新端点 |
| 后端 Service | 4 个 | Excel 下沉 + 操作日志 + 乐观锁 |
| 后端 Entity/DTO | 2 个 | 新增 `@OperationLog` 注解类 + 分页响应 DTO |
| 不涉及 | StdDataItem、ReviewRecord、Auth | — |
