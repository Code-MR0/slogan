# GET /api/users

## 概述

获取用户列表。仅 admin 角色可操作。

## 请求

```
GET /api/users
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "username": "zhangsan",
      "name": "张三",
      "systemId": "N-CIMP",
      "roles": "admin,developer",
      "defaultRole": "developer",
      "enabled": true,
      "createdTime": "2026-07-01 10:00:00",
      "updatedTime": "2026-08-01 15:30:00"
    }
  ]
}
```

密码以 BCrypt 密文存储，不返回。

**403：** 非 admin 角色
