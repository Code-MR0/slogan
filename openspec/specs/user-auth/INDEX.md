# 用户认证与权限

- **概述**：自建账号体系的登录认证、三角色 RBAC 权限控制、按系统多租户数据隔离、多角色切换。
- **涉及代码**：
  - `AuthController.java`, `SysUserController.java`, `SysUserService.java`
  - `JwtTokenProvider.java`, `JwtAuthenticationFilter.java`, `UserDetailsServiceImpl.java`
  - `SecurityConfig.java`, `MyBatisPlusConfig.java`（TenantLineHandler）
  - `UserContextHolder.java`
  - 实体: `SysUser`
- **关联模块**：所有模块的权限都依赖此模块。
