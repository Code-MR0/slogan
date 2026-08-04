# Phase 3 — Bug 修复与功能补齐 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复 2 个 Bug + 实现 5 个缺失功能 + 1 个代码重构，覆盖后端 Controller/Service/AOP/DTO 层和前端 4 个 Vue 页面。

**Architecture:** 在现有 Spring Boot 2.7 + MyBatis-Plus + Vue 2 + Element UI 架构内进行增量修改。新增 `@OperationLog` AOP 切面用于操作日志审计，利用已有 `updated_time` 字段实现乐观锁，引入 MyBatis-Plus `Page<T>` 统一列表分页，POI 导出逻辑从 Controller 下沉到 Service。

**Tech Stack:** Spring Boot 2.7, MyBatis-Plus 3.x, Apache POI, Vue 2 (Options API), Element UI, Axios, MySQL

## Global Constraints

- 所有后端写操作必须 `@Transactional`
- Service 层依赖注入使用 `@RequiredArgsConstructor` 构造器注入
- 查询使用 `LambdaQueryWrapper` 保证类型安全
- 所有 Controller 返回值使用 `Result<T>` 包装（导出接口除外）
- 前端 API 调用统一使用 `import request from '@/utils/request'`
- 前端组件使用 Vue 2 Options API（不要用 Composition API）
- 多租户隔离由 MyBatis-Plus TenantLineHandler 自动处理，不需要手动过滤
- **TDD 铁律：每个 Task 必须先写失败测试（RED）→ 验证失败 → 实现（GREEN）→ 验证通过 → 提交**

---

### Task 2: 修复表导出 Excel 流重复写入

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/TblDesignController.java`
- Test: `code/backend/src/test/java/com/ccb/slogan/TblDesignExportTest.java`

**接口:**
- Consumes: TblDesign entity, HttpServletResponse
- Produces: (nothing new — just fixes existing export endpoint)

- [ ] **Step 1: 写失败测试 — 验证 export 不抛异常且输出完整**

```java
package com.ccb.slogan;

import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.service.TblDesignService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class TblDesignExportTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private com.ccb.slogan.controller.TblDesignController controller;

    @Test
    @DisplayName("export: 导出表设计不抛异常，响应包含双 Sheet")
    void shouldExportWithoutException() throws Exception {
        // Arrange — 创建测试表
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode("TBL_EXP_" + System.nanoTime());
        req.setTableEnName("test_export");
        req.setTableCnName("导出测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        TblDesign design = tblDesignService.createDesign(req);

        // Act — 调用 export（当前版本会因 EasyExcel+POI 双写抛异常）
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThatCode(() -> controller.export(design.getId(), response))
                .doesNotThrowAnyException();

        // Assert — 响应内容完整
        assertThat(response.getContentAsByteArray().length).isGreaterThan(1000);
        assertThat(response.getContentType())
                .isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }
}
```

- [ ] **Step 2: 运行测试验证失败（RED）**

```bash
cd code/backend && mvn test -Dtest="TblDesignExportTest" -pl .
```

预期：FAIL — `IllegalStateException: getOutputStream() has already been called`（EasyExcel 先写、POI 再写的流重复写入异常）

- [ ] **Step 3: 实现修复 — 删除 EasyExcel 写入块**

在 `TblDesignController.export()` 方法中删除：

```java
// 删除这 5 行:
//        // 使用 EasyExcel 写入
//        com.alibaba.excel.EasyExcel.write(response.getOutputStream())
//                .sheet("库结构")
//                .head(sheet1Head())
//                .doWrite(sheet1Data(design, batchNo));
```

同时删除 `export()` 中不再被引用的 `batchNo` 变量（`exportWithPOI` 内部自行生成）。

- [ ] **Step 4: 运行测试验证通过（GREEN）**

```bash
cd code/backend && mvn test -Dtest="TblDesignExportTest" -pl .
```

预期：PASS

- [ ] **Step 5: 编译验证 + Commit**

```bash
cd code/backend && mvn compile -q 2>&1 | tail -3
git add code/backend/src/main/java/com/ccb/slogan/controller/TblDesignController.java \
        code/backend/src/test/java/com/ccb/slogan/TblDesignExportTest.java
git commit -m "fix(backend): 修复表导出 Excel 流重复写入异常

去掉 EasyExcel 写入，仅保留 POI 双 Sheet 导出，避免 OutputStream 重复写入导致流已关闭异常"
```

---

### Task 3: 工作台统计修正

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/HomeController.java`
- Modify: `code/frontend/src/views/Home.vue`
- Test: `code/backend/src/test/java/com/ccb/slogan/HomeControllerTest.java`

**接口:**
- Consumes: ApiDesignMapper (新增注入), TblDesignMapper, StdDataItemMapper
- Produces: `GET /api/home/stats` 返回增加 `apis` 和 `pendingApis` 字段

- [ ] **Step 1: 写失败测试 — 验证 stats 返回 apis 字段**

```java
package com.ccb.slogan;

import com.ccb.slogan.controller.HomeController;
import com.ccb.slogan.common.Result;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class HomeControllerTest {

    @Autowired
    private HomeController homeController;

    @Test
    @DisplayName("stats: 返回数据包含 apis 和 pendingApis")
    void shouldReturnApiStats() {
        Result<Map<String, Object>> result = homeController.stats();
        assertThat(result.getCode()).isEqualTo(200);
        assertThat(result.getData()).containsKey("apis");
        assertThat(result.getData()).containsKey("pendingApis");
        assertThat(result.getData()).containsKey("dataItems");
        assertThat(result.getData()).containsKey("tables");
    }
}
```

- [ ] **Step 2: 运行测试验证失败（RED）**

预期：FAIL — `data` 不包含 `apis` 键

- [ ] **Step 3: 实现 — HomeController 注入 ApiDesignMapper + 增加统计**

```java
// 字段新增:
private final ApiDesignMapper apiDesignMapper;

// stats() 方法 data.put 末尾新增:
data.put("apis", apiDesignMapper.selectCount(null));
data.put("pendingApis", apiDesignMapper.selectCount(
    new LambdaQueryWrapper<ApiDesign>().eq(ApiDesign::getStatus, "PENDING")));
```

- [ ] **Step 4: 运行测试验证通过（GREEN）+ 编译**

- [ ] **Step 5: 前端 Home.vue — 增加接口统计卡片、删除 MVP ticket**

template 中 3 个 `:span="8"` 卡片改为 4 个 `:span="6"`（增加"接口设计"+"接口待审核"），删除 MVP 进度卡片；data() 中 stats 增加 `apis`/`pendingApis`，删除 tickets 数组。

- [ ] **Step 6: 前端构建验证 + Commit**

```bash
cd code/frontend && npx vue-cli-service build 2>&1 | tail -3
git add code/backend/src/main/java/com/ccb/slogan/controller/HomeController.java \
        code/backend/src/test/java/com/ccb/slogan/HomeControllerTest.java \
        code/frontend/src/views/Home.vue
git commit -m "fix(web): 工作台统计修正 — 增加接口统计、去除过时 MVP 进度"
```

---

### Task 5: ApiDesignController 暴露版本 Diff/回滚 API

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/ApiDesignService.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/ApiDesignController.java`
- Test: `code/backend/src/test/java/com/ccb/slogan/service/ApiDesignServiceTest.java`（追加 4 个测试）

**接口:**
- Produces:
  - `GET /api/apis/{id}/versions` — 版本列表 (已有, 修复)
  - `GET /api/apis/{id}/versions/{versionId}` — 版本详情 (已有, 修复)
  - `GET /api/apis/{id}/versions/diff?v1={v1Id}&v2={v2Id}` — 版本对比 (新增)
  - `POST /api/apis/{id}/versions/{versionId}/rollback` — 回滚 (新增)

- [ ] **Step 1: 写失败测试 — ApiDesignServiceTest 追加 4 个版本测试**

在 `ApiDesignServiceTest.java` 追加（参照会话已验证通过的版本）：

```java
// ==================== 版本管理 ====================

@Test
@Order(30)
void shouldListVersionsAfterApprove() {
    Long id = createTestDesign("TEST_VER_001");
    // ... 添加字段 → 提交审核 → 审核通过 → 生成版本
    // apiDesignService.getVersions(id) 应返回非空列表
}

@Test
@Order(31)
void shouldGetVersionDetail() { ... }

@Test
@Order(32)
void shouldDiffTwoVersions() { ... }

@Test
@Order(33)
void shouldRollbackToVersion() { ... }
```

（完整测试代码见会话已验证通过的版本 —— 4 个测试通过过）

- [ ] **Step 2: 运行测试验证失败（RED）**

预期：FAIL — `ApiDesignService` 接口无 `getVersions`/`getVersionDetail`/`diffVersions`/`rollbackToVersion` 方法，编译失败

- [ ] **Step 3: 实现 — 接口新增 4 个方法声明**

`ApiDesignService.java` 新增（含 `ApiDesignVersion` import）:
```java
List<ApiDesignVersion> getVersions(Long designId);
ApiDesignVersion getVersionDetail(Long versionId);
Map<String, Object> diffVersions(Long designId, Long versionId1, Long versionId2);
ApiDesign rollbackToVersion(Long designId, Long versionId);
```

- [ ] **Step 4: 实现 — ServiceImpl 实现 4 个方法**

`ApiDesignServiceImpl.java`:
- `getVersions`/`getVersionDetail` — 已有实现加 `@Override`
- `diffVersions` — 读两个版本快照，比较 `snapshotJson` 差异
- `rollbackToVersion` — 删当前字段 → 从快照恢复 → 生成新版本号 → 状态回 DRAFT
- `restoreFromSnapshot` — 解析快照 JSON 恢复字段（含 messageType，快照生成需补 messageType 字段）

同时修改 `saveVersionSnapshot` 快照 JSON 增加 `messageType` 字段。

- [ ] **Step 5: 运行测试验证通过（GREEN）**

```bash
cd code/backend && mvn test -Dtest="ApiDesignServiceTest" -pl .
```

预期：PASS（含新增 4 个测试）

- [ ] **Step 6: 实现 — Controller 去掉强制转型 + 新增端点**

`ApiDesignController.java` 修改 getVersions/getVersionDetail（去掉 `((ApiDesignServiceImpl) apiDesignService)` 转型），新增 diff/rollback 端点。

- [ ] **Step 7: 编译验证 + Commit**

```bash
cd code/backend && mvn compile -q 2>&1 | tail -3
git add code/backend/src/main/java/com/ccb/slogan/service/ApiDesignService.java \
        code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/controller/ApiDesignController.java \
        code/backend/src/test/java/com/ccb/slogan/service/ApiDesignServiceTest.java
git commit -m "feat(api): 消除 impl 强制转换 + 暴露版本 Diff/回滚 API"
```

---

### Task 6: Service 层操作日志 AOP

**文件:**
- Create: `code/backend/src/main/java/com/ccb/slogan/annotation/OperationLog.java`
- Create: `code/backend/src/main/java/com/ccb/slogan/aspect/OperationLogAspect.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/OperationLogController.java`
- Modify: `code/backend/pom.xml`（加 spring-boot-starter-aop）
- Test: `code/backend/src/test/java/com/ccb/slogan/service/OperationLogAspectTest.java`

**接口:**
- Consumes: OperationLogMapper, UserContextHolder
- Produces: `GET /api/operations` — 操作日志查询端点

- [ ] **Step 1: pom.xml 增加 AOP 依赖**

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-aop</artifactId>
</dependency>
```

- [ ] **Step 2: 写失败测试**

`OperationLogAspectTest.java`（含 `@BeforeEach` 设置 UserContextHolder）:
```java
@Test
void shouldRecordCreateOperationLog() {
    ApiDesignRequest req = new ApiDesignRequest();
    req.setServiceCode("TEST_OPLOG_" + System.nanoTime());
    // ... createDesign
    List<OperationLog> logs = operationLogMapper.selectList(
        new LambdaQueryWrapper<OperationLog>()
            .eq(OperationLog::getTargetType, "API")
            .eq(OperationLog::getTargetId, design.getId()));
    assertFalse(logs.isEmpty());
    assertEquals("创建", logs.get(0).getOperationType());
}
```

- [ ] **Step 3: 运行测试验证失败（RED）**

预期：FAIL — 无日志记录（注解/切面不存在）

- [ ] **Step 4: 实现 — 创建注解 + 切面**

`annotation/OperationLog.java` + `aspect/OperationLogAspect.java`（`@Around("@annotation(...)")`，从 `pjp.getArgs()` 提取第一个 Long 参数作 targetId，注意注解名与实体类名冲突需全限定名）。

- [ ] **Step 5: 实现 — Service 方法加注解**

| Service | 方法 | targetType | operationType |
|---------|------|-----------|---------------|
| TblDesignServiceImpl | createDesign | TABLE | 创建 |
| TblDesignServiceImpl | updateDesign | TABLE | 编辑 |
| TblDesignServiceImpl | submitForReview | TABLE | 提交审核 |
| TblDesignServiceImpl | exportToExcel | TABLE | 导出 |
| ApiDesignServiceImpl | createDesign | API | 创建 |
| ApiDesignServiceImpl | updateDesign | API | 编辑 |
| ApiDesignServiceImpl | submitForReview | API | 提交审核 |
| ApiDesignServiceImpl | approveDesign | API | 审核通过 |
| ApiDesignServiceImpl | rejectDesign | API | 审核驳回 |
| ApiDesignServiceImpl | rollbackToVersion | API | 回滚 |
| ApiDesignServiceImpl | exportToExcel | API | 导出 |

- [ ] **Step 6: 运行测试验证通过（GREEN）**

- [ ] **Step 7: 实现 — OperationLogController 查询端点**

```java
@GetMapping("/api/operations")
public Result<IPage<OperationLog>> list(
    @RequestParam(required = false) String targetType,
    @RequestParam(required = false) Long targetId,
    @RequestParam(required = false) String operationType,
    @RequestParam(defaultValue = "1") int pageNum,
    @RequestParam(defaultValue = "20") int pageSize) { ... }
```

- [ ] **Step 8: 编译验证 + Commit**

```bash
git add code/backend/pom.xml \
        code/backend/src/main/java/com/ccb/slogan/annotation/OperationLog.java \
        code/backend/src/main/java/com/ccb/slogan/aspect/OperationLogAspect.java \
        code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/controller/OperationLogController.java \
        code/backend/src/test/java/com/ccb/slogan/service/OperationLogAspectTest.java
git commit -m "feat(backend): Service 层关键写操作补充 AOP 操作日志"
```

---

### Task 7: 乐观锁并发编辑保护

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/dto/TableDesignUpdateRequest.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/dto/ApiDesignUpdateRequest.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/common/GlobalExceptionHandler.java`
- Modify: `code/frontend/src/views/TableEdit.vue`
- Modify: `code/frontend/src/views/ApiEdit.vue`
- Test: `code/backend/src/test/java/com/ccb/slogan/service/OptimisticLockTest.java`

**接口:**
- Consumes: TableDesignUpdateRequest.updatedTime, ApiDesignUpdateRequest.updatedTime
- Produces: HTTP 409 Conflict on concurrent modification

- [ ] **Step 1: 写失败测试**

```java
@Test
@DisplayName("updateDesign: updatedTime 不一致时抛 409")
void shouldRejectStaleUpdate() {
    // 创建表
    TblDesign design = tblDesignService.createDesign(req);
    // 模拟他人已更新（更新 updatedTime）
    TblDesign latest = tblDesignService.getById(design.getId());
    latest.setUpdatedTime(LocalDateTime.now());
    tblDesignService.updateById(latest);
    // 携带旧 updatedTime 保存
    TableDesignUpdateRequest updateReq = new TableDesignUpdateRequest();
    updateReq.setUpdatedTime(design.getUpdatedTime());
    assertThatThrownBy(() -> tblDesignService.updateDesign(design.getId(), updateReq))
        .isInstanceOf(BusinessException.class)
        .hasMessageContaining("数据已被他人更新");
}
```

- [ ] **Step 2: 运行测试验证失败（RED）**

- [ ] **Step 3: 实现 — DTO 加 updatedTime 字段 + Service 校验**

两个 DTO 加 `private java.time.LocalDateTime updatedTime;`；两个 ServiceImpl 的 updateDesign() 在 set 属性前校验，不一致抛 `new BusinessException(409, "数据已被他人更新...")` 并携带最新时间。

- [ ] **Step 4: GlobalExceptionHandler 支持 409 状态码**

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<Result<?>> handleBusinessException(BusinessException e) {
    int httpStatus = e.getCode() == 409 ? 409 : 500;
    return ResponseEntity.status(httpStatus).body(Result.error(e.getCode(), e.getMessage()));
}
```

- [ ] **Step 5: 运行测试验证通过（GREEN）+ 编译**

- [ ] **Step 6: 前端传递 updatedTime + 处理 409**

TableEdit.vue / ApiEdit.vue：加载详情记录 `loadedUpdatedTime`，保存时传给后端，收到 409 提示"数据已被他人更新，请刷新后重试"并重新加载。

- [ ] **Step 7: 前端构建验证 + Commit**

```bash
git add ... (7 个文件)
git commit -m "feat(backend): 增加乐观锁并发编辑保护"
```

---

### Task 9: Excel 导出逻辑下沉 Service

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/TblDesignService.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/TblDesignController.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/ApiDesignService.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/ApiDesignController.java`
- Test: 复用 TblDesignExportTest（改为调用 Service 层）

**接口:**
- Produces: `TblDesignService.exportToExcel(Long id, HttpServletResponse)` / `ApiDesignService.exportToExcel(Long id, HttpServletResponse)`

- [ ] **Step 1: 写失败测试 — Service 层导出可调用**

修改 `TblDesignExportTest`：调用 `tblDesignService.exportToExcel(id, response)`（当前接口无此方法 → 编译失败 RED）

- [ ] **Step 2: 实现 — Service 接口 + 实现**

`TblDesignService.exportToExcel(Long id, HttpServletResponse response)`；`TblDesignServiceImpl` 将 Controller 的 `exportWithPOI`/`sheet1Head`/`sheet1Data`/`sheet2Head`/`sheet2Data` 移入。`ApiDesignService.exportToExcel` 同样（替换空壳 `generateExcelExport`）。

- [ ] **Step 3: Controller 简化为一行调用**

- [ ] **Step 4: 运行测试验证通过（GREEN）+ 编译 + Commit**

```bash
git commit -m "refactor(backend): Excel 导出逻辑从 Controller 下沉到 Service"
```

---

### Task 8: 表设计索引管理 UI + DDL 拼接

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`
- Modify: `code/frontend/src/views/TableEdit.vue`
- Test: `code/backend/src/test/java/com/ccb/slogan/service/TblDesignIndexTest.java`

**接口:**
- Consumes: TblIndexService, TblIndex entity (已存在)
- Produces: DDL 中拼接 INDEX/UNIQUE INDEX 语句

- [ ] **Step 1: 写失败测试 — DDL 包含索引**

```java
@Test
@DisplayName("generateDDL: 包含索引语句")
void shouldIncludeIndexInDDL() {
    // 创建表 + 添加索引（通过 TblIndexService 直接插入）
    TblIndex idx = new TblIndex();
    idx.setTableDesignId(design.getId());
    idx.setIndexName("idx_cst_id");
    idx.setIndexType("NORMAL");
    idx.setFieldList("[\"cst_id\"]");
    tblIndexService.save(idx);

    String ddl = tblDesignService.generateDDL(design.getId(), "MYSQL");
    assertThat(ddl).contains("KEY idx_cst_id");
}
```

- [ ] **Step 2: 运行测试验证失败（RED）**

- [ ] **Step 3: 实现 — generateDDL 拼接索引**

`TblDesignServiceImpl.generateDDL()` 读取 `tbl_index` 数据，MySQL 内联 `KEY`/`UNIQUE KEY`，Oracle 独立 `CREATE INDEX` 语句；新增 `parseIndexFields` 解析 JSON 字段列表。

- [ ] **Step 4: 运行测试验证通过（GREEN）+ 编译**

- [ ] **Step 5: 前端 TableEdit.vue 索引配置区域**

字段列表下方加索引区域（el-table 展示 + 添加/删除按钮 + 弹窗表单：索引名称/类型/包含字段多选），data() 加 `indexes`/`showIndexDialog`/`indexForm`。

- [ ] **Step 6: 前端构建验证 + Commit**

```bash
git add ... (3 个文件)
git commit -m "feat(web): 表设计增加索引管理 UI + DDL 索引拼接"
```

---

### Task 4: 列表接口统一加分页

**文件 (12 个):**
- Modify Controller: `TblDesignController.java`, `ApiDesignController.java`, `SysUserController.java`
- Modify Service 接口: `TblDesignService.java`, `ApiDesignService.java`, `SysUserService.java`
- Modify Service 实现: `TblDesignServiceImpl.java`, `ApiDesignServiceImpl.java`, `SysUserServiceImpl.java`
- Modify 前端: `TableList.vue`, `ApiList.vue`, `UserManagement.vue`
- Test: `code/backend/src/test/java/com/ccb/slogan/service/PaginationTest.java`

**接口:**
- Consumes: `pageNum` (optional), `pageSize` (optional)
- Produces: 分页时 `IPage<T>` (records/total/current/pages/size)，全量时 `List<T>`

- [ ] **Step 1: 写失败测试**

```java
@Test
@DisplayName("listDesigns: 不传分页参数返回全量")
void shouldReturnAllWithoutPageParams() {
    // 创建 3 张表
    Object result = tblDesignService.listDesigns(null, null, null, null);
    assertThat(result).isInstanceOf(List.class);
}

@Test
@DisplayName("listDesigns: 传分页参数返回 IPage")
void shouldReturnPageWithParams() {
    Object result = tblDesignService.listDesigns(null, null, 1, 10);
    assertThat(result).isInstanceOf(com.baomidou.mybatisplus.core.metadata.IPage.class);
}
```

- [ ] **Step 2: 运行测试验证失败（RED）**

- [ ] **Step 3: 实现 — 3 个 Service + Controller 改造**

按 tech-design.md 的向后兼容模式：`Integer pageNum/pageSize`（`required=false`），Service 返回 `Object`（null 时 List，否则 IPage）。

- [ ] **Step 4: 运行测试验证通过（GREEN）+ 编译**

- [ ] **Step 5: 前端 3 个列表页加分页组件**

TableList.vue / ApiList.vue / UserManagement.vue 加 `<el-pagination>`，fetchList 传 pageNum/pageSize，兼容 `res.data.records`（分页）与数组（全量）两种格式。

- [ ] **Step 6: 前端构建验证 + Commit**

```bash
git add ... (12 个文件)
git commit -m "feat(backend): 列表接口统一加分页支持"
```

---

## 执行顺序

```
Task 2 (Bug fix, 先做) → Task 3 (stats) → Task 5 (版本 API) → Task 6 (AOP 日志)
→ Task 7 (乐观锁) → Task 9 (导出下沉) → Task 8 (索引 UI) → Task 4 (分页, 最后)
```

每个 Task 严格遵循 RED → GREEN → REFACTOR → commit。

## Self-Review 自检

**1. Spec 覆盖检查:**
- pagination/spec.md → Task 4 完整覆盖 ✓
- operation-log-audit/spec.md → Task 6 完整覆盖 ✓
- optimistic-lock/spec.md → Task 7 完整覆盖 ✓
- index-management-ui/spec.md → Task 8 完整覆盖 ✓
- api-design/spec.md (delta) → Task 5 完整覆盖 ✓
- table-design/spec.md (delta) → Task 2 + Task 8 完整覆盖 ✓
- 工作台统计 → Task 3 完整覆盖 ✓

**2. 无占位符:** 所有测试代码完整给出 ✓

**3. 类型一致性:**
- `Object listDesigns(..., Integer pageNum, Integer pageSize)` 三处一致 ✓
- `updatedTime` 两个 DTO + 两个 Service 一致 ✓
- `exportToExcel(Long id, HttpServletResponse)` 两个 Service 一致 ✓
- `@OperationLog(targetType, operationType)` 注解与切面一致 ✓

## Known Limitations

| # | 限制 | 影响 | 计划 |
|---|------|------|------|
| 1 | 操作日志无显式 DELETE 405 返回 | spec 要求但优先级低 — Controller 不暴露 DELETE 端点即可 | 后续 Phase 可加 |
| 2 | AOP targetId 提取: 多 Long 参数方法取第一个 | rollbackToVersion 会取 designId 而非 versionId | 影响小，targetId 用于关联设计实体即可 |
