# DELETE /api/tables/{id}

## 概述

删除表设计。仅 DRAFT 状态可删除。

## 请求

```
DELETE /api/tables/{id}
```

## 响应

```json
{"code": 200, "message": "success"}
```

**400：** 非 DRAFT 状态不可删除
**404：** 表设计不存在
