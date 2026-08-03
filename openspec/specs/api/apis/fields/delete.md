# DELETE /api/apis/{id}/fields/{fieldId}

## 概述

删除报文字段，级联删除所有子字段。仅 DRAFT/REJECTED 状态可操作。

## 请求

```
DELETE /api/apis/{id}/fields/{fieldId}
```

## 响应

```json
{"code": 200, "message": "success"}
```
