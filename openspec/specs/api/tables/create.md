# POST /api/tables

## 概述

创建表设计。

## 请求

```
POST /api/tables
Content-Type: application/json
```

```json
{
  "tableCode": "10275973",
  "schemaName": "NCIM",
  "tableEnName": "TB_ACC1010",
  "tableCnName": "账户信息表",
  "systemId": "N-CIMP",
  "dbType": "MYSQL",
  "tableComment": "账户基本信息"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| tableCode | String | ✓ | 库表编号，唯一 |
| tableEnName | String | ✓ | 表英文名 |
| tableCnName | String | ✓ | 表中文名 |
| systemId | String | ✓ | 所属系统 |
| dbType | String | ✓ | MYSQL / ORACLE |
| schemaName | String | | 模式名 |
| tableComment | String | | 表注释 |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 2,
    "tableCode": "10275973",
    "schemaName": "NCIM",
    "tableEnName": "TB_ACC1010",
    "tableCnName": "账户信息表",
    "systemId": "N-CIMP",
    "dbType": "MYSQL",
    "tableComment": "账户基本信息",
    "status": "DRAFT",
    "version": null,
    "creatorId": 1,
    "createdTime": "2026-08-03 14:00:00",
    "updatedTime": "2026-08-03 14:00:00"
  }
}
```

**400：** 库表编号重复
