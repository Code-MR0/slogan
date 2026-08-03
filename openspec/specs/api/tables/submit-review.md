# POST /api/tables/{id}/submit-review

## 概述

将表设计提交审核。状态从 DRAFT 或 REJECTED 变为 PENDING。

## 请求

```
POST /api/tables/{id}/submit-review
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

**400：** 非 DRAFT/REJECTED 状态不可提交，或字段为空。
