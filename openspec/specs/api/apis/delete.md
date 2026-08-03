# DELETE /api/apis/{id}

## 概述

删除接口设计。仅 DRAFT 状态可删除。

## 请求

```
DELETE /api/apis/{id}
```

## 响应

```json
{"code": 200, "message": "success"}
```

**400：** 非 DRAFT 状态不可删除
**404：** 接口设计不存在
