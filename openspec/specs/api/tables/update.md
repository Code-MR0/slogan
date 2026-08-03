# PUT /api/tables/{id}

## 概述

更新表基本信息。

## 请求

```
PUT /api/tables/{id}
Content-Type: application/json
```

```json
{
  "schemaName": "NCIM",
  "tableEnName": "TB_PCI1010_V2",
  "tableCnName": "客户基本信息V2",
  "systemId": "N-CIMP",
  "dbType": "MYSQL",
  "tableComment": "更新后的注释",
  "updatedTime": "2026-08-01 15:30:00"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| tableEnName | String | ✓ | 表英文名 |
| tableCnName | String | ✓ | 表中文名 |
| systemId | String | ✓ | 所属系统 |
| dbType | String | ✓ | MYSQL / ORACLE |
| schemaName | String | | 模式名 |
| tableComment | String | | 表注释 |
| updatedTime | String | | 乐观锁校验用，不匹配返回 409 |

## 响应

**200：** 返回更新后的 TblDesign 对象。

**409：** `updatedTime` 不匹配，检测到并发编辑冲突。
