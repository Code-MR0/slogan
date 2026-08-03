# GET /api/users/{id}

## 概述

获取用户详情。仅 admin 角色可操作。

## 请求

```
GET /api/users/{id}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "username": "zhangsan",
    "name": "张三",
    "systemId": "N-CIMP",
    "roles": "admin,developer",
    "defaultRole": "developer",
    "enabled": true,
    ...
  }
}
```
