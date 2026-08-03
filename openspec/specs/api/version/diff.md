# GET /api/tables/{id}/versions/diff

## 概述

对比表的两个版本差异。

## 请求

```
GET /api/tables/{id}/versions/diff?v1=5&v2=10
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| v1 | Long | ✓ | 版本1 ID |
| v2 | Long | ✓ | 版本2 ID |

## 响应

```json
{
  "code": 200,
  "data": {
    "v1": { "version": "V1.0", ... },
    "v2": { "version": "V2.0", ... },
    "added": [ ... ],
    "removed": [ ... ],
    "modified": [ ... ]
  }
}
```
