# Phase 3 技术方案设计

> 创建: 2026-08-04 | 层4 产出 | 基于 brainstorming 用户确认

## 变更概述

Phase 2 完成后 gap 分析发现 7 个问题（原 9 个中去掉不存在的 Task 1 `this.$http` bug），按优先级排列：

| # | 类型 | 说明 | 优先级 |
|---|------|------|--------|
| 2 | Bug | 表导出 Excel 流重复写入 | P0 |
| 3 | Bug | 工作台统计缺少接口数据 | P0 |
| 4 | Feature | 列表接口统一加分页 | P0 |
| 5 | Feature | ApiDesign 版本 Diff/回滚 API | P0 |
| 6 | Feature | Service 操作日志 AOP | P1 |
| 7 | Feature | 乐观锁并发编辑保护 | P1 |
| 8 | Feature | 表设计索引管理 UI | P1 |
| 9 | Refactor | Excel 导出逻辑下沉 Service | P2 |

## 技术决策

| 决策 | 方案 | 理由 |
|------|------|------|
| D1: 操作日志 | AOP `@OperationLog` 注解 + `@Around` 切面 | 不侵入业务代码，加新操作只需加注解 |
| D2: 分页 | MyBatis-Plus `Page<T>` + `selectPage()` | 已有 `PaginationInnerInterceptor`，不引入新依赖 |
| D3: 乐观锁 | `updatedTime` 比对 | `updated_time` 字段已存在，不需改 schema |
| D4: 导出 | Apache POI `XSSFWorkbook` | 项目已依赖，不需要额外引入 |

---

## 各任务实现方案

### Task 2: 表导出 Excel 流修复

**文件**: `TblDesignController.java`

**问题**: 第 138-141 行 EasyExcel 先写入 `response.getOutputStream()`，第 146 行 `exportWithPOI()` 再次写入 → 流已关闭。

**修复**: 删除 EasyExcel 写入块（第 137-141 行），仅保留 `exportWithPOI()` 调用。

```java
// 删除这几行:
// com.alibaba.excel.EasyExcel.write(response.getOutputStream())
//         .sheet("库结构")
//         .head(sheet1Head())
//         .doWrite(sheet1Data(design, batchNo));
```

---

### Task 3: 工作台统计修正

**后端**: `HomeController.java`
- 注入 `ApiDesignMapper`
- stats() 增加 `apis`（总数）和 `pendingApis`（PENDING 状态数）

```java
data.put("apis", apiDesignMapper.selectCount(null));
data.put("pendingApis", apiDesignMapper.selectCount(
    new LambdaQueryWrapper<ApiDesign>().eq(ApiDesign::getStatus, "PENDING")));
```

**前端**: `Home.vue`
- 确认是否有硬编码 MVP ticket 列表，有则删除
- 确认统计卡片是否展示 `apis` / `pendingApis`

---

### Task 4: 列表分页

**后端模式**（3 个 Controller 统一，**向后兼容：不传分页参数时返回全量数据**）：

```java
// Controller — 使用 Integer 而非 int，避免 Spring 默认注入 0 而非 null
@GetMapping
public Result<?> list(
    @RequestParam(required = false) String keyword,
    @RequestParam(required = false) String status,
    @RequestParam(required = false) Integer pageNum,
    @RequestParam(required = false) Integer pageSize) {
    return Result.success(service.listXxx(keyword, status, pageNum, pageSize));
}

// Service — pageNum/pageSize 为 null 时返回全量 List，否则返回 IPage
public Object listDesigns(String keyword, String status, Integer pageNum, Integer pageSize) {
    LambdaQueryWrapper<TblDesign> wrapper = new LambdaQueryWrapper<>();
    if (StringUtils.hasText(keyword)) {
        wrapper.and(w -> w.like(TblDesign::getTableCnName, keyword)
                         .or().like(TblDesign::getTableEnName, keyword));
    }
    if (StringUtils.hasText(status)) {
        wrapper.eq(TblDesign::getStatus, status);
    }
    wrapper.orderByDesc(TblDesign::getUpdatedTime);

    // 向后兼容: 不传分页参数时返回全量 List
    if (pageNum == null || pageSize == null) {
        return baseMapper.selectList(wrapper);
    }
    // 传了分页参数时返回 IPage
    Page<TblDesign> page = new Page<>(pageNum, pageSize);
    return baseMapper.selectPage(page, wrapper);
}
```

**返回格式**: 分页时 MyBatis-Plus `IPage<T>` 序列化为:
```json
{ "code": 200, "data": { "records": [...], "total": 100, "current": 1, "pages": 10, "size": 10 } }
```
全量时 `data` 直接是数组。前端通过 `res.data.records` 是否存在区分两种格式。

**前端模式**（TableList / ApiList / UserManagement 统一）:
```vue
<el-pagination
  background
  layout="total, sizes, prev, pager, next"
  :total="total"
  :page-size="pageSize"
  :current-page="pageNum"
  @size-change="handleSizeChange"
  @current-change="handlePageChange"
/>
```

```javascript
data() { return { pageNum: 1, pageSize: 10, total: 0 }; },
methods: {
  async fetchList() {
    const res = await request.get('/tables', { params: { keyword, status, pageNum: this.pageNum, pageSize: this.pageSize } });
    this.list = res.data.records;
    this.total = res.data.total;
  },
  handlePageChange(page) { this.pageNum = page; this.fetchList(); },
  handleSizeChange(size) { this.pageSize = size; this.pageNum = 1; this.fetchList(); }
}
```

**涉及文件**:
| 层 | 文件 |
|----|------|
| Controller | `TblDesignController.java`, `ApiDesignController.java`, `SysUserController.java` |
| Service 接口 | `TblDesignService.java`, `ApiDesignService.java`, `SysUserService.java` |
| Service 实现 | `TblDesignServiceImpl.java`, `ApiDesignServiceImpl.java`, `SysUserServiceImpl.java` |
| 前端 | `TableList.vue`, `ApiList.vue`, `UserManagement.vue` |

---

### Task 5: 版本 Diff/回滚 API

**第一步**: `ApiDesignService` 接口新增方法声明:
```java
List<ApiDesignVersion> getVersions(Long designId);
ApiDesignVersion getVersionDetail(Long versionId);
Map<String, Object> diffVersions(Long designId, Long v1, Long v2);
ApiDesign rollbackToVersion(Long designId, Long versionId);
```

**第二步**: `ApiDesignServiceImpl` 实现:
- `getVersions` / `getVersionDetail` — 已有实现，加 `@Override`
- `diffVersions` — 读取两个版本快照 JSON，递归对比报文树：新增字段(绿)、删除字段(红)、修改属性(黄)
- `rollbackToVersion` — 读取快照 JSON，反序列化为 ApiDesign + ApiMessageField 列表，覆盖当前数据，生成新版本号

**第三步**: `ApiDesignController` 去掉强制转型，新增端点:
```java
@GetMapping("/{id}/versions/diff")
public Result<Map<String, Object>> diffVersions(@PathVariable Long id,
    @RequestParam Long v1, @RequestParam Long v2) {
    return Result.success(apiDesignService.diffVersions(id, v1, v2));
}

@PostMapping("/{id}/versions/{versionId}/rollback")
public Result<ApiDesign> rollback(@PathVariable Long id, @PathVariable Long versionId) {
    return Result.success(apiDesignService.rollbackToVersion(id, versionId));
}
```

---

### Task 6: 操作日志 AOP

**新增文件**:
1. `annotation/OperationLog.java`:
```java
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface OperationLog {
    String targetType();   // TABLE / API
    String operationType(); // 创建 / 编辑 / 提交审核 / 审核通过 / 驳回 / 回滚
}
```

2. `aspect/OperationLogAspect.java`:
```java
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {
    private final OperationLogMapper logMapper;

    @Around("@annotation(opLog)")
    public Object around(ProceedingJoinPoint pjp, OperationLog opLog) throws Throwable {
        Object result = pjp.proceed(); // 执行目标方法（事务内）
        // 方法正常返回后记录日志
        OperationLog log = new OperationLog();
        log.setTargetType(opLog.targetType());
        log.setOperationType(opLog.operationType());
        log.setOperatorId(UserContextHolder.getUserId());
        log.setOperatedTime(LocalDateTime.now());
        // 从方法参数中提取 targetId...
        logMapper.insert(log);
        return result;
    }
}
```

**注解添加位置**:
| Service | 方法 | targetType | operationType |
|---------|------|-----------|---------------|
| TblDesignServiceImpl | createDesign | TABLE | 创建 |
| TblDesignServiceImpl | updateDesign | TABLE | 编辑 |
| TblDesignServiceImpl | submitForReview | TABLE | 提交审核 |
| TblDesignServiceImpl | rollbackToVersion | TABLE | 回滚 |
| ApiDesignServiceImpl | createDesign | API | 创建 |
| ApiDesignServiceImpl | updateDesign | API | 编辑 |
| ApiDesignServiceImpl | submitForReview | API | 提交审核 |
| ApiDesignServiceImpl | approveDesign | API | 审核通过 |
| ApiDesignServiceImpl | rejectDesign | API | 审核驳回 |
| ApiDesignServiceImpl | rollbackToVersion | API | 回滚 |
| TblDesignServiceImpl | exportToExcel | TABLE | 导出 |
| ApiDesignServiceImpl | exportToExcel | API | 导出 |

**审核相关**: approveDesign 和 rejectDesign 在 ReviewRecordController 中调用 Service，审核操作日志也可直接加注解。

**查询端点**: `OperationLogController` 已存在，确认 `GET /api/operations` 支持 `targetType`/`targetId`/`operationType` 筛选。

---

### Task 7: 乐观锁

**后端**: Service.updateDesign() 方法增加比对逻辑

```java
// TblDesignServiceImpl.updateDesign() 开头增加:
if (request.getUpdatedTime() != null
    && !request.getUpdatedTime().equals(design.getUpdatedTime())) {
    // 重新查询最新数据返回
    TblDesign latest = baseMapper.selectById(id);
    throw new BusinessException(409, "数据已被他人更新，请刷新后重试。最新更新时间: " + latest.getUpdatedTime());
}
```

**DTO 修改**: `TableDesignUpdateRequest` 和 `ApiDesignUpdateRequest` 新增:
```java
private LocalDateTime updatedTime;
```

**前端**: 编辑页加载详情时:
```javascript
this.loadedUpdatedTime = res.data.design.updatedTime;
```
保存时:
```javascript
const res = await request.put(`/tables/${id}`, { ...form, updatedTime: this.loadedUpdatedTime });
// 保存成功后更新本地 updatedTime
this.loadedUpdatedTime = res.data.updatedTime;
```
409 错误处理（在 `request.js` 拦截器或页面 catch 中）:
```javascript
if (error.response?.status === 409) {
  this.$message.warning('数据已被他人更新，请刷新页面后重试');
  this.fetchDetail(); // 重新加载最新数据
}
```

---

### Task 8: 索引管理 UI

**后端**: 
- `TblIndexService` / `TblIndexMapper` 已存在
- `TblDesignServiceImpl.generateDDL()` 增加索引拼接:
```java
// 读取索引列表
List<TblIndex> indexes = tblIndexMapper.selectList(
    new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, designId));
// MySQL DDL 中拼入:
for (TblIndex idx : indexes) {
    String fields = parseIndexFields(idx.getFieldList()); // JSON → "col1, col2"
    if ("UNIQUE".equals(idx.getIndexType())) {
        ddl.append("  UNIQUE KEY ").append(idx.getIndexName()).append(" (").append(fields).append("),\n");
    } else {
        ddl.append("  KEY ").append(idx.getIndexName()).append(" (").append(fields).append("),\n");
    }
}
```
- 创建/更新表设计时同步保存索引（`@Transactional` 内先删后插）

**前端**: `TableEdit.vue` 右侧面板字段列表下方增加索引区域:
```vue
<!-- 索引配置 -->
<el-divider>索引配置</el-divider>
<el-table :data="indexes" size="small">
  <el-table-column prop="indexName" label="索引名称" />
  <el-table-column label="类型">
    <template slot-scope="{row}">{{ row.indexType === 'UNIQUE' ? '唯一索引' : '普通索引' }}</template>
  </el-table-column>
  <el-table-column prop="fieldList" label="包含字段" />
  <el-table-column label="操作" width="80">
    <template slot-scope="{row}">
      <el-button type="text" @click="removeIndex(row)">删除</el-button>
    </template>
  </el-table-column>
</el-table>
<el-button size="small" type="primary" @click="showIndexDialog">添加索引</el-button>
```

**弹窗表单**: 索引名称（el-input）+ 类型（el-select: NORMAL/UNIQUE）+ 字段（el-select multiple，列出当前表已有字段）

---

### Task 9: 导出逻辑下沉 Service

**TblDesignController.export()** → 替换为:
```java
@GetMapping("/{id}/export")
public void export(@PathVariable Long id, HttpServletResponse response) throws IOException {
    tblDesignService.exportToExcel(id, response);
}
```

**TblDesignService** 新增 + **TblDesignServiceImpl** 实现:
```java
void exportToExcel(Long id, HttpServletResponse response) throws IOException;
```
将 Controller 中的 `exportWithPOI`、`sheet1Head`、`sheet1Data`、`sheet2Head`、`sheet2Data` 移入，同时修复 Task 2 的 EasyExcel bug（确保 Service 版不存在此 bug）。

**ApiDesignController.export()** → 替换为:
```java
@GetMapping("/{id}/export")
public void export(@PathVariable Long id, HttpServletResponse response) throws IOException {
    apiDesignService.exportToExcel(id, response);
}
```

**ApiDesignService** 已有 `generateExcelExport` 空壳，替换为 `exportToExcel`。

---

## 执行顺序

```
Task 2 (Bug fix: 1 行删除) ──→ Task 3 (Home stats: 2 文件)
    ↓
Task 5 (版本 API: 3 文件, 无前端依赖)
    ↓
Task 6 (操作日志: 新文件 + 注解, 独立模块)
    ↓
Task 7 (乐观锁: DTO + Service + 前端)
    ↓
Task 9 (导出下沉: 6 文件, 重构)
    ↓
Task 4 (分页: 11 文件, 改动面最大, 排最后以积累上下文)
    ↓
Task 8 (索引 UI: 3 文件, 依赖分页后的 TableEdit 结构)
```

按依赖排序：独立修复 → 独立新功能 → 依赖性的改造。

---

## 风险与缓解

| 风险 | 缓解 |
|------|------|
| 乐观锁 409 误报 | 仅比对 `updatedTime`，同用户连续保存不拦截 |
| AOP 切面返回 null targetId | 从 `pjp.getArgs()` 提取第一个 Long 参数作为 targetId；无法提取时 fallback 到 null |
| 分页改造破坏现有前端 | `IPage<T>` 序列化后字段不同（`records` vs 直接数组），前端需同步适配 `res.data.records` |
| 索引 UI 复杂度 | 复用现有 `tbl_index` 表和 Service，前端弹窗简洁设计 |
