---
paths:
  - "**/*.java"
  - "**/*.xml"
  - "**/*.yml"
  - "**/*.vue"
---

# 性能规范（Performance）

> 针对本项目 Spring Boot + Vue 2 + MySQL 技术栈的性能优化指南。

## 数据库查询优化

### 索引策略

- 所有实体表的主键使用 `BIGINT AUTO_INCREMENT`
- 外键关联字段（如 `tbl_field.table_design_id`、`api_message_field.api_design_id`）必须建索引
- 状态字段（`status`）频繁用于筛选，需建普通索引
- 编号/编码字段（`table_code`、`data_item_code`）需建唯一索引

```sql
-- ✅ 典型索引配置
CREATE TABLE tbl_design (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    table_code VARCHAR(100) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    system_id VARCHAR(50),
    UNIQUE KEY uk_table_code (table_code),
    KEY idx_status (status),
    KEY idx_system_id (system_id)
);
```

### 查询原则

```java
// ✅ 使用 LambdaQueryWrapper 条件查询 + 分页
IPage<TblDesign> page = designMapper.selectPage(
    new Page<>(pageNum, pageSize),
    new LambdaQueryWrapper<TblDesign>()
        .eq(TblDesign::getStatus, "PUBLISHED")
        .orderByDesc(TblDesign::getUpdatedAt)
);

// ❌ 避免 SELECT * 然后内存过滤
List<TblDesign> all = designMapper.selectList(null);
all.stream().filter(d -> "PUBLISHED".equals(d.getStatus())).collect(toList());

// ❌ 避免 N+1 查询
for (TblDesign design : designs) {
    List<TblField> fields = fieldMapper.selectList(
        new LambdaQueryWrapper<TblField>()
            .eq(TblField::getTableDesignId, design.getId()));  // 每条记录一次查询
}

// ✅ 批量查询或 JOIN
List<Long> designIds = designs.stream().map(TblDesign::getId).collect(toList());
List<TblField> allFields = fieldMapper.selectList(
    new LambdaQueryWrapper<TblField>()
        .in(TblField::getTableDesignId, designIds));
```

## MyBatis-Plus 分页

所有列表接口必须使用分页：

```java
// 配置分页插件（已在 MyBatisPlusConfig 中注册）
@Bean
public MybatisPlusInterceptor mybatisPlusInterceptor() {
    MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
    interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
    return interceptor;
}

// Service 中使用
public IPage<TblDesign> listDesigns(int pageNum, int pageSize, String keyword) {
    Page<TblDesign> page = new Page<>(pageNum, pageSize);
    LambdaQueryWrapper<TblDesign> wrapper = new LambdaQueryWrapper<>();
    if (StringUtils.hasText(keyword)) {
        wrapper.like(TblDesign::getTableCnName, keyword)
               .or()
               .like(TblDesign::getTableEnName, keyword);
    }
    return baseMapper.selectPage(page, wrapper);
}
```

## Excel 处理

- **导入**：EasyExcel 流式 SAX 解析，支持大数据量；使用 `@Async` 异步处理，避免阻塞请求
- **导出**：Apache POI `XSSFWorkbook`，构建完一次性写入 `HttpServletResponse`
- 导入导出不做全量内存加载

## 异步处理

耗时的导入操作使用 `@Async`：

```java
@Async
public CompletableFuture<Void> asyncImport(MultipartFile file) {
    // EasyExcel 流式读取 + 逐行处理
    EasyExcel.read(file.getInputStream(), StdDataItem.class, new DataItemListener()).sheet().doRead();
    return CompletableFuture.completedFuture(null);
}
```

> 需在 `SloganApplication` 或配置类上添加 `@EnableAsync`。

## 前端性能

### Table 虚拟滚动

Element UI 的 `el-table` 在数据量超过 500 行时可能卡顿。建议：
- 列表页使用服务端分页（`el-pagination`）
- 树形数据如果节点较多，使用懒加载（`el-tree` 的 `lazy` 模式）

### 组件懒加载

所有页面组件已使用动态 `import()` 实现按路由拆分：

```javascript
// ✅ 懒加载
{ path: 'tables', component: () => import('@/views/TableList.vue') }

// ❌ 同步导入
import TableList from '@/views/TableList.vue';
```

## 构建与构建失败排查

### Maven 构建

```bash
# 后端
cd code/backend
mvn clean package -DskipTests

# 前端
cd code/frontend
npm run build
```

### 构建失败排查流程

```
构建失败
  ↓
① 分析错误信息（Maven 输出 / npm 输出）
  ↓
② 定位出错文件/模块
  ↓
③ 增量修复（一次修一个错误）
  ↓
④ 重新编译验证
  ↓
⑤ 重复直至通过
```

### 常见问题

| 现象 | 可能原因 | 解决 |
|------|---------|------|
| Maven 编译失败 | JDK 版本不匹配（需要 Java 8） | `java -version` 确认版本 |
| Maven 依赖冲突 | `pom.xml` 中重复或冲突的依赖 | `mvn dependency:tree` 排查 |
| npm install 失败 | Node 版本不兼容 | 使用 Node 14+ (`nvm use 14`) |
| 前端构建 OOM | `node_modules` 膨胀 | `rm -rf node_modules && npm install` |
| Lombok 注解不生效 | IDE 未安装 Lombok 插件 | IDEA: Preferences → Plugins → Lombok |

### 如果构建反复失败

1. 清除缓存：`mvn clean`、`rm -rf node_modules/.cache`
2. 检查 `application.yml` 中的数据库连接配置
3. 确保数据库已运行且 DDL 已执行（`wiki/reference/ddl/` 下的 SQL 脚本）
4. 逐模块排查：先确认 Mapper 测试通过，再 Service，最后 Controller

## JVM 调优

```bash
# 生产部署建议
java -jar slogan.jar \
  -Xms512m -Xmx1024m \
  -XX:+UseG1GC \
  -Dspring.profiles.active=prod
```
