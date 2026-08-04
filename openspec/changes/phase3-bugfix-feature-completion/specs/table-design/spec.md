# 数据库表设计 — 变更规格

## MODIFIED Requirements

### Requirement: 修复 Excel 导出流重复写入异常
TblDesignController.export() SHALL 使用 Apache POI 统一构建双 Sheet Excel 导出，不再同时使用 EasyExcel 写入导致流重复写入异常。

#### Scenario: 表导出 Excel 成功
- **WHEN** 用户请求 `GET /api/tables/{id}/export`
- **THEN** 系统返回 .xlsx 文件，包含"库结构"和"表结构"两个 Sheet，无 IOException

#### Scenario: 导出逻辑从 Controller 下沉到 Service
- **WHEN** 用户调用 TblDesignService.exportToExcel(id, response)
- **THEN** Service 层完成 Excel 构建并写入 response.getOutputStream()，Controller 仅传递参数

### Requirement: 表列表分页支持
表设计列表接口 SHALL 支持 `pageNum` 和 `pageSize` 分页参数。前端 TableList.vue SHALL 显示 `<el-pagination>` 分页组件。

#### Scenario: 分页查询表列表
- **WHEN** 用户请求 `GET /api/tables?pageNum=1&pageSize=10`
- **THEN** 系统返回第 1 页的表设计列表，响应包含 total、pageNum、pageSize 分页元信息

#### Scenario: 前端翻页
- **WHEN** 用户在表列表页点击分页组件的第 3 页
- **THEN** 前端发送 `pageNum=3&pageSize=10` 请求，表格更新为第 3 页数据

## ADDED Requirements

### Requirement: 索引管理 UI
表设计编辑页 SHALL 在字段列表下方提供索引配置区域。用户 SHALL 能够添加/编辑/删除索引，索引数据 SHALL 持久化到 tbl_index 表。

#### Scenario: 在 TableEdit.vue 中配置索引
- **WHEN** 用户打开表设计编辑页
- **THEN** 页面下方显示索引配置区域，列出已有的索引（如有），提供"添加索引"按钮

#### Scenario: 索引 DDL 生成
- **WHEN** 表设计包含索引配置
- **AND** 用户点击 DDL 预览
- **THEN** 生成的 DDL 语句中包含对应的 INDEX 或 UNIQUE INDEX 子句
