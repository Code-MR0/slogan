# POST /api/apis/{id}/rollback

## 概述

回滚接口设计到指定版本。生成新版本号。

## 请求

```
POST /api/apis/{id}/rollback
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
    "apiDesignId": 1,
    "version": "V2.1",
    "snapshotJson": "{...}",
    "createdTime": "2026-08-03 16:00:00"
  }
}
```

回滚过程：读取历史快照 → 覆盖当前主表数据 → 生成新版本号 → 插入新快照。
