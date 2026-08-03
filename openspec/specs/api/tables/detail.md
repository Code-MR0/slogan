# GET /api/tables/{id}

## 概述

获取表设计详情，包含字段列表。

## 请求

```
GET /api/tables/{id}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "design": {
      "id": 1,
      "tableCode": "10275972",
      "schemaName": "NCIM",
      "tableEnName": "TB_PCI1010",
      "tableCnName": "客户基本信息",
      "systemId": "N-CIMP",
      "dbType": "MYSQL",
      "tableComment": "客户的基本信息表",
      "status": "DRAFT",
      "version": "V0.0",
      "creatorId": 1,
      "createdTime": "2026-07-31 10:00:00",
      "updatedTime": "2026-08-01 15:30:00"
    },
    "fields": [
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
}
```

**404：** 表设计不存在
