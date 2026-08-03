---
paths:
  - "**/*.java"
  - "**/*.vue"
  - "**/*.js"
  - "**/*.xml"
---

# 代码模式规范（Patterns）

> 本文件基于项目实际代码总结。保持一致性比"最好"更重要。

## API 响应格式

项目统一使用 `Result<T>` 包装所有 REST 响应：

```java
// code/backend/.../common/Result.java
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> {
    private int code;      // 200 = 成功, 400 = 参数错误, 401 = 未认证, 404 = 不存在, 500 = 服务端错误
    private String message;
    private T data;

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data);
    }

    public static <T> Result<T> success() {
        return new Result<>(200, "success", null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null);
    }
}
```

Controller 中使用：
```java
@GetMapping
public Result<List<TblDesign>> list(@RequestParam(required = false) String keyword) {
    return Result.success(tblDesignService.listDesigns(keyword));
}

@GetMapping("/{id}")
public Result<Map<String, Object>> getById(@PathVariable Long id) {
    TblDesign design = tblDesignService.getDesignWithFields(id);
    if (design == null) {
        return Result.error(404, "表设计不存在");
    }
    return Result.success(buildResult(design));
}
```

> **导出接口例外**：Excel 导出等文件下载接口直接写入 `HttpServletResponse`，不包装 `Result`。

---

## Entity 实体模式

使用 MyBatis-Plus 注解。两种等价风格均可接受：

### 风格 A：`@Getter @Setter` + 显式 `@TableField`（Generator 生成）

```java
@Getter
@Setter
@TableName("tbl_design")
public class TblDesign implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @TableField("table_code")
    private String tableCode;

    @TableField("schema_name")
    private String schemaName;
}
```

### 风格 B：`@Data` + 自动映射（手写）

```java
@Data
@TableName("api_design")
public class ApiDesign implements Serializable {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String serviceCode;    // 自动映射为 service_code
    private String serviceCnName;  // 自动映射为 service_cn_name
}
```

**规则**：
- 所有实体必须 `implements Serializable`
- 主键使用 `@TableId(type = IdType.AUTO)`（数据库自增 BIGINT）
- 风格 A 每个字段显式标注 `@TableField`；风格 B 依赖 MyBatis-Plus 驼峰转下划线

---

## Mapper 数据访问模式

```java
// 基础 Mapper：继承 BaseMapper 即可获得 CRUD
public interface SysUserMapper extends BaseMapper<SysUser> {
}

// 带自定义查询的 Mapper
public interface TblFieldMapper extends BaseMapper<TblField> {
    // 注解方式 — 简单 SQL
    @Select("SELECT COALESCE(MAX(sort_order), 0) FROM tbl_field WHERE table_design_id = #{designId}")
    Integer selectMaxSortOrder(@Param("designId") Long designId);
}

// 复杂 SQL 使用 XML 映射
// code/backend/src/main/resources/mapper/ApiMessageFieldMapper.xml
```

**规则**：
- 接口继承 `BaseMapper<Entity>`
- 简单 SQL 用 `@Select` 注解
- 复杂 SQL（多表关联、动态条件）用 XML mapper 文件
- 类型安全查询用 `LambdaQueryWrapper`（避免字符串字段名）

---

## Service 层模式

### 接口定义

```java
public interface TblDesignService extends IService<TblDesign> {
    TblDesign createDesign(TableDesignRequest request);
    TblDesign updateDesign(Long id, TableDesignUpdateRequest request);
    List<TblDesign> listDesigns(String keyword, String status);
    TblDesign getDesignWithFields(Long id);
}
```

### 实现类

```java
@Slf4j
@Service
@RequiredArgsConstructor
public class TblDesignServiceImpl
        extends ServiceImpl<TblDesignMapper, TblDesign>
        implements TblDesignService {

    private final TblFieldMapper tblFieldMapper;
    private final StdDataItemMapper stdDataItemMapper;

    @Override
    @Transactional
    public TblDesign createDesign(TableDesignRequest request) {
        // 1. 业务校验
        Long count = baseMapper.selectCount(
            new LambdaQueryWrapper<TblDesign>()
                .eq(TblDesign::getTableCode, request.getTableCode()));
        if (count > 0) {
            throw new BusinessException("库表编号已存在: " + request.getTableCode());
        }

        // 2. 构建实体
        TblDesign design = new TblDesign();
        BeanUtils.copyProperties(request, design);
        design.setStatus("DRAFT");

        // 3. 持久化
        baseMapper.insert(design);
        log.info("表设计创建成功, id={}", design.getId());
        return design;
    }
}
```

**规则**：
- 接口继承 MyBatis-Plus `IService<T>`，实现类继承 `ServiceImpl<M, T>`
- 注解组合：`@Slf4j` + `@Service` + `@RequiredArgsConstructor`
- **所有写操作加 `@Transactional`**
- 构造器注入依赖（`private final` + Lombok `@RequiredArgsConstructor`）
- 业务校验失败抛出 `BusinessException`（中文消息）
- 日志用 SLF4J（`@Slf4j` 提供的 `log` 对象）
- `baseMapper` 来自父类 `ServiceImpl`，提供全套 CRUD
- 查询用 `LambdaQueryWrapper` 实现类型安全

---

## Controller 层模式

```java
@Api(tags = "表设计")
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TblDesignController {

    private final TblDesignService tblDesignService;

    @ApiOperation("表列表")
    @GetMapping
    public Result<List<TblDesign>> list(
            @ApiParam("搜索") @RequestParam(required = false) String keyword,
            @ApiParam("状态筛选") @RequestParam(required = false) String status) {
        return Result.success(tblDesignService.listDesigns(keyword, status));
    }

    @ApiOperation("创建表设计")
    @PostMapping
    public Result<TblDesign> create(@Valid @RequestBody TableDesignRequest request) {
        return Result.success(tblDesignService.createDesign(request));
    }

    @ApiOperation("表详情（含字段）")
    @GetMapping("/{id}")
    public Result<Map<String, Object>> getById(@PathVariable Long id) {
        // ...
    }
}
```

**规则**：
- `@Api(tags = "...")` 用于 Knife4j/Swagger 分组
- `@RestController` + `@RequestMapping("/api/...")`
- `@RequiredArgsConstructor` 构造器注入
- Swagger 文档注解：`@ApiOperation`、`@ApiParam`
- 需要校验的 `@RequestBody` 参数加 `@Valid`
- URL 风格：RESTful（`GET /api/tables`、`POST /api/tables`、`GET /api/tables/{id}`）
- Action 类操作允许动词结尾：`POST /api/tables/{id}/submit-review`、`POST /api/tables/{id}/approve`

---

## DTO 模式

```java
@Data
public class TableDesignRequest {
    @NotBlank(message = "库表编号不能为空")
    private String tableCode;

    private String schemaName;

    @NotBlank(message = "表英文名不能为空")
    private String tableEnName;

    @NotBlank(message = "表中文名不能为空")
    private String tableCnName;

    private List<FieldRequest> fields;
}
```

**规则**：
- 使用 `@Data`（Lombok）
- 输入 DTO 命名：`XxxRequest`；输出 DTO：`XxxResponse`
- 校验注解：`@NotBlank`（最常用）、`@NotEmpty`（集合）
- 校验消息用中文

---

## 异常处理模式

### 业务异常类

```java
// code/backend/.../common/BusinessException.java
@Getter
public class BusinessException extends RuntimeException {
    private final int code;

    public BusinessException(String message) {
        super(message);
        this.code = 500;
    }

    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
    }
}
```

### 全局异常处理器

```java
// code/backend/.../common/GlobalExceptionHandler.java
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(BusinessException.class)
    public Result<?> handleBusinessException(BusinessException e) {
        log.warn("业务异常: {}", e.getMessage());
        return Result.error(e.getCode(), e.getMessage());
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Result<?> handleValidationException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getFieldErrors().stream()
                .map(f -> f.getField() + ": " + f.getDefaultMessage())
                .reduce((a, b) -> a + "; " + b)
                .orElse("参数校验失败");
        return Result.error(400, msg);
    }

    @ExceptionHandler(Exception.class)
    public Result<?> handleException(Exception e) {
        log.error("系统异常", e);
        return Result.error(500, "系统异常: " + e.getMessage());
    }
}
```

**规则**：
- 业务异常用 `throw new BusinessException("xxx")`（默认 code=500）
- 全局兜底：`@RestControllerAdvice` + `@ExceptionHandler`
- 警告级别异常只 `log.warn`，系统异常 `log.error`

---

## 状态机模式

所有设计实体使用枚举字符串状态机，在 Service 层校验流转：

```
DRAFT ──提交审核──→ PENDING ──审核通过──→ PUBLISHED
  ↑                    │
  └─── 审核驳回 ────────┘
```

```java
// 状态校验示例
if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
    throw new BusinessException("只有草稿或已驳回状态才能编辑");
}
```

---

## 前端 Axios 请求模式

```javascript
// code/frontend/src/utils/request.js
import axios from 'axios';

const request = axios.create({
  baseURL: '/api',
  timeout: 30000
});

// 请求拦截器：注入 JWT
request.interceptors.request.use(config => {
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = 'Bearer ' + token;
  }
  return config;
});

// 响应拦截器：统一错误处理
request.interceptors.response.use(
  res => {
    if (res.data.code !== 200) {
      return Promise.reject(new Error(res.data.message || '请求失败'));
    }
    return res;
  },
  error => {
    if (error.response?.status === 401) {
      localStorage.removeItem('token');
      window.location.href = '/login';
    }
    return Promise.reject(error);
  }
);

export default request;
```

## Vue 组件模式

### Options API（Vue 2）

```javascript
export default {
  name: 'TableList',
  data() {
    return {
      list: [],
      loading: false,
      keyword: ''
    };
  },
  created() {
    this.fetchList();
  },
  methods: {
    async fetchList() {
      this.loading = true;
      try {
        const res = await request.get('/tables', { params: { keyword: this.keyword } });
        this.list = res.data || [];
      } catch (e) {
        this.$message.error('加载失败');
      } finally {
        this.loading = false;
      }
    }
  }
};
```

### Vuex Store 模式

```javascript
// code/frontend/src/store/index.js — 单文件，无 modules
export default new Vuex.Store({
  state: {
    token: localStorage.getItem('token') || '',
    user: JSON.parse(localStorage.getItem('user') || 'null'),
    currentRole: localStorage.getItem('currentRole') || ''
  },
  getters: {
    isLoggedIn: state => !!state.token,
    canAdmin: state => state.currentRole === 'admin'
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token;
      localStorage.setItem('token', token);
    },
    LOGOUT(state) {
      state.token = '';
      state.user = null;
      state.currentRole = '';
      localStorage.clear();
    }
  }
});
```
