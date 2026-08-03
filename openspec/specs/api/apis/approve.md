# POST /api/apis/{id}/approve

## 概述

审核通过接口设计。状态变为 PUBLISHED，生成版本快照。仅 reviewer 角色可操作。

## 请求

```
POST /api/apis/{id}/approve?comment=同意发布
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
    "status": "PUBLISHED",
    "version": "V2.0",
    ...
  }
}
```

**400：** 非 PENDING 状态不可审核
**403：** 无 reviewer 权限
