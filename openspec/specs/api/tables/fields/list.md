# GET /api/tables/{id}/fields

## 概述

获取表设计的字段列表。

## 请求

```
GET /api/tables/{id}/fields
```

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
      "isPrimaryKey": "Y",
      "isNullable": "N",
      "defaultValue": null,
      "securityLevel": "2",
      "sortOrder": 1
    }
  ]
}
```
