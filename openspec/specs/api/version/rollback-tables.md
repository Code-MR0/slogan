# POST /api/tables/{id}/rollback

## 概述

回滚表设计到指定版本。

## 请求

```
POST /api/tables/{id}/rollback
Content-Type: application/json
```

```json
{
  "versionId": 5
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| versionId | Long | ✓ | 目标版本 ID |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 11,
    "version": "V2.1",
    ...
  }
}
```
