# 用户认证与权限 — 当前行为规格

## 概念

- **自建账号体系**：用户名 + 密码登录，不依赖 SSO/OAuth/LDAP
- **三角色 RBAC**：admin（管理员/架构师）、developer（开发工程师）、reviewer（审核员）
- **多租户**：用户绑定一个或多个系统 ID，按系统隔离数据
- **多角色切换**：一人可有多角色，header 下拉切换当前活跃角色

## 角色权限矩阵

| 权限 | admin | developer | reviewer |
|------|:---:|:---:|:---:|
| 导入标准数据项/码值 | ✓ | | |
| 浏览标准数据项/码值 | ✓ | ✓ | ✓ |
| 创建/编辑表设计 | | ✓ | |
| 创建/编辑接口设计 | | ✓ | |
| 提交审核 | | ✓ | |
| 审核通过/驳回 | | | ✓ |
| 批量审核 | | | ✓ |
| 导出 Excel | ✓ | ✓ | |
| 查看操作日志 | ✓ | ✓ | |
| 用户管理 | ✓ | | |

## 会话管理

- JWT 无状态认证，前端存 localStorage
- 请求通过 `Authorization: Bearer <token>` 头传递
- JWT 包含：userId, username, currentRole, systemIds
- 角色切换时刷新 token 中的 currentRole，不重新登录

## 侧栏菜单可见性

- 按当前角色动态显示/隐藏菜单项：
  - admin：工作台、标准数据项、用户管理
  - developer：工作台、标准数据项、表设计、接口设计
  - reviewer：工作台、标准数据项、审核中心
- 无权限的菜单直接隐藏（不显示 disabled 状态）

## 多租户数据隔离

- **机制**：MyBatis-Plus TenantLineHandler
- **隔离的表**：tbl_design、api_design（自动注入 `WHERE system_id = ?`）
- **全局可见**：std_data_item、std_code_value（在 TenantLineHandler 中配置为忽略表）
- **上下文获取**：`UserContextHolder` 从当前用户和活跃角色获取 system_id

## 密码安全

- BCrypt 加密存储
- 登录接口不返回密码字段

## API 详细规格

| 端点 | 文档 |
|------|------|
| 登录 | [POST /api/auth/login](../api/auth/login.md) |
| 当前用户 | [GET /api/auth/me](../api/auth/me.md) |
| 切换角色 | [POST /api/auth/switch-role](../api/auth/switch-role.md) |
| 用户列表 | [GET /api/users](../api/users/list.md) |
| 用户详情 | [GET /api/users/{id}](../api/users/detail.md) |
| 创建用户 | [POST /api/users](../api/users/create.md) |
| 更新用户 | [PUT /api/users/{id}](../api/users/update.md) |
| 删除用户 | [DELETE /api/users/{id}](../api/users/delete.md) |

## 并发编辑乐观锁

- **机制**：基于 `updated_time` 字段的乐观锁
- **流程**：
  1. 前端编辑时保存当前 `updatedTime`
  2. 提交保存时回传 `updatedTime`
  3. 后端比较：请求的 `updatedTime` vs 数据库当前 `updatedTime`
  4. 不匹配 → 返回 HTTP 409 + 最新数据
- **前端处理**：409 后弹出"检测到他人已修改，是否覆盖？"对话框
- **适用范围**：表设计编辑 + 接口设计编辑
