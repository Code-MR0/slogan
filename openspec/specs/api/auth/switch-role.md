# POST /api/auth/switch-role

## 概述

切换当前活跃角色，返回新 JWT token。

## 请求

```
POST /api/auth/switch-role
Authorization: Bearer <token>
Content-Type: application/json
```

```json
{
  "role": "admin"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| role | String | ✓ | 目标角色，必须是用户拥有的角色之一 |

## 响应

**200：**

```json
{
  "code": 200,
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "userId": 1,
    "username": "zhangsan",
    "name": "张三",
    "systemId": "N-CIMP",
    "roles": ["admin", "developer"],
    "currentRole": "admin"
  }
}
```

**400：** 用户不拥有该角色

```json
{
  "code": 400,
  "message": "用户未拥有该角色: admin"
}
```
