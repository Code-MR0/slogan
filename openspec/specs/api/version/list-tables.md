# GET /api/tables/{id}/versions

## 概述

获取表设计的版本列表。

## 请求

```
GET /api/tables/{id}/versions
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 10,
      "tableDesignId": 1,
      "version": "V2.0",
      "snapshotJson": "{...}",
      "createdTime": "2026-08-01 15:30:00"
    }
  ]
}
```
