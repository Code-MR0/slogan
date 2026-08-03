# POST /api/tables/{id}/fields

## 概述

批量添加字段到表设计。

## 请求

```
POST /api/tables/{id}/fields
Content-Type: application/json
```

```json
[
  {
    "itemCode": "102024",
    "isPrimaryKey": "Y",
    "isNullable": "N",
    "sortOrder": 1
  },
  {
    "itemCode": "125730",
    "isPrimaryKey": "N",
    "isNullable": "Y",
    "defaultValue": null,
    "sortOrder": 2
  }
]
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| itemCode | String | ✓ | 标准数据项编号 |
| isPrimaryKey | String | | Y/N |
| isNullable | String | | Y/N |
| defaultValue | String | | 缺省值 |
| securityLevel | String | | 安全分级 1-4 |
| sortOrder | Integer | | 排序号 |

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "tableDesignId": 1,
      "itemCode": "102024",
      "fieldEnName": "cst_id",
      "fieldCnName": "客户编号",
      "dataFormat": "CHAR(18)",
      ...
    }
  ]
}
```

字段属性（英文名、中文名、数据格式）从标准数据项自动带出，无需手动传入。

**注意：** 当前 Controller 实现中缺少 DRAFT/REJECTED 状态校验和乐观锁检测（service 层可能通过 `updatedTime` 校验）。
