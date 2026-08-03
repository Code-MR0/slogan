# POST /api/review/{designId}/reject

## 概述

审核驳回表设计。状态变为 REJECTED。仅 reviewer 角色可操作。

## 请求

```
POST /api/review/{designId}/reject?comment=表结构不符合规范
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| comment | String | ✓ | 驳回理由，必填 |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "targetType": "TABLE",
    "targetId": 1,
    "reviewResult": "REJECT",
    "reviewComment": "表结构不符合规范",
    ...
  }
}
```

> **注意：** 接口设计的审核驳回通过 `/api/apis/{id}/reject` 执行（见 [apis/reject.md](../apis/reject.md)）。
