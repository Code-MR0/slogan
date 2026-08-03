# POST /api/auth/login

## 概述

用户登录，返回 JWT token 和用户信息。

## 请求

```
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "username": "zhangsan",
  "password": "123456",
  "currentRole": "developer"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| username | String | ✓ | 用户名 |
| password | String | ✓ | 密码（明文传输，BCrypt 验证） |
| currentRole | String | | 指定登录角色，不传则用默认角色 |

## 响应

**200 成功：**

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
    "currentRole": "developer"
  }
}
```

**401 失败：**

```json
{
  "code": 401,
  "message": "用户名或密码错误"
}
```
