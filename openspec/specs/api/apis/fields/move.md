# PUT /api/apis/{id}/fields/{fieldId}/move

## 概述

移动报文树的字段层级。支持上移/下移/升级/降级。

## 请求

```
PUT /api/apis/{id}/fields/{fieldId}/move?direction=up
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| direction | String | ✓ | `up` 上移 / `down` 下移 / `promote` 升级（提升到父级同级）/ `demote` 降级（移到上一个兄弟之下成为子字段） |

## 约束

| 操作 | 约束 |
|------|------|
| up/down | 仅同级内移动 |
| promote | 根级字段不可升级 |
| demote | 上一个兄弟必须是 ARRAY/OBJECT 类型 |

## 响应

```json
{"code": 200, "message": "success"}
```
