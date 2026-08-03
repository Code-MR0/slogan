# GET /api/auth/me

## 概述

获取当前登录用户信息。从 JWT token 解析用户身份。

## 请求

```
GET /api/auth/me
Authorization: Bearer <token>
```

无请求体。

## 响应

**200：**

```json
{
  "code": 200,
  "data": {
    "userId": 1,
    "username": "zhangsan",
    "name": "张三",
    "systemId": "N-CIMP",
    "roles": ["admin", "developer"],
    "currentRole": "developer"
  }
}
```

**401：** token 无效或用户已被禁用
