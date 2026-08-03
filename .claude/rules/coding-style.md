---
paths:
  - "**/*.java"
  - "**/*.vue"
  - "**/*.js"
  - "**/*.xml"
  - "**/*.sql"
---

# Java / Vue 编码规范

> 本文件基于项目实际代码总结。所有代码都应遵循这些规则。

## Java 编码规范

### 包结构

按技术层分包，各层内按业务模块分子包：

```
com.ccb.slogan/
  SloganApplication.java        # Spring Boot 入口
  common/                       # Result, BusinessException, GlobalExceptionHandler
  config/                       # @Configuration: Security, CORS, MyBatis-Plus, Knife4j, WebMvc
  controller/                   # REST 控制器
  dto/                          # XxxRequest / XxxResponse
  entity/                       # MyBatis-Plus 实体 (implements Serializable)
  mapper/                       # Mapper 接口 (extends BaseMapper)
  security/                     # JWT: TokenProvider, AuthenticationFilter, UserDetailsService
  service/                      # Service 接口 (extends IService)
  service/impl/                 # Service 实现 (extends ServiceImpl, implements Interface)
```

### 命名规范

| 类别 | 规范 | 示例 |
|------|------|------|
| 类/接口 | PascalCase | `TblDesignService`, `ApiDesignController` |
| 方法/变量 | camelCase | `createDesign`, `tableCode`, `maxSortOrder` |
| 常量 | UPPER_SNAKE_CASE | `TOKEN_PREFIX` |
| 包名 | 全小写 | `com.ccb.slogan.service.impl` |
| Entity | 名词，与表名对应 | `TblDesign` → `tbl_design`, `SysUser` → `sys_user` |
| Service 接口 | `{Entity}Service` | `TblDesignService` |
| Service 实现 | `{Entity}ServiceImpl` | `TblDesignServiceImpl` |
| Controller | `{Entity}Controller` | `SysUserController` |
| Mapper | `{Entity}Mapper` | `TblDesignMapper` |
| DTO 输入 | `{Entity}{Action}Request` | `TableDesignRequest`, `LoginRequest` |
| DTO 输出 | `{Entity}Response` | `LoginResponse` |
| Boolean 变量 | is/has/can/should 前缀 | `isActive`, `hasPermission` |

### Lombok 使用

使用 Lombok 减少样板代码，但不滥用：

```java
// ✅ Entity: @Getter @Setter（显式控制）
@Getter
@Setter
@TableName("tbl_design")
public class TblDesign implements Serializable { ... }

// ✅ Entity: @Data（简洁等价，允许）
@Data
@TableName("api_design")
public class ApiDesign implements Serializable { ... }

// ✅ Service: 标准组合
@Slf4j
@Service
@RequiredArgsConstructor
public class TblDesignServiceImpl extends ServiceImpl<TblDesignMapper, TblDesign>
        implements TblDesignService { ... }

// ✅ DTO: @Data
@Data
public class TableDesignRequest { ... }

// ❌ 避免在实体上同时使用 @Data 和 @EqualsAndHashCode(callSuper = true)
//    会导致继承场景下的 equals/hashCode 问题
```

### 依赖注入

**全部使用构造器注入**：

```java
// ✅ Lombok @RequiredArgsConstructor 自动生成构造器
@RequiredArgsConstructor
public class TblDesignController {
    private final TblDesignService tblDesignService;
    private final TblFieldMapper tblFieldMapper;
}

// ❌ 字段注入
@Autowired
private TblDesignService service;
```

### MyBatis-Plus 查询

优先使用 `LambdaQueryWrapper` 进行类型安全查询：

```java
// ✅ 类型安全
List<TblDesign> list = designMapper.selectList(
    new LambdaQueryWrapper<TblDesign>()
        .eq(TblDesign::getStatus, "DRAFT")
        .eq(TblDesign::getSystemId, UserContextHolder.getSystemId())
        .orderByDesc(TblDesign::getCreatedAt)
);

// ✅ 分页
Page<TblDesign> page = new Page<>(pageNum, pageSize);
IPage<TblDesign> result = designMapper.selectPage(page, queryWrapper);

// ❌ 避免字符串字段名（重构不安全）
new QueryWrapper<TblDesign>().eq("status", "DRAFT")
```

### 事务管理

**所有写操作必须加 `@Transactional`**：

```java
@Override
@Transactional
public TblDesign createDesign(TableDesignRequest request) {
    // ...
}

@Override
@Transactional
public void approveReview(Long id, String comment) {
    // ...
}
```

### 多租户隔离

通过 `UserContextHolder` ThreadLocal 获取当前用户上下文：

```java
// 设置上下文（由 JwtAuthenticationFilter 自动完成）
UserContextHolder.setUserId(userId);
UserContextHolder.setSystemId(systemId);
UserContextHolder.setCurrentRole(role);

// 读取上下文
Long userId = UserContextHolder.getUserId();
String systemId = UserContextHolder.getSystemId();

// 确保清理（Filter 的 finally 块中）
UserContextHolder.clear();
```

> MyBatis-Plus TenantLineHandler 自动为 `tbl_design` 和 `api_design` 表注入 `WHERE system_id = ?`。
> `std_data_item` 和 `std_code_value` 是全局可见的，不走租户过滤。

### 日志

```java
@Slf4j  // Lombok 生成 log 对象
public class XxxService {
    // 信息日志
    log.info("表设计创建成功, id={}", design.getId());

    // 警告（业务异常）
    log.warn("业务异常: {}", e.getMessage());

    // 错误（系统异常）
    log.error("系统异常", e);
}
```

- **禁止**使用 `System.out.println`
- 日志级别：error > warn > info > debug
- 错误消息不泄露密码、token 等敏感数据

---

## Vue 前端编码规范

### 组件结构

所有组件使用 Vue 2 Options API：

```vue
<template>
  <div class="component-name">
    <!-- Element UI 组件 -->
  </div>
</template>

<script>
import request from '@/utils/request';

export default {
  name: 'ComponentName',       // PascalCase
  props: { ... },              // 声明传入属性
  data() { return { ... } },   // 响应式数据
  computed: { ... },           // 计算属性
  watch: { ... },              // 侦听器
  created() { ... },           // 初始化
  methods: { ... }             // 方法
};
</script>

<style scoped>
/* 组件样式 */
</style>
```

### 命名规范

| 类别 | 规范 | 示例 |
|------|------|------|
| 组件 name | PascalCase | `name: 'ApiList'` |
| 组件文件 | PascalCase | `ApiList.vue`, `VersionHistory.vue` |
| JS 文件 | kebab-case | `request.js` |
| Router name | PascalCase | `name: 'ApiEdit'` |
| Route path | kebab-case | `/apis/:id/edit` |
| 变量/方法 | camelCase | `fetchList`, `handleSave` |
| CSS class | kebab-case | `.message-tree-container` |

### API 调用

**统一使用 `request` 工具模块**：

```javascript
// ✅ 导入 request
import request from '@/utils/request';

// GET 请求
const res = await request.get('/tables', { params: { keyword: this.keyword } });

// POST 请求
const res = await request.post('/tables', formData);

// ❌ 不要使用 this.$http（未注册为全局属性）
this.$http.get('/api/apis');  // 会报错！
```

> **已知问题**：`ApiList.vue`、`ApiEdit.vue`、`MessageDesigner.vue`、`VersionHistory.vue` 中使用了未注册的 `this.$http`，需要改为 `import request` 方式。

### 状态管理 (Vuex)

Store 是单文件，无 modules。直接 commit mutations：

```javascript
// 直接 commit — 不使用 actions
this.$store.commit('SET_TOKEN', token);
this.$store.commit('SET_USER', user);

// 读取
this.$store.state.token
this.$store.getters.isLoggedIn
```

### Element UI 使用

```vue
<!-- 表格 -->
<el-table :data="list" v-loading="loading" border stripe>
  <el-table-column prop="name" label="名称" />
  <el-table-column label="操作">
    <template slot-scope="{ row }">
      <el-button type="text" @click="handleEdit(row)">编辑</el-button>
    </template>
  </el-table-column>
</el-table>

<!-- 表单验证 -->
<el-form ref="form" :model="form" :rules="rules">
  <el-form-item label="名称" prop="name">
    <el-input v-model="form.name" />
  </el-form-item>
</el-form>
```

反馈组件：
- `this.$message.success('保存成功')` — toast
- `this.$message.error('保存失败')` — 错误 toast
- `this.$confirm('确定删除？', '提示', { type: 'warning' })` — 确认弹窗
- `v-loading` 指令 — 表格/区域加载态

### 认证与 JWT

- Token 存储在 `localStorage`，通过 Axios 请求拦截器自动注入 `Authorization: Bearer <token>` 头
- 401 时自动清除 token 并跳转登录页
- 角色通过 Vuex getter 判断：`this.$store.getters.canAdmin`、`this.$store.getters.canDesign`

### Router 定义

```javascript
// code/frontend/src/router/index.js
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录', noAuth: true }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/home',
    meta: { requiresAuth: true },
    children: [
      {
        path: 'tables',
        name: 'TableList',
        component: () => import('@/views/TableList.vue'),
        meta: { title: '表设计' }
      }
    ]
  }
];
```

规则：
- History 模式（无 `#`），base `/`
- 所有页面组件使用动态 `import()` 懒加载
- 需要登录的路由加 `meta: { requiresAuth: true }`
- 导航守卫检查 `localStorage` 中是否有 token
