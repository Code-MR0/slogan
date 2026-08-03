# POST /api/users

## 概述

创建用户。仅 admin 角色可操作。

## 请求

```
POST /api/users
Content-Type: application/json
```

```json
{
  "username": "lisi",
  "password": "123456",
  "name": "李四",
  "systemId": "DCTUP",
  "roles": ["developer"],
  "defaultRole": "developer"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| username | String | ✓ | 用户名，唯一 |
| password | String | ✓ | 密码，BCrypt 加密存储 |
| name | String | ✓ | 姓名 |
| systemId | String | ✓ | 所属系统 |
| roles | String[] | ✓ | 角色列表：admin / developer / reviewer |
| defaultRole | String | | 默认角色 |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 5,
    "username": "lisi",
    "name": "李四",
    ...
  }
}
```
