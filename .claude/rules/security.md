---
paths:
  - "**/*.java"
  - "**/*.vue"
  - "**/*.js"
  - "**/*.xml"
---

# 安全规范（Security）

> 安全是特性，不是事后补救。

## 密钥管理

```java
// ❌ 硬编码密钥（绝对禁止）
private static final String SECRET = "my-secret-key-12345";

// ✅ 使用配置文件 + 环境变量
// application.yml
jwt:
  secret: ${JWT_SECRET:default-dev-secret}
  expiration: 86400000
```

```java
@Component
public class JwtTokenProvider {
    @Value("${jwt.secret}")
    private String jwtSecret;

    @Value("${jwt.expiration}")
    private long jwtExpiration;
}
```

```javascript
// ❌ 前端硬编码
const API_KEY = "sk-xxxxx";

// ✅ 前端不存密钥，所有敏感操作走后端 API
```

## 认证与鉴权

### JWT 认证流程

```
1. POST /api/auth/login { username, password }
2. 服务端验证密码（BCrypt），签发 JWT
3. 前端存 token 到 localStorage
4. 后续请求通过 Authorization: Bearer <token> 头传递
5. JwtAuthenticationFilter 解析 token，设置 UserContextHolder
```

### 关键组件

```java
// JWT Token 验证
@Component
public class JwtTokenProvider {
    public boolean validateToken(String token) { ... }
    public Long getUserIdFromToken(String token) { ... }
    public String getSystemIdFromToken(String token) { ... }
}

// 请求拦截
@Component
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Override
    protected void doFilterInternal(HttpServletRequest request, ...) {
        String token = resolveToken(request);
        if (token != null && jwtTokenProvider.validateToken(token)) {
            UserContextHolder.setUserId(jwtTokenProvider.getUserIdFromToken(token));
            UserContextHolder.setSystemId(jwtTokenProvider.getSystemIdFromToken(token));
            // ...
        }
        try {
            filterChain.doFilter(request, response);
        } finally {
            UserContextHolder.clear();  // 确保清理 ThreadLocal
        }
    }
}
```

### 角色权限控制

```java
// 方法级权限（目前仅在 SysUserController 使用）
@PreAuthorize("hasRole('ADMIN')")
@PostMapping
public Result<SysUser> create(@Valid @RequestBody CreateUserRequest request) { ... }
```

### 前端路由守卫

```javascript
// code/frontend/src/router/index.js
router.beforeEach((to, from, next) => {
  const token = localStorage.getItem('token');
  if (to.meta.requiresAuth && !token) {
    next('/login');  // 未登录跳转
  } else if (to.meta.noAuth && token) {
    next('/home');   // 已登录不再显示登录页
  } else {
    next();
  }
});
```

## 多租户数据隔离

**MyBatis-Plus TenantLineHandler 自动隔离**：

```java
// code/backend/.../config/MyBatisPlusConfig.java
TenantLineInnerInterceptor tenantInterceptor = new TenantLineInnerInterceptor();
tenantInterceptor.setTenantLineHandler(new TenantLineHandler() {
    @Override
    public Expression getTenantId() {
        return new StringValue(UserContextHolder.getSystemId());
    }

    @Override
    public String getTenantIdColumn() {
        return "system_id";
    }

    @Override
    public boolean ignoreTable(String tableName) {
        // 标准数据项和码值全局可见，不走租户过滤
        return "std_data_item".equalsIgnoreCase(tableName)
            || "std_code_value".equalsIgnoreCase(tableName);
    }
});
```

**规则**：
- `tbl_design` 和 `api_design` 表自动注入 `WHERE system_id = ?`
- `std_data_item` 和 `std_code_value` 全局可见
- 用户只能操作自己所属系统的数据

## 密码安全

```java
// 存储：BCrypt 加密
@Service
public class SysUserServiceImpl {
    private final BCryptPasswordEncoder passwordEncoder;

    public SysUser createUser(CreateUserRequest request) {
        String encodedPassword = passwordEncoder.encode(request.getPassword());
        user.setPassword(encodedPassword);
        // ...
    }
}
```

## 提交前安全检查清单

- [ ] 无硬编码密钥（JWT Secret、密码、Token）
- [ ] 配置文件中的敏感值使用环境变量或外部配置
- [ ] 所有用户输入已校验（`@Valid` + `@NotBlank`）
- [ ] SQL 注入防护（MyBatis-Plus 参数化查询 + LambdaQueryWrapper）
- [ ] 多租户隔离正确（TenantLineHandler 注入 `WHERE system_id = ?`）
- [ ] 错误消息不泄露敏感数据（不返回堆栈、数据库结构、内部路径）
- [ ] BCrypt 加密所有密码
- [ ] JWT Token 有过期时间
- [ ] 前端 401 时清除 token 并跳转登录

## 常见安全漏洞防范

| 漏洞 | 当前防范方式 | 状态 |
|------|-------------|------|
| SQL 注入 | MyBatis-Plus 参数化查询 + LambdaQueryWrapper | ✅ 已覆盖 |
| XSS | Vue 模板自动转义 + Element UI | ✅ 基础防护 |
| CSRF | JWT Bearer Token 无状态认证 | ⚠️ 无 CSRF Token |
| IDOR (越权) | TenantLineHandler 自动注入租户条件 | ✅ 已覆盖 |
| 敏感数据泄露 | 日志不输出密码；错误消息不返回堆栈 | ⚠️ 需审查 `e.getMessage()` 内容 |
| 暴力破解 | 无登录限流 | ⚠️ 待实现 |
