# GET /api/tables

## 概述

表设计列表，支持关键字搜索和状态筛选。受多租户隔离，仅返回当前用户所属系统的表。

## 请求

```
GET /api/tables?keyword=&status=
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| keyword | String | | 中文名/英文名模糊搜索 |
| status | String | | 状态筛选：DRAFT / PENDING / PUBLISHED / REJECTED |

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "tableCode": "10275972",
      "schemaName": "NCIM",
      "tableEnName": "TB_PCI1010",
      "tableCnName": "客户基本信息",
      "systemId": "N-CIMP",
      "dbType": "MYSQL",
      "tableComment": "客户的基本信息表",
      "status": "PUBLISHED",
      "version": "V1.0",
      "creatorId": 1,
      "createdTime": "2026-07-31 10:00:00",
      "updatedTime": "2026-08-01 15:30:00"
    }
  ]
}
```
