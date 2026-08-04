# 索引管理 UI

## ADDED Requirements

### Requirement: 表设计编辑页支持索引配置
表设计编辑页面 SHALL 在字段列表下方提供索引配置区域。用户 SHALL 能够创建、编辑和删除索引配置。每个索引 SHALL 包含索引名称、索引类型（普通索引 NORMAL / 唯一索引 UNIQUE）、包含的字段列表。

#### Scenario: 添加普通索引
- **WHEN** 用户在索引配置区域点击"添加索引"，输入索引名称 "idx_cst_id"，选择类型为"普通索引"，勾选字段 "cst_id"
- **THEN** 索引列表中显示该索引，保存表设计后索引持久化到数据库

#### Scenario: 添加唯一索引
- **WHEN** 用户添加索引时选择类型为"唯一索引"，勾选一个或多个字段
- **THEN** 索引列表中显示该唯一索引，DDL 预览中生成对应的 UNIQUE INDEX 语句

#### Scenario: 删除索引
- **WHEN** 用户点击某个索引行的删除按钮
- **AND** 确认删除操作
- **THEN** 该索引从列表中移除，保存后从数据库删除

### Requirement: DDL 生成包含索引语句
DDL 预览和生成 SHALL 包含已配置的索引创建语句。MySQL DDL 使用 INDEX/UNIQUE INDEX 内联语法，Oracle DDL 使用独立的 CREATE INDEX 语句。

#### Scenario: MySQL DDL 包含索引
- **WHEN** 表设计包含一个普通索引 `idx_name` (字段 name) 和一个唯一索引 `uk_code` (字段 code)
- **AND** 数据库类型为 MySQL
- **THEN** 生成的 DDL 在 CREATE TABLE 语句中包含 `INDEX idx_name (name)` 和 `UNIQUE INDEX uk_code (code)`

#### Scenario: 无索引时 DDL 不生成索引语句
- **WHEN** 表设计未配置任何索引
- **THEN** 生成的 DDL 中不包含索引相关语句
