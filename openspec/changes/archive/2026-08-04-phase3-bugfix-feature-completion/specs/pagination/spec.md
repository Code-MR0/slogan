# 分页支持

## ADDED Requirements

### Requirement: 列表接口支持分页参数
所有列表查询接口 SHALL 支持 `pageNum` 和 `pageSize` 请求参数。不传分页参数时，SHALL 返回全部数据（向后兼容）。

#### Scenario: 请求第一页数据
- **WHEN** 用户发送 GET 请求，携带 `pageNum=1&pageSize=10`
- **THEN** 系统返回第 1 页的 10 条记录，以及 total、pageNum、pageSize 分页元信息

#### Scenario: 不传分页参数
- **WHEN** 用户发送 GET 请求，不携带 `pageNum` 或 `pageSize`
- **THEN** 系统返回全部数据（向后兼容现有调用）

#### Scenario: 翻页操作
- **WHEN** 用户切换页码（如 pageNum=2）
- **THEN** 系统返回第 2 页的数据，保持 pageSize 不变

### Requirement: 前端列表页显示分页组件
所有前端列表页面 SHALL 在数据表格底部显示 Element UI `<el-pagination>` 组件。用户切换页码或每页条数时，SHALL 重新请求后端接口并刷新表格数据。

#### Scenario: 分页组件交互
- **WHEN** 用户在列表页点击分页器的"下一页"按钮
- **THEN** 前端发送携带新 pageNum 的请求，表格数据更新

#### Scenario: 切换每页条数
- **WHEN** 用户在分页组件中将 pageSize 从 10 切换到 20
- **THEN** 前端发送 `pageNum=1&pageSize=20` 请求，表格显示 20 条数据
