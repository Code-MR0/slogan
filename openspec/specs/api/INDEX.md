# REST API 规格索引

系统所有 REST API 的详细契约文档。按 Controller 前缀分组，一个端点一个文件。

## 分组

| 前缀 | 目录 | 对应模块 spec |
|------|------|-------------|
| `/api/auth` | [auth/](auth/) | [user-auth](../user-auth/) |
| `/api/tables` | [tables/](tables/) | [table-design](../table-design/) |
| `/api/apis` | [apis/](apis/) | [api-design](../api-design/) |
| `/api/data-items` | [data-items/](data-items/) | [data-item](../data-item/) |
| `/api/code-values` | [code-values/](code-values/) | [data-item](../data-item/) |
| `/api/review` | [review/](review/) | [review](../review/) |
| `/api/users` | [users/](users/) | [user-auth](../user-auth/) |
| `/api/tables/{id}/versions` | [version/](version/) | [version-management](../version-management/) |
| `/api/apis/{id}/versions` | [apis/versions/](apis/versions/) | [version-management](../version-management/) |

## 统一约定

### 响应格式

所有 API 返回统一 JSON：

```json
{
  "code": 200,
  "message": "success",
  "data": {}
}
```

### 错误码

| code | 含义 |
|------|------|
| 200 | 成功 |
| 400 | 参数校验失败 / 业务规则拒绝 |
| 401 | 未登录 / token 过期 |
| 403 | 无权限 |
| 404 | 资源不存在 |
| 409 | 并发编辑冲突 |

### 认证

请求头 `Authorization: Bearer <jwt_token>`
