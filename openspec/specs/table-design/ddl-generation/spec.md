# DDL 生成 — 当前行为规格

## 概念

- **DDL 生成**：根据表设计的数据（基本信息 + 字段列表 + 索引列表）自动生成建表 SQL 语句。
- **双方言支持**：MySQL 和 Oracle，根据用户在表设计中选择的数据库类型生成。

## 生成方式

- **实现**：`StringBuilder` 逐行拼接 SQL
- **字段类型来源**：从标准数据项的 `mysql_format`（MySQL）或 `oracle_format`（Oracle）直接取值
- **字段名格式**：MySQL 用反引号 `` `col` ``，Oracle 不用

## MySQL DDL 格式

```sql
CREATE TABLE `table_name` (
  `col1` CHAR(18) NOT NULL COMMENT '字段注释',
  `col2` VARCHAR(80) DEFAULT NULL COMMENT '字段注释',
  PRIMARY KEY (`col1`, `col2`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表注释';
```

- 字段注释使用内联 `COMMENT`
- 表注释使用结尾 `COMMENT='...'`
- 引擎固定 InnoDB，字符集 utf8mb4

## Oracle DDL 格式

```sql
CREATE TABLE TABLE_NAME (
    COL1 CHAR(18) NOT NULL,
    COL2 VARCHAR2(80),
    PRIMARY KEY (COL1, COL2)
);
COMMENT ON TABLE TABLE_NAME IS '表注释';
COMMENT ON COLUMN TABLE_NAME.COL1 IS '字段注释';
```

- 字段名大写
- 注释使用独立 `COMMENT ON` 语句

## DDL 包含内容

- 表注释
- 所有字段及注释
- 主键约束（支持单字段和组合主键）
- 索引创建语句（普通索引 `INDEX`、唯一索引 `UNIQUE INDEX`）
- **不包含**：外键约束（禁止使用）

### 索引在 DDL 中的表示

```sql
-- MySQL
INDEX `idx_col1` (`col1`),
UNIQUE INDEX `uk_col1_col2` (`col1`, `col2`)

-- Oracle  
CREATE INDEX IDX_COL1 ON TABLE_NAME (COL1);
CREATE UNIQUE INDEX UK_COL1_COL2 ON TABLE_NAME (COL1, COL2);
```

## 索引配置

### 索引 CRUD

索引作为表设计的一部分管理：

- **添加**：指定索引名、索引类型（NORMAL/UNIQUE）、选择索引字段（从当前表的字段列表中勾选）
- **编辑**：修改索引名、类型、字段列表
- **删除**：在字段列表下方索引配置区域直接删除
- **存储**：`tbl_index` 表，字段列表以 JSON 格式存储

### 前端位置

- TableEdit.vue 右侧，字段列表下方
- 索引配置区域：索引名 / 类型 / 字段选择

## API

DDL 生成不独立暴露 API。通过表设计的预览接口获取：

```
GET /api/tables/{id}/ddl?dbType=mysql   → 返回 DDL 文本
GET /api/tables/{id}/ddl?dbType=oracle  → 返回 DDL 文本
```
