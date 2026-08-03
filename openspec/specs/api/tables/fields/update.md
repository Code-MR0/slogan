# PUT /api/tables/{id}/fields/{fieldId}

## 概述

更新表字段的可配置属性。

## 请求

```
PUT /api/tables/{id}/fields/{fieldId}
Content-Type: application/json
```

```json
{
  "isPrimaryKey": "Y",
  "isNullable": "N",
  "defaultValue": "0",
  "securityLevel": "3",
  "sortOrder": 1
}
```

| 字段 | 类型 | 说明 |
|------|------|------|
| isPrimaryKey | String | Y/N |
| isNullable | String | Y/N |
| defaultValue | String | 缺省值 |
| securityLevel | String | 安全分级 |
| sortOrder | Integer | 排序号 |

不可修改：itemCode（字段来源）、fieldEnName、fieldCnName、dataFormat（由数据项决定）。

## 响应

```json
{
  "code": 200,
  "data": { ... }
}
```
