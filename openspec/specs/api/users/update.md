# PUT /api/users/{id}

## 概述

更新用户信息。仅 admin 角色可操作。

## 请求

```
PUT /api/users/{id}
Content-Type: application/json
```

```json
{
  "name": "李四V2",
  "systemId": "DCTUP",
  "roles": ["developer", "reviewer"],
  "defaultRole": "reviewer",
  "enabled": true
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| name | String | ✓ | 姓名 |
| systemId | String | ✓ | 所属系统 |
| roles | String[] | ✓ | 角色列表 |
| defaultRole | String | | 默认角色 |
| enabled | Boolean | | 是否启用 |

## 响应

```json
{"code": 200, "data": { ... }}
```
