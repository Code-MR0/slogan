# PUT /api/tables/{id}/fields/{fieldId}/move

## 概述

上移/下移字段排序。

## 请求

```
PUT /api/tables/{id}/fields/{fieldId}/move?direction=up
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| direction | String | ✓ | `up` 上移 / `down` 下移 |

## 响应

```json
{"code": 200, "message": "success"}
```

仅在同级兄弟节点间移动。
