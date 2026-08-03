# Phase 2 — 接口设计模块与增强功能

> 创建: 2026-08-01 | 来源: openspec/changes/phase2-interface-design/tasks.md

## 阶段追踪

- [x] 层1: 需求验证 → `requirement/需求.md` 已定义
- [x] 层2: 想法追问 → `wiki/architecture/architecture-spec.md` 已定义
- [x] 层3: 需求规格 → `openspec/changes/phase2-interface-design/` 已生成
- [x] 层4: 方案设计 → `design.md` 已编写
- [x] 层5: 计划拆分 → `tasks.md` 已编写
- [x] 层6: 编码测试 ← 完成
- [x] 层7: 浏览器验证 ← 完成 (API curl E2E + SPA路由 + Excel导出 200)
- [x] 层8: 审查安全 ← 完成 (arch-gate 三问通过 + security-review 清单通过)
- [x] 层9: 发布归档 ← 完成 (archive/2026-08-03-phase2-interface-design/)

---
## ✅ Phase 2 P0 全部完成 (79/79 tests | 12 commits | clean workspace)

## P0 任务

### 阶段 A：数据库 & 基础设施

- [x] `feat(db): 新增接口设计模块 DDL`
- [x] `feat(entity): 新增 ApiDesign/ApiMessageField/ApiDesignVersion 实体`
- [x] `feat(mapper): 新增 Mapper 接口和 XML`
- [x] `feat(dto): 新增接口设计 DTO`

### 阶段 B：接口设计 — 核心 Service

- [x] `feat(api): 实现 ApiDesignService — CRUD`
- [x] `feat(api): 实现 ApiDesignService — 报文树管理`
- [x] `feat(api): 实现 ApiDesignService — 审核流程`
- [x] `feat(api): 实现 ApiDesignService — Excel 导出`

### 阶段 C：接口设计 — Controller & API

- [x] `feat(api): 实现 ApiDesignController`
- [x] `feat(security): 扩展多租户隔离到接口设计`

### 阶段 D：版本 Diff & 回滚

- [x] `feat(version): 实现表设计的版本列表/详情/回滚`
- [x] `feat(version): 实现接口设计的版本列表/详情/回滚`
- [x] `feat(version): 实现版本 Diff 工具类`

### 阶段 E：前端 — 接口设计页面

- [x] `feat(web): 创建 ApiList 接口列表页`
- [x] `feat(web): 创建 ApiEdit 接口编辑页 — 基本信息`
- [x] `feat(web): 创建 ApiEdit — 报文设计区域`
- [x] `feat(web): 创建 ApiEdit — 字段操作交互`
- [x] `feat(web): 创建 VersionHistory 版本历史页`
- [x] `feat(web): 实现版本 Diff 可视化`

### 阶段 F：路由 & 权限扩展

- [x] `feat(web): 扩展路由和菜单权限`

### 阶段 G：测试

- [x] `test(api): ApiDesignService 单元测试 — 状态机流转`
- [x] `test(api): ApiDesignService 单元测试 — 报文树操作`
- [x] `test(version): 单元测试（集成在 ApiDesignServiceTest 中）`
