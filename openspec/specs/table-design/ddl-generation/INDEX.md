# DDL 生成

- **概述**：根据表设计自动生成 MySQL 和 Oracle 两种数据库的建表 DDL 语句。使用 StringBuilder 模板拼接，字段类型从标准数据项直接取值。
- **涉及代码**：`TblDesignServiceImpl.java`（generateDdl 方法）
- **被依赖者**：此模块被 [table-design](../) 模块内部调用，不独立暴露 API。
