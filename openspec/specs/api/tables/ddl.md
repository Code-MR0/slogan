# GET /api/tables/{id}/ddl

## 概述

生成表的 DDL 语句。根据指定数据库类型返回 CREATE TABLE 语句。

## 请求

```
GET /api/tables/{id}/ddl?dbType=MYSQL
```

| 参数 | 类型 | 默认 | 说明 |
|------|------|------|------|
| dbType | String | MYSQL | MYSQL / ORACLE |

## 响应

```json
{
  "code": 200,
  "data": "CREATE TABLE `tb_pci1010` (\n  `cst_id` CHAR(18) NOT NULL COMMENT '客户编号',\n  `idv_lgl_mn` VARCHAR(80) DEFAULT NULL COMMENT '个人法定名称',\n  PRIMARY KEY (`cst_id`)\n) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='客户基本信息';"
}
```

DDL 内容包含：表注释、字段注释、主键约束、索引。不含外键。
