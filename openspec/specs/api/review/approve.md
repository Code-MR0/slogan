# POST /api/review/{designId}/approve

## 概述

审核通过表设计。状态变为 PUBLISHED，生成版本快照。仅 reviewer 角色可操作。

## 请求

```
POST /api/review/{designId}/approve?comment=同意
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| comment | String | | 审核意见，选填 |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "targetType": "TABLE",
    "targetId": 1,
    "reviewResult": "PASS",
    "reviewComment": "同意",
    ...
  }
}
```

**400：** 非 PENDING 状态
**403：** 无 reviewer 权限

> **注意：** Controller 中 `approve` 仅接收 `designId`，无 `targetType` 参数。接口设计的审核通过通过 `/api/apis/{id}/approve` 执行（见 [apis/approve.md](../apis/approve.md)）。
