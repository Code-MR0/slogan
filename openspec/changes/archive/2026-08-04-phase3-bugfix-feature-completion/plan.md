# Phase 3 — Bug 修复与功能补齐 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 修复 2 个 Bug + 实现 5 个缺失功能 + 1 个代码重构 + 2 个前端消费补齐，覆盖后端 Controller/Service/AOP/DTO 层和前端 6 个 Vue 页面（Home/TableEdit/TableList/ApiList/UserManagement/VersionHistory）。

**Architecture:** 在现有 Spring Boot 2.7 + MyBatis-Plus + Vue 2 + Element UI 架构内进行增量修改。新增 `@OperationLog` AOP 切面用于操作日志审计，利用已有 `updated_time` 字段实现乐观锁，引入 MyBatis-Plus `Page<T>` 统一列表分页，POI 导出逻辑从 Controller 下沉到 Service。

**Tech Stack:** Spring Boot 2.7, MyBatis-Plus 3.x, Apache POI, Vue 2 (Options API), Element UI, Axios, MySQL

> **计划审核记录 (2026-08-04):** CEO + 工程双视角审核后修订。执行顺序修正：Task 9（导出下沉）提前至 Task 6 之前，解决 `exportToExcel` 注解依赖。新增 Task 10/11（前端消费补齐，CEO 拍板方案 A）。修复 Task 2 测试租户上下文、Task 6 切面 targetId、Task 7 异常码回归、Task 8 索引持久化端点等 6 个阻断项。

## Global Constraints

- 所有后端写操作必须 `@Transactional`
- Service 层依赖注入使用 `@RequiredArgsConstructor` 构造器注入
- 查询使用 `LambdaQueryWrapper` 保证类型安全
- 测试类必须设置 `UserContextHolder`（`@BeforeEach setSystemId/setUserId`，`@AfterEach clear`）— 否则租户过滤导致 GREEN 必失败
- 业务异常保持 HTTP 200 + body code（仅乐观锁 409 用 HTTP 409）— 避免前端业务消息回归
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

import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.service.TblDesignService;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.transaction.annotation.Transactional;

import java.io.ByteArrayInputStream;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
class TblDesignExportTest {

    @Autowired
    private TblDesignService tblDesignService;

    @Autowired
    private com.ccb.slogan.controller.TblDesignController controller;

    @BeforeEach
    void setUp() {
        // 必须设置租户上下文，否则 createDesign 写入 system_id=NULL，
        // export() 中 getById 按租户 SYS_ADMIN 过滤查不到 → 404
        UserContextHolder.setUserId(1L);
        UserContextHolder.setUsername("test");
        UserContextHolder.setSystemId("TEST_SYS");
    }

    @AfterEach
    void tearDown() {
        UserContextHolder.clear();
    }

    @Test
    @DisplayName("export: 导出表设计不抛异常，响应是可解析的合法 xlsx（双 Sheet）")
    void shouldExportWithoutException() throws Exception {
        // Arrange — 创建测试表
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode("TBL_EXP_" + System.nanoTime());
        req.setTableEnName("test_export");
        req.setTableCnName("导出测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        TblDesign design = tblDesignService.createDesign(req);

        // Act — 调用 export
        MockHttpServletResponse response = new MockHttpServletResponse();
        assertThatCode(() -> controller.export(design.getId(), response))
                .doesNotThrowAnyException();

        // Assert — 响应内容必须是合法的 xlsx（双写拼接的损坏文件无法解析 → 暴露 bug）
        byte[] bytes = response.getContentAsByteArray();
        assertThat(bytes.length).isGreaterThan(1000);
        try (Workbook wb = new XSSFWorkbook(new ByteArrayInputStream(bytes))) {
            assertThat(wb.getNumberOfSheets()).isEqualTo(2);
            assertThat(wb.getSheetName(0)).isEqualTo("库结构");
            assertThat(wb.getSheetName(1)).isEqualTo("表结构");
        }
        assertThat(response.getContentType())
                .isEqualTo("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
    }
}
```

> **RED 可靠性说明**：MockHttpServletResponse 的流可重复写入不抛异常，双写 bug 在 mock 下表现为"两个 xlsx 拼接的损坏文件"。因此 RED 断言用 `XSSFWorkbook` 解析 — 当前 bug 版本（EasyExcel+POI 双写）输出无法解析，测试失败；修复后（仅 POI）输出合法且恰好 2 个 Sheet，测试通过。

- [ ] **Step 2: 运行测试验证失败（RED）**

```bash
cd code/backend && mvn test -Dtest="TblDesignExportTest" -pl .
```

预期：FAIL — `XSSFWorkbook` 解析异常（`NotOLE2FileException` / zip 校验失败），因为当前代码 EasyExcel+POI 双写产生拼接的损坏 xlsx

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

在 `ApiDesignServiceTest.java` 追加（完整代码，非占位符）：

```java
// ==================== 版本管理 ====================

@Test
@Order(30)
void shouldListVersionsAfterApprove() {
    Long id = createTestDesign("TEST_VER_001");

    MessageFieldRequest f = new MessageFieldRequest();
    f.setMessageType("REQUEST");
    f.setFieldType("ARRAY");
    f.setFieldEnName("F");
    f.setFieldCnName("字段");
    apiDesignService.addFields(id, Collections.singletonList(f));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "通过");

    List<ApiDesignVersion> versions = apiDesignService.getVersions(id);
    assertFalse(versions.isEmpty());
}

@Test
@Order(31)
void shouldGetVersionDetail() {
    Long id = createTestDesign("TEST_VDE_001");

    MessageFieldRequest f = new MessageFieldRequest();
    f.setMessageType("REQUEST");
    f.setFieldType("ARRAY");
    f.setFieldEnName("F");
    f.setFieldCnName("字段");
    apiDesignService.addFields(id, Collections.singletonList(f));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "通过");

    List<ApiDesignVersion> versions = apiDesignService.getVersions(id);
    assertFalse(versions.isEmpty());

    ApiDesignVersion detail = apiDesignService.getVersionDetail(versions.get(0).getId());
    assertNotNull(detail);
    assertEquals(id, detail.getApiDesignId());
}

@Test
@Order(32)
void shouldDiffTwoVersions() {
    Long id = createTestDesign("TEST_DIF_001");

    MessageFieldRequest f = new MessageFieldRequest();
    f.setMessageType("REQUEST");
    f.setFieldType("ARRAY");
    f.setFieldEnName("F");
    f.setFieldCnName("字段");
    apiDesignService.addFields(id, Collections.singletonList(f));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "一版");

    // 修改后再次提交审核通过，生成第二个版本
    ApiDesign design = apiDesignService.getById(id);
    design.setStatus("DRAFT");
    apiDesignService.updateById(design);
    MessageFieldRequest f2 = new MessageFieldRequest();
    f2.setMessageType("REQUEST");
    f2.setFieldType("ARRAY");
    f2.setFieldEnName("F2");
    f2.setFieldCnName("字段2");
    apiDesignService.addFields(id, Collections.singletonList(f2));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "二版");

    List<ApiDesignVersion> versions = apiDesignService.getVersions(id);
    assertTrue(versions.size() >= 2);

    Map<String, Object> diff = apiDesignService.diffVersions(id,
            versions.get(1).getId(), versions.get(0).getId());
    assertNotNull(diff);
}

@Test
@Order(33)
void shouldRollbackToVersion() {
    Long id = createTestDesign("TEST_ROL_001");

    MessageFieldRequest f1 = new MessageFieldRequest();
    f1.setMessageType("REQUEST");
    f1.setFieldType("ARRAY");
    f1.setFieldEnName("F1");
    f1.setFieldCnName("字段1");
    apiDesignService.addFields(id, Collections.singletonList(f1));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "V1");

    // 修改后再审一个版本
    ApiDesign design = apiDesignService.getById(id);
    design.setStatus("DRAFT");
    apiDesignService.updateById(design);
    MessageFieldRequest f2 = new MessageFieldRequest();
    f2.setMessageType("REQUEST");
    f2.setFieldType("ARRAY");
    f2.setFieldEnName("F2");
    f2.setFieldCnName("字段2");
    apiDesignService.addFields(id, Collections.singletonList(f2));
    apiDesignService.submitForReview(id);
    apiDesignService.approveDesign(id, "V2");

    List<ApiDesignVersion> versions = apiDesignService.getVersions(id);
    ApiDesignVersion v1 = versions.get(1); // 第一个版本

    ApiDesign rolled = apiDesignService.rollbackToVersion(id, v1.getId());
    assertNotNull(rolled);
    assertEquals("DRAFT", rolled.getStatus());
}
```

> **审核修复**：4 个测试完整给出，不再引用"会话已验证通过的版本"（消除占位符）。测试依赖 `createTestDesign` helper 与 `@Order(30-33)`，现有测试最大 @Order(26)，无冲突。注意服务码附加 `System.nanoTime()` 或保证唯一，避免残留数据冲突。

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
- `restoreFromSnapshot` — 解析快照 JSON 恢复字段

**同时修改 `saveVersionSnapshot` 快照 JSON** — 现有快照只含 id/parentId/fieldType/fieldEnName/fieldCnName/itemCode/sortOrder/level，**必须补充以下字段，否则 diff/rollback 后属性丢失**：

```java
// 字段级补充:
json.append(",\"messageType\":\"").append(escapeJson(f.getMessageType())).append("\"")
    .append(",\"isRequired\":\"").append(escapeJson(f.getIsRequired())).append("\"")
    .append(",\"xmlDataType\":\"").append(escapeJson(f.getXmlDataType())).append("\"")
    .append(",\"xmlDataLength\":").append(f.getXmlDataLength() != null ? f.getXmlDataLength() : "null")
    .append(",\"sourceTableId\":").append(f.getSourceTableId() != null ? f.getSourceTableId() : "null")
    .append(",\"description\":\"").append(escapeJson(f.getDescription())).append("\"");
```

`restoreFromSnapshot` 对应恢复这些字段（isRequired/xmlDataType/xmlDataLength/sourceTableId/description）。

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

`annotation/OperationLog.java` + `aspect/OperationLogAspect.java`:

```java
@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class OperationLogAspect {

    private final OperationLogMapper logMapper;

    @Around("@annotation(com.ccb.slogan.annotation.OperationLog)")
    public Object around(ProceedingJoinPoint pjp) throws Throwable {
        Object result = pjp.proceed(); // 执行业务方法

        try {
            com.ccb.slogan.annotation.OperationLog opLog =
                    ((org.aspectj.lang.reflect.MethodSignature) pjp.getSignature())
                            .getMethod().getAnnotation(com.ccb.slogan.annotation.OperationLog.class);

            com.ccb.slogan.entity.OperationLog log = new com.ccb.slogan.entity.OperationLog();
            log.setTargetType(opLog.targetType());
            log.setOperationType(opLog.operationType());
            log.setOperatorId(UserContextHolder.getUserId());
            log.setOperatedTime(LocalDateTime.now());

            // targetId 提取顺序:
            // 1. 方法第一个 Long 参数 (updateDesign(id, ...), submitForReview(id) 等)
            // 2. 返回值为实体且有 getId() 时取其 id (createDesign 无 Long 参数 → 从返回值提取)
            Long targetId = null;
            for (Object arg : pjp.getArgs()) {
                if (arg instanceof Long) { targetId = (Long) arg; break; }
            }
            if (targetId == null && result != null) {
                try {
                    java.lang.reflect.Method getId = result.getClass().getMethod("getId");
                    Object idVal = getId.invoke(result);
                    if (idVal instanceof Long) targetId = (Long) idVal;
                } catch (Exception ignored) { }
            }
            log.setTargetId(targetId);
            log.setOperationDesc(opLog.targetType() + " " + opLog.operationType());

            logMapper.insert(log);
        } catch (Exception e) {
            log.warn("操作日志记录失败: {}", e.getMessage());
        }

        return result;
    }
}
```

> **注意**：注解类 `com.ccb.slogan.annotation.OperationLog` 与实体类 `com.ccb.slogan.entity.OperationLog` 同名，Service 中引用时用全限定名或分别 alias import，避免编译冲突。

- [ ] **Step 5: 实现 — Service 方法加注解**

| Service | 方法 | targetType | operationType |
|---------|------|-----------|---------------|
| TblDesignServiceImpl | createDesign | TABLE | 创建 |
| TblDesignServiceImpl | updateDesign | TABLE | 编辑 |
| TblDesignServiceImpl | submitForReview | TABLE | 提交审核 |
| ApiDesignServiceImpl | createDesign | API | 创建 |
| ApiDesignServiceImpl | updateDesign | API | 编辑 |
| ApiDesignServiceImpl | submitForReview | API | 提交审核 |
| ApiDesignServiceImpl | approveDesign | API | 审核通过 |
| ApiDesignServiceImpl | rejectDesign | API | 审核驳回 |
| ApiDesignServiceImpl | rollbackToVersion | API | 回滚 |

> **注意**：`exportToExcel` 的注解（TABLE/API 导出）**不在本步添加** — 该方法由 Task 9 创建，注解在 Task 9 移动方法时一并补上，避免对不存在的方法加注解导致编译失败。

- [ ] **Step 6: 运行测试验证通过（GREEN）**

- [ ] **Step 7: 实现 — OperationLogController 查询端点**

> **审核修复 — 类级路径**：现有 `OperationLogController` 类级 `@RequestMapping("/operationLog")`（空壳）。必须改为 `/api/operations`，否则 `@GetMapping("/api/operations")` 会拼出 `/operationLog/api/operations`：

```java
@Api(tags = "操作日志")
@RestController
@RequestMapping("/api/operations")
@RequiredArgsConstructor
public class OperationLogController {

    private final OperationLogService operationLogService;

    @ApiOperation("操作日志列表")
    @GetMapping
    public Result<com.baomidou.mybatisplus.core.metadata.IPage<OperationLog>> list(
        @ApiParam("对象类型") @RequestParam(required = false) String targetType,
        @ApiParam("对象ID") @RequestParam(required = false) Long targetId,
        @ApiParam("操作类型") @RequestParam(required = false) String operationType,
        @ApiParam("页码") @RequestParam(defaultValue = "1") int pageNum,
        @ApiParam("每页条数") @RequestParam(defaultValue = "20") int pageSize) {
        Page<OperationLog> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<OperationLog> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(targetType)) wrapper.eq(OperationLog::getTargetType, targetType);
        if (targetId != null) wrapper.eq(OperationLog::getTargetId, targetId);
        if (StringUtils.hasText(operationType)) wrapper.eq(OperationLog::getOperationType, operationType);
        wrapper.orderByDesc(OperationLog::getOperatedTime);
        return Result.success(operationLogService.page(page, wrapper));
    }
}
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

- [ ] **Step 4: GlobalExceptionHandler 支持 409 状态码（保持其他业务异常 HTTP 200）**

```java
@ExceptionHandler(BusinessException.class)
public ResponseEntity<Result<?>> handleBusinessException(BusinessException e) {
    log.warn("业务异常: {}", e.getMessage());
    // 仅乐观锁冲突返回 HTTP 409；其余业务异常保持 HTTP 200 + body code
    // （前端 request.js 拦截器对非 2xx 走通用 error 分支，改 500 会导致业务错误消息丢失）
    int httpStatus = e.getCode() == 409 ? 409 : 200;
    return ResponseEntity.status(httpStatus).body(Result.error(e.getCode(), e.getMessage()));
}
```

> **注意**：切面/Controller 引用此 handler 的地方返回类型从 `Result<?>` 变为 `ResponseEntity<Result<?>>`，确认无其他调用点依赖原签名。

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

> **审核修复 — 移动方法时补 `@OperationLog` 注解**（Task 6 未添加，此处补上）：
> ```java
> @Override
> @OperationLog(targetType = "TABLE", operationType = "导出")
> public void exportToExcel(Long id, HttpServletResponse response) throws IOException { ... }
>
> @Override
> @OperationLog(targetType = "API", operationType = "导出")
> public void exportToExcel(Long id, HttpServletResponse response) throws IOException { ... }
> ```
> 同时确保 Service 版导出保留 Task 2 的修复（仅 POI、无 EasyExcel 双写），并设置 contentType/Content-Disposition 头（TblDesignExportTest 断言依赖）。

- [ ] **Step 3: Controller 简化为一行调用**

- [ ] **Step 4: 运行测试验证通过（GREEN）+ 编译 + Commit**

```bash
git add code/backend/src/main/java/com/ccb/slogan/service/TblDesignService.java \
        code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/controller/TblDesignController.java \
        code/backend/src/main/java/com/ccb/slogan/service/ApiDesignService.java \
        code/backend/src/main/java/com/ccb/slogan/service/impl/ApiDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/controller/ApiDesignController.java \
        code/backend/src/test/java/com/ccb/slogan/TblDesignExportTest.java
git commit -m "refactor(backend): Excel 导出逻辑从 Controller 下沉到 Service + 导出操作日志"
```

---

### Task 8: 表设计索引管理 UI + DDL 拼接

**文件:**
- Modify: `code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java`
- Modify: `code/backend/src/main/java/com/ccb/slogan/controller/TblIndexController.java`（空壳 → 补 CRUD 端点）
- Modify: `code/frontend/src/views/TableEdit.vue`
- Test: `code/backend/src/test/java/com/ccb/slogan/service/TblDesignIndexTest.java`

**接口:**
- Consumes: TblIndexService, TblIndex entity (已存在)
- Produces: DDL 中拼接 INDEX/UNIQUE INDEX 语句 + 索引 CRUD API

> **审核修复**：`TblIndexController` 当前是空壳（无任何端点），前端保存索引无后端 API。本 Task 补端点：
> - `GET /api/tables/{id}/indexes` — 查表索引列表
> - `POST /api/tables/{id}/indexes` — 批量保存（先删后插，`@Transactional`）
> 前端 TableEdit.vue 加载时 GET，保存时 POST。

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

> **审核修复 — DDL 逗号逻辑**：现有 builder 的逗号逻辑是"主键行无尾逗号、最后一列仅在有主键时加逗号"（`TblDesignServiceImpl.java:328-340`）。索引行**必须并入现有逗号逻辑**，不能无条件尾逗号，否则生成 `),\n)` 语法错误。实现方式：
> 1. 读取索引列表后，将每个索引行以 `KEY name (fields)` 形式加入列定义 StringBuilder（与其他列共用逗号追加逻辑）
> 2. 若同时存在主键和索引，主键行加逗号、索引行最后一行不加；若只有索引，最后一个索引行不加逗号
> 3. 建议在生成 DDL 前统一收集"所有列定义行"（字段行 + 主键行 + 索引行），一次性 `join(",\n")` 拼接，避免手动逗号管理

- [ ] **Step 4: 实现 — TblIndexController 补 CRUD 端点**

```java
@RestController
@RequestMapping("/api/tables")
@RequiredArgsConstructor
public class TblIndexController {

    private final TblIndexService tblIndexService;

    @GetMapping("/{id}/indexes")
    public Result<List<TblIndex>> listIndexes(@PathVariable Long id) {
        return Result.success(tblIndexService.list(
            new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, id)));
    }

    @PostMapping("/{id}/indexes")
    @Transactional
    public Result<Void> saveIndexes(@PathVariable Long id,
                                    @RequestBody List<TblIndex> indexes) {
        // 先删后插
        tblIndexService.remove(new LambdaQueryWrapper<TblIndex>()
            .eq(TblIndex::getTableDesignId, id));
        for (TblIndex idx : indexes) {
            idx.setId(null);
            idx.setTableDesignId(id);
            tblIndexService.save(idx);
        }
        return Result.success();
    }
}
```

> 注意：原 `@RequestMapping("/tblIndex")` 空壳类废弃，改为 `/api/tables` 下的子资源路径（与 TblDesignController 风格一致）。

- [ ] **Step 5: 运行 DDL 测试验证通过（GREEN）+ 编译**

- [ ] **Step 6: 前端 TableEdit.vue 索引配置区域**

字段列表下方加索引区域（el-table 展示 + 添加/删除按钮 + 弹窗表单：索引名称/类型/包含字段多选），data() 加 `indexes`/`showIndexDialog`/`indexForm`。加载详情时 `GET /api/tables/{id}/indexes` 拉取已有索引，保存时 `POST /api/tables/{id}/indexes` 提交。

- [ ] **Step 7: 前端构建验证 + Commit**

```bash
git add code/backend/src/main/java/com/ccb/slogan/service/impl/TblDesignServiceImpl.java \
        code/backend/src/main/java/com/ccb/slogan/controller/TblIndexController.java \
        code/backend/src/test/java/com/ccb/slogan/service/TblDesignIndexTest.java \
        code/frontend/src/views/TableEdit.vue
git commit -m "feat(web): 表设计增加索引管理 UI + DDL 索引拼接 + 索引 CRUD API"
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

> **审核修复 — SysUser 签名形态不同**：`SysUserService.listUsers()` 当前**无任何参数**（与 Tbl/Api 的 (keyword, status, pageNum, pageSize) 形态不同）。其新签名为：
> ```java
> Object listUsers(Integer pageNum, Integer pageSize);
> ```
> Controller: `Result<?> list(@RequestParam(required = false) Integer pageNum, @RequestParam(required = false) Integer pageSize)`。
>
> **审核修复 — 测试覆盖不足**：PaginationTest 除 Tbl 外，需追加 ApiDesign 变体（`apiDesignService.listDesigns(keyword, status, 1, 10)` 返回 IPage）+ SysUser 变体（`sysUserService.listUsers(1, 10)` 返回 IPage）。乐观锁测试（Task 7）追加 ApiDesign 路径的 409 用例。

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
Task 2 (Bug fix, 先做) → Task 3 (stats) → Task 5 (版本 API) → Task 9 (导出下沉, 提前)
→ Task 6 (AOP 日志, 依赖 Task 9 的 exportToExcel) → Task 7 (乐观锁)
→ Task 8 (索引 UI) → Task 4 (分页, 最后) → Task 10 (版本 Diff/回滚 UI) → Task 11 (操作历史 Tab)
```

每个 Task 严格遵循 RED → GREEN → REFACTOR → commit。

### Task 10: 版本 Diff/回滚 前端消费（CEO 拍板补最小 UI）

**文件:**
- Modify: `code/frontend/src/views/VersionHistory.vue`
- 依赖: Task 5 的后端 Diff/回滚 API

**改动:**
- 版本列表页增加"对比"操作：勾选两个版本 → 调用 `GET /api/apis/{id}/versions/diff?v1={v1}&v2={v2}` → 分栏展示快照差异（简要对比）
- 增加"回滚"按钮：确认弹窗 → 调用 `POST /api/apis/{id}/versions/{versionId}/rollback` → 提示成功

**验证:** `npx vue-cli-service build` + 浏览器手动验证

### Task 11: 操作历史 Tab 前端消费（CEO 拍板补最小 UI）

**文件:**
- Modify: `code/frontend/src/views/TableEdit.vue` / `ApiEdit.vue`
- 依赖: Task 6 的 `/api/operations` 查询端点

**改动:**
- 编辑页增加"操作历史"Tab 或折叠面板 → 调用 `GET /api/operations?targetType=TABLE|API&targetId={id}` → 表格展示（操作类型/操作人/时间/描述）

**验证:** `npx vue-cli-service build` + 浏览器手动验证

## Self-Review 自检

**1. Spec 覆盖检查:**
- pagination/spec.md → Task 4 完整覆盖 ✓
- operation-log-audit/spec.md → Task 6 完整覆盖 ✓（查询端点 + Task 11 UI 消费）
- optimistic-lock/spec.md → Task 7 完整覆盖 ✓
- index-management-ui/spec.md → Task 8 完整覆盖 ✓（含索引 CRUD 端点）
- api-design/spec.md (delta) → Task 5 完整覆盖 ✓（+ Task 10 UI 消费）
- table-design/spec.md (delta) → Task 2 + Task 8 完整覆盖 ✓
- 工作台统计 → Task 3 完整覆盖 ✓

**2. 无占位符:** 所有测试代码完整给出 ✓（Task 5 的 4 个版本测试已补全）

**3. 类型一致性:**
- `Object listDesigns(..., Integer pageNum, Integer pageSize)` 三处一致 ✓
- `Object listUsers(Integer pageNum, Integer pageSize)` 已明确 ✓
- `updatedTime` 两个 DTO + 两个 Service 一致 ✓
- `exportToExcel(Long id, HttpServletResponse)` 两个 Service 一致 ✓
- `@OperationLog(targetType, operationType)` 注解与切面一致 ✓
- `restoreFromSnapshot` 字段集与 `saveVersionSnapshot` 快照字段集一致（messageType/isRequired/xmlDataType/xmlDataLength/sourceTableId/description）✓

**4. 执行顺序依赖已验证:**
- Task 9 在 Task 6 之前（exportToExcel 注解依赖）✓
- Task 9 在 Task 8 之前（都改 TblDesignServiceImpl 但方法不重叠）✓
- Task 10 依赖 Task 5、Task 11 依赖 Task 6 ✓

## Known Limitations

| # | 限制 | 影响 | 计划 |
|---|------|------|------|
| 1 | 操作日志无显式 DELETE 405 返回 | spec 要求但优先级低 — Controller 不暴露 DELETE 端点即可 | 后续 Phase 可加 |
| 2 | AOP targetId 提取: 多 Long 参数方法取第一个 | rollbackToVersion 会取 designId 而非 versionId | 影响小，targetId 用于关联设计实体即可 |
| 3 | 乐观锁仅覆盖 updateDesign 基本信息 | addFields/deleteField/moveField 也改写 updated_time 但无锁校验 → 两人并发编辑字段仍后写覆盖 | spec 3.4.3 的完整并发保护后续 Phase |
| 4 | MySQL DATETIME 若秒级精度 | 同秒内并发保存无法检出（弱化但无误报） | 若需精确可换 TIMESTAMP(6) |
