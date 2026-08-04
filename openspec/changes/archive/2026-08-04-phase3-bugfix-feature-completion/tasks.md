# Phase 3 — 实现任务清单

## 1. Bug 修复（第一组 — 阻塞性最高）

- [ ] 1.1 `fix(frontend): 修复 this.$http 未注册导致接口页面崩溃` — ApiList.vue / ApiEdit.vue / MessageDesigner.vue / VersionHistory.vue 全部改用 `import request from '@/utils/request'` 替换所有 `this.$http` 调用
- [ ] 1.2 `fix(backend): 修复表导出 Excel 流重复写入异常` — TblDesignController.export() 去掉 EasyExcel 写入部分，统一用 POI 双 Sheet 导出
- [ ] 1.3 `fix(web): 工作台统计修正` — Home.vue 去除硬编码 MVP ticket 列表；HomeController 的 `/api/home/stats` 增加 `apis` 和 `pendingApis` 统计字段

## 2. 接口版本管理 API（第二组 — 版本 Diff/回滚）

- [ ] 2.1 `feat(api): ApiDesignService 接口声明 + Controller 暴露版本端点` — 将 getVersions/getVersionDetail 上提到 ApiDesignService 接口声明；ApiDesignController 暴露 `GET /versions`、`GET /versions/{versionId}`、`GET /versions/diff`、`POST /versions/{versionId}/rollback` 四个端点
- [ ] 2.2 `feat(api): 实现版本 Diff 和回滚逻辑` — ApiDesignServiceImpl 实现 diff（递归对比报文树，标记新增/删除/修改字段）和 rollback（读取快照覆盖当前数据，生成新版本号）

## 3. 操作日志（第二组 — AOP 切面 + 查询端点）

- [ ] 3.1 `feat(backend): 创建 @OperationLog 注解 + AOP 切面` — 新增 annotation/OperationLog.java + aspect/OperationLogAspect.java，在 Service 层方法上标注关键操作
- [ ] 3.2 `feat(backend): Service 层关键写操作添加注解` — TblDesignService 和 ApiDesignService 的 create/update/submitReview/approve/reject/rollback 方法添加 @OperationLog 注解
- [ ] 3.3 `feat(backend): 暴露操作日志查询端点` — OperationLogController 分页查询，支持 targetType/targetId/operationType 筛选

## 4. 乐观锁并发编辑保护（第二组）

- [ ] 4.1 `feat(backend): 表编辑 + 接口编辑保存时校验 updatedTime` — TblDesignServiceImpl.update() 和 ApiDesignServiceImpl.update() 保存前比对 updatedTime，不一致返回 HTTP 409 + 最新数据
- [ ] 4.2 `feat(frontend): 前端传递 updatedTime + 处理 409 冲突` — 编辑页加载时记录 updatedTime，保存时传给后端；收到 409 时弹窗提示"数据已被他人更新"，刷新显示最新数据

## 5. 列表分页（第二组 — 前后端统一）

- [ ] 5.1 `feat(backend): 列表 Controller 支持 pageNum/pageSize` — TblDesignController.list()、ApiDesignController.list()、SysUserController.list() 增加分页参数，使用 MyBatis-Plus Page 返回分页结果
- [ ] 5.2 `feat(frontend): 前端列表页增加分页组件` — TableList.vue、ApiList.vue、UserManagement.vue 在表格底部添加 `<el-pagination>`，监听 page-change 事件

## 6. 索引管理 UI（第二组）

- [ ] 6.1 `feat(frontend): TableEdit.vue 增加索引配置区域` — 右侧面板字段列表下方增加索引配置区域（el-table 展示已有索引 + 添加/删除按钮 + 弹窗表单：索引名称/索引类型/包含字段多选）
- [ ] 6.2 `feat(backend): DDL 生成拼接索引语句` — TblDesignService.generateDdl() 读取 tbl_index 表数据，MySQL 内联 INDEX/UNIQUE INDEX，Oracle 独立 CREATE INDEX 语句

## 7. Excel 导出下沉（第三组 — 重构）

- [ ] 7.1 `refactor(backend): Excel 导出逻辑从 Controller 下沉到 Service` — TblDesignController.export → TblDesignService.exportToExcel(response)；ApiDesignController.export → ApiDesignService.exportToExcel(response)；Controller 仅传递 HttpServletResponse
