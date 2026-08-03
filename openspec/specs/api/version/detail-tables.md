# GET /api/tables/{id}/versions/{versionId}

## 概述

获取表设计某个版本的详情快照。

## 请求

```
GET /api/tables/{id}/versions/{versionId}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 5,
    "tableDesignId": 1,
    "version": "V1.0",
    "snapshotJson": "{\"design\":{...},\"fields\":[...]}",
    "createdTime": "2026-07-31 10:00:00"
  }
}
```
