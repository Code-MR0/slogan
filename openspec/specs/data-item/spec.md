# 标准数据项管理 — 当前行为规格

## 概念

- **标准数据项**：企业统一维护的数据字段标准，每个数据项包含 40+ 属性（各数据库格式、报文格式等）。是表设计和接口设计的字段来源。
- **码值**：数据项的枚举值/字典值，通过域编号关联。

## 数据项浏览与搜索

### 分类树

- 按"信息大类 → 信息小类"两级树形展示
- 前端 Element UI Tree 组件，支持展开/收起
- 点击节点过滤对应分类下的数据项

### 搜索

三种搜索方式，纯 MySQL 查询：
- **名称模糊搜索**：`LIKE '%keyword%'` 匹配中文名/英文名
- **编号精确查找**：按数据项编号精确匹配
- **分类筛选**：与分类树联动

数据项编号建有唯一索引，信息大类/小类建有普通索引。

### 详情查看

点击数据项查看完整属性，包括：
- 基本信息：编号、中文名、英文名、分类、业务定义
- 数据库格式：ORACLE、MYSQL、DB2、INFORMIX、TERADATA、Greenplum/PostgreSQL、HIVE
- 报文格式：XML 数据类型、XML 数据长度、CICS 数据类型/长度
- 编程语言格式：COBOL、C、JAVA
- 码值关联：域编号、域中文名

## 码值管理

### 码值 Tab 页

- 标准数据项页面顶部 `数据项` / `码值` Tab 切换
- 码值 Tab 支持搜索：域名模糊、代码取值模糊、代码中文名模糊
- 点击数据项行上的 👁 图标可查看该数据项关联的码值列表

### 码值数据

- 组合唯一键：域编号 + 代码取值
- 一个域编号下可有多个码值

## 导入

### 数据项导入

- Excel 模板（.xlsx）上传，45 列
- **导入策略**：全量覆盖
  - 模板中存在且平台不存在 → 新增
  - 模板中存在且平台已存在 → 更新
  - 模板不存在但平台已存在 → 标记为"已停用"（status='N'）
- **解析方式**：EasyExcel 流式 SAX 逐行解析，支持百万级数据
- **执行方式**：同步上传 + `@Async` 异步解析，上传后立即返回"已接收"
- **权限**：仅 admin 角色可导入
- **校验**：编号不能为空、中文名不能为空、数据类别必须为枚举值、数据库格式必须填写、报文数据类型必须填写、状态必须为 Y/N

### 码值导入

- 同上全量覆盖策略，域编号 + 代码取值组合唯一
- **权限**：仅 admin 角色可导入

### 禁止事项

- 数据项不可在线编辑、创建、删除（仅通过导入更新）
- 码值不可在线编辑、创建、删除（仅通过导入更新）

## 全局可见性

标准数据项和码值对所有角色、所有系统的用户全局可见，不受多租户隔离限制。

## API 详细规格

| 端点 | 文档 |
|------|------|
| 分类树 | [GET /api/data-items/category-tree](../api/data-items/category-tree.md) |
| 搜索 | [GET /api/data-items/search](../api/data-items/search.md) |
| 详情 | [GET /api/data-items/{id}](../api/data-items/detail.md) |
| 关联码值 | [GET /api/data-items/{id}/code-values](../api/data-items/code-values.md) |
| 导入 | [POST /api/data-items/import](../api/data-items/import.md) |
| 码值搜索 | [GET /api/code-values/search](../api/code-values/search.md) |
| 码值按域查 | [GET /api/code-values/by-domain](../api/code-values/by-domain.md) |
| 码值导入 | [POST /api/code-values/import](../api/code-values/import.md) |
