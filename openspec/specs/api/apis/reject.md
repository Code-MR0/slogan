# POST /api/apis/{id}/reject

## 概述

审核驳回接口设计。状态变为 REJECTED。仅 reviewer 角色可操作。

## 请求

```
POST /api/apis/{id}/reject?comment=报文格式不符合规范，请修改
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
    "status": "REJECTED",
    ...
  }
}
```

**400：** 非 PENDING 状态不可审核，或未提供驳回理由
**403：** 无 reviewer 权限
