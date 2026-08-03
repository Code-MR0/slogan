# GET /api/apis/{id}/versions

## 概述

获取接口设计的版本列表。

## 请求

```
GET /api/apis/{id}/versions
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 10,
      "apiDesignId": 1,
      "version": "V2.0",
      "snapshotJson": "{\"design\":{...},\"fields\":[...]}",
      "createdTime": "2026-08-01 15:30:00"
    },
    {
      "id": 5,
      "apiDesignId": 1,
      "version": "V1.0",
      "snapshotJson": "{...}",
      "createdTime": "2026-07-31 10:00:00"
    }
  ]
}
```
