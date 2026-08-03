# 任务：Phase 2 — 接口设计模块与增强功能

> 每个任务 = 一个独立 commit，按实现依赖顺序排列。
> 遵循 Git 工作流：`<type>(<scope>): <subject>`

---

## P0 任务（本次实现）

### 阶段 A：数据库 & 基础设施

- [ ] `feat(db): 新增接口设计模块 DDL` — 创建 api_design、api_message_field、api_design_version 三张表（~80 行）
  涉及文件：`docs/ddl/02-api-design.sql`

- [ ] `feat(entity): 新增 ApiDesign/ApiMessageField/ApiDesignVersion 实体` — MyBatis-Plus Entity 类，含 @TableName/@TableField（~150 行）
  涉及文件：`src/main/java/com/ccb/slogan/entity/ApiDesign.java`, `ApiMessageField.java`, `ApiDesignVersion.java`

- [ ] `feat(mapper): 新增 ApiDesign/ApiMessageField/ApiDesignVersion Mapper 接口和 XML` — MyBatis-Plus BaseMapper + 自定义查询（~120 行）
  涉及文件：`src/main/java/com/ccb/slogan/mapper/ApiDesignMapper.java`, `ApiMessageFieldMapper.java`, `ApiDesignVersionMapper.java`, `src/main/resources/mapper/ApiDesignMapper.xml`, `ApiMessageFieldMapper.xml`, `ApiDesignVersionMapper.xml`

- [ ] `feat(dto): 新增接口设计 DTO` — ApiDesignRequest/UpdateRequest, MessageFieldRequest, BatchReviewRequest 等（~180 行）
  涉及文件：`src/main/java/com/ccb/slogan/dto/ApiDesignRequest.java`, `ApiDesignUpdateRequest.java`, `MessageFieldRequest.java`, `BatchReviewRequest.java`

### 阶段 B：接口设计 — 核心 Service

- [ ] `feat(api): 实现 ApiDesignService — CRUD` — 创建/更新/查询/删除接口基本信息，服务码唯一性校验，状态机 DRAFT↔REJECTED（~200 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/ApiDesignService.java`, `service/impl/ApiDesignServiceImpl.java`

- [ ] `feat(api): 实现 ApiDesignService — 报文树管理` — 添加报文字段（支持树形嵌套）、更新/删除字段、上移/下移/升级/降级、树结构查询（递归或应用层组装）（~300 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`

- [ ] `feat(api): 实现 ApiDesignService — 审核流程` — 提交审核(PENDING)、审核通过(PUBLISHED+版本快照)、审核驳回(REJECTED)（~150 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`

- [ ] `feat(api): 实现 ApiDesignService — Excel 导出` — 参照表导出模板，使用 POI 构建接口导出 Excel（基本信息+请求报文+响应报文）（~200 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`

### 阶段 C：接口设计 — Controller & API

- [ ] `feat(api): 实现 ApiDesignController` — REST API（CRUD + 报文管理 + 审核 + 导出），含 Knife4j 注解（~350 行）
  涉及文件：`src/main/java/com/ccb/slogan/controller/ApiDesignController.java`

- [ ] `feat(security): 扩展多租户隔离到接口设计` — MyBatis-Plus TenantLineHandler 增加 api_design 表（~20 行）
  涉及文件：`src/main/java/com/ccb/slogan/config/MyBatisPlusConfig.java`

### 阶段 D：版本 Diff & 回滚

- [ ] `feat(version): 实现表设计的版本列表/详情/回滚` — 扩展现有 TblDesignVersionService（~150 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/TblDesignVersionServiceImpl.java`, `controller/TblDesignVersionController.java`

- [ ] `feat(version): 实现接口设计的版本列表/详情/回滚` — JPA 版本快照管理（~120 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`

- [ ] `feat(version): 实现版本 Diff 工具类` — 后端结构化 Diff（对比两个版本的字段列表差异：新增/删除/修改），返回 DiffResult（~150 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/VersionDiffService.java`

### 阶段 E：前端 — 接口设计页面

- [ ] `feat(web): 创建 ApiList 接口列表页` — 表格展示、关键字搜索、状态筛选、新建/编辑入口（~200 行）
  涉及文件：`slogan-web/src/views/ApiList.vue`, `slogan-web/src/router/index.js`

- [ ] `feat(web): 创建 ApiEdit 接口编辑页 — 基本信息` — 表单（14 个属性）+ 保存/提交审核/导出按钮（~250 行）
  涉及文件：`slogan-web/src/views/ApiEdit.vue`

- [ ] `feat(web): 创建 ApiEdit 接口编辑页 — 报文设计区域` — 请求/响应报文双 Tab，树形表格（展开/收起），工具栏（添加/引用表字段/删除），支持选中节点后添加子字段（~400 行）
  涉及文件：`slogan-web/src/views/ApiEdit.vue`

- [ ] `feat(web): 创建 ApiEdit 接口编辑页 — 字段操作交互` — 添加字段对话框（标准数据项搜索选择 / 手动输入数组对象名）、上移/下移/升级/降级/删除操作、引用表字段对话框（~300 行）
  涉及文件：`slogan-web/src/views/ApiEdit.vue`

- [ ] `feat(web): 创建 VersionHistory 版本历史页 — 通用组件` — 表/接口共用，版本列表、选择两个版本进入对比、回滚按钮（~250 行）
  涉及文件：`slogan-web/src/views/VersionHistory.vue`

- [ ] `feat(web): 实现版本 Diff 可视化` — 左右分栏对比、差异高亮（绿色新增/红色删除/黄色修改），使用 jsdiff 或自定义递归对比（~200 行）
  涉及文件：`slogan-web/src/views/VersionHistory.vue`

### 阶段 F：路由 & 权限扩展

- [ ] `feat(web): 扩展路由和菜单权限` — 新增 /apis、/apis/create、/apis/:id/edit、/apis/:id/history、/tables/:id/history 路由；MainLayout 侧栏菜单增加"接口设计"入口（仅 developer 可见）（~80 行）
  涉及文件：`slogan-web/src/router/index.js`, `slogan-web/src/views/MainLayout.vue`, `slogan-web/src/store/index.js`

### 阶段 G：测试

- [ ] `test(api): ApiDesignService 单元测试 — 状态机流转` — 覆盖 DRAFT→PENDING→PUBLISHED、DRAFT→PENDING→REJECTED→DRAFT 全部合法流转和非法流转拒绝（~200 行）
  涉及文件：`src/test/java/com/ccb/slogan/service/ApiDesignServiceTest.java`

- [ ] `test(api): ApiDesignService 单元测试 — 报文树操作` — 覆盖添加/删除/移动/升级/降级，验证树结构正确性（~200 行）
  涉及文件：`src/test/java/com/ccb/slogan/service/ApiDesignServiceTest.java`

- [ ] `test(version): VersionDiff 单元测试` — 覆盖字段新增/删除/修改/不变场景（~150 行）
  涉及文件：`src/test/java/com/ccb/slogan/service/VersionDiffServiceTest.java`

---

## P1 任务（本次实现）

### 阶段 H：索引配置

- [ ] `feat(table): 实现表索引配置 — Controller + Service` — 增删改查索引、DDL 生成包含 CREATE INDEX 语句（~150 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/TblIndexServiceImpl.java`, `controller/TblIndexController.java`

- [ ] `feat(table): DDL 生成增加索引语句` — MySQL: `CREATE INDEX idx_xxx (col1, col2)`, Oracle: 同语法（~80 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`

- [ ] `feat(web): 表编辑页增加索引配置 UI` — 右侧字段列表下方添加索引配置区域：索引名/类型/字段选择（~200 行）
  涉及文件：`slogan-web/src/views/TableEdit.vue`

### 阶段 I：操作日志

- [ ] `feat(log): 实现操作日志记录与查询 Service` — 封装 OperationLogRecorder 工具类（记录创建/编辑/提交/审核/回滚/导出），查询日志列表（~180 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/OperationLogServiceImpl.java`, `controller/OperationLogController.java`

- [ ] `feat(log): 关键操作节点集成日志记录` — 在 TblDesignService、ApiDesignService、ReviewService 的状态变更操作中添加日志记录调用（~100 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`, `ApiDesignServiceImpl.java`, `ReviewRecordServiceImpl.java`

- [ ] `feat(web): 详情页展示操作日志` — 表详情/接口详情页下方展示操作日志时间线（~150 行）
  涉及文件：`slogan-web/src/views/TableEdit.vue`, `slogan-web/src/views/ApiEdit.vue`

### 阶段 J：批量审核

- [ ] `feat(review): 实现批量审核 Service + Controller` — 多选审核通过/驳回，返回成功/失败统计（~100 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/ReviewRecordServiceImpl.java`, `controller/ReviewRecordController.java`

- [ ] `feat(web): 审核中心增加批量选择和多选审核功能` — 表格多选列 + 批量操作按钮（~120 行）
  涉及文件：`slogan-web/src/views/ReviewCenter.vue`

### 阶段 K：并发编辑乐观锁

- [ ] `feat(lock): 实现并发编辑乐观锁 — 后端` — 保存时比较 updatedTime，冲突返回 409 + 最新数据供用户选择覆盖或放弃（~80 行）
  涉及文件：`src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`, `ApiDesignServiceImpl.java`

- [ ] `feat(web): 前端冲突检测提示` — 编辑时保存 updatedTime，提交时附带，409 响应后弹出"检测到他人已修改，是否覆盖？"对话框（~60 行）
  涉及文件：`slogan-web/src/views/TableEdit.vue`, `slogan-web/src/views/ApiEdit.vue`

---

## 文档同步

- [ ] `docs: 同步 Phase 2 设计文档` — 更新架构 spec 标记 Phase 2 完成状态（~50 行）
  涉及文件：`docs/specs/architecture-spec.md`

---

## 统计

| 指标 | 数值 |
|------|------|
| P0 任务数 | 21 |
| P1 任务数 | 9 |
| 合计任务数 | 30 |
| 预计总代码行数 | ~5500 |
| 新增表 | 3 (api_design, api_message_field, api_design_version) |
| 新增后端类 | ~15 |
| 新增前端页面 | 3 (ApiList, ApiEdit, VersionHistory) |
| 修改前端页面 | 4 (TableEdit, TableList, ReviewCenter, MainLayout) |
