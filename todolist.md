# Phase 3 — Bug 修复与功能补齐

> 创建: 2026-08-04 | 来源: gap 分析（规格 vs 实现）

## 阶段追踪

- [x] 层1: 需求验证 → gap 分析已产出
- [x] 层2: 想法追问 → skip（Bug 修复 + 功能补齐，需求已在 requirement/ 中明确定义）
- [x] 层3: 需求规格 → `openspec/changes/phase3-bugfix-feature-completion/`
- [x] 层4: 方案设计 → `openspec/changes/phase3-bugfix-feature-completion/tech-design.md`
- [x] 层5: 计划拆分 → `openspec/changes/phase3-bugfix-feature-completion/plan.md`
- [x] 层6: 编码测试 → 9 个 Task 全部 TDD 完成，97 测试通过
- [x] 层7: 浏览器验证 → headless Chrome + API 层验证（10 项全部通过）
- [x] 层8: 审查安全 → arch-gate 通过 + 代码/安全双审查 9 项修复
- [x] 层9: 发布归档 → `/opsx:archive` 已完成，变更移至 `openspec/changes/archive/2026-08-04-phase3-bugfix-feature-completion/`

---

## P0 任务（按优先级排序）

### 第一组：修复 Bug

- [ ] **Task 1**: `fix(frontend): 修复 this.$http 未注册导致接口页面崩溃`
  - `ApiList.vue` / `ApiEdit.vue` / `MessageDesigner.vue` / `VersionHistory.vue` 全部改用 `import request from '@/utils/request'`
  - 影响：所有接口设计页面当前不可用

- [ ] **Task 2**: `fix(backend): 修复表导出 Excel 流重复写入异常`
  - `TblDesignController.export()` 先 EasyExcel 写入、后 POI 重复写入，流已关闭
  - 去掉 EasyExcel 部分，统一用 POI 双 Sheet 导出

- [ ] **Task 3**: `fix(web): 工作台统计修正 — 去除过时 MVP 进度 + 增加接口统计`
  - Home.vue: 去除硬编码的 MVP ticket 列表
  - `/api/home/stats` 增加 `apis` 和 `pendingApis` 统计

### 第二组：缺失功能

- [ ] **Task 4**: `feat(backend): 列表接口统一加分页支持`
  - 所有列表 Controller 支持 `pageNum`/`pageSize` 参数
  - 前后端同步：TableList、ApiList、UserManagement 显示分页组件

- [ ] **Task 5**: `feat(api): ApiDesignController 消除 impl 强制转换 + 暴露版本 Diff/回滚 API`
  - 将 `getVersions`/`getVersionDetail` 上提到接口声明
  - 增加 `/apis/{id}/versions/diff` 和 `/apis/{id}/rollback` 端点

- [ ] **Task 6**: `feat(backend): Service 层关键写操作补充操作日志`
  - 创建/编辑/提交审核/审核通过/驳回/回滚 → 记录 operation_log
  - 暴露 `/api/operations` 查询端点

- [ ] **Task 7**: `feat(backend): 增加乐观锁并发编辑保护`
  - 表编辑 + 接口编辑保存时校验 `updatedTime`
  - 冲突返回 HTTP 409 + 最新数据

- [ ] **Task 8**: `feat(web): 表设计增加索引管理 UI`
  - TblIndex entity/mapper/service 已存在
  - TableEdit.vue 增加索引配置区域（普通索引/唯一索引）
  - 索引 DDL 生成拼接

### 第三组：前端代码质量

- [ ] **Task 9**: `refactor(backend): Excel 导出逻辑从 Controller 下沉到 Service`
  - TblDesignController.export → TblDesignService.exportToExcel
  - ApiDesignController.export → ApiDesignService.exportToExcel

