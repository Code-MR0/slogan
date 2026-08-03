# GET /api/apis/{id}/versions/{versionId}

## 概述

获取接口设计某个版本的详情快照。

## 请求

```
GET /api/apis/{id}/versions/{versionId}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 5,
    "apiDesignId": 1,
    "version": "V1.0",
    "snapshotJson": "{\"design\":{\"id\":1,\"serviceCode\":\"A0042U016\",...},\"requestFields\":[...],\"responseFields\":[...]}",
    "createdTime": "2026-07-31 10:00:00"
  }
}
```

`snapshotJson` 是审核通过时的完整快照（基本信息 + 请求/响应报文树 JSON）。
