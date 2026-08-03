# POST /api/apis/{id}/submit

## 概述

将接口设计提交审核。状态从 DRAFT 或 REJECTED 变为 PENDING。

## 请求

```
POST /api/apis/{id}/submit
```

无请求体。

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "status": "PENDING",
    ...
  }
}
```

**400：** 非 DRAFT/REJECTED 状态不可提交，或无可提交内容。
