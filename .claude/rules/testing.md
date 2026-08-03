---
paths:
  - "**/*.java"
  - "**/*.vue"
  - "**/*.js"
  - "**/*.xml"
---

# 测试规范（Testing）

> 所有后端 Service 方法都必须有集成测试覆盖。

## 测试层级

| 层级 | 范围 | 方式 | 覆盖率要求 |
|------|------|------|-----------|
| Service 层集成测试 | 核心业务逻辑 | Spring Boot Test + MySQL | **每个公开方法至少覆盖正常路径 + 关键异常路径** |
| Repository 层测试 | 复杂 SQL | MyBatis-Plus Test + MySQL | 多表关联、递归查询 |
| Controller 层 | 可选 | MockMvc 测试 API 契约 | 按需 |
| 前端 | 浏览器验证 | 手动 + Chrome DevTools | 无自动化测试要求 |

## 测试框架

- **JUnit 5**：`@Test`、`@BeforeEach`、`@AfterEach`、`@DisplayName`、`@TestMethodOrder`、`@Order`
- **AssertJ**：`assertThat(x).isNotNull()`、`assertThat(x).isEqualTo(y)`
- **Spring Boot Test**：`@SpringBootTest` + `@Transactional`（自动回滚）

## 测试文件组织

```
code/backend/src/test/java/com/ccb/slogan/
  SloganApplicationTests.java          # 上下文加载测试
  TblDesignServiceTest.java            # 表设计服务测试
  ApiDesignServiceTest.java            # 接口设计服务测试
  SysUserServiceTest.java              # 用户服务测试
  ReviewRecordServiceTest.java         # 审核记录测试
  TblDesignVersionServiceTest.java     # 版本管理测试
```

> 测试文件与实现文件不在同一目录。Service 实现位于 `src/main/java/.../service/impl/`，测试位于 `src/test/java/.../`（不按 impl 分子目录）。

## 测试命名规范

```
describe('{ServiceUnderTest}', () => {
  it('should {expected behavior} when {condition}')
})
```

Java 示例：
```java
@Test
@DisplayName("createDesign: create table design with fields successfully")
void shouldCreateDesignWithFields() { ... }

@Test
@DisplayName("createDesign: throw error when table code already exists")
void shouldThrowErrorWhenTableCodeDuplicated() { ... }

@Test
@DisplayName("submitReview: change status from DRAFT to PENDING")
void shouldSubmitReviewFromDraft() { ... }
```

**规则**：
- 测试方法名用 `shouldXxx` 格式（英文）
- `@DisplayName` 用中文描述（`方法名: 场景描述`）
- 每个测试独立创建自己的数据（不依赖测试执行顺序）

## 测试模板

```java
package com.ccb.slogan;

import com.ccb.slogan.common.UserContextHolder;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.service.TblDesignService;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional              // 每个测试后自动回滚
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TblDesignServiceTest {

    @Autowired
    private TblDesignService tblDesignService;

    @BeforeEach
    void setUp() {
        // 模拟 JWT Filter 设置的用户上下文
        UserContextHolder.setUserId(1L);
        UserContextHolder.setUsername("test");
        UserContextHolder.setSystemId("TEST_SYS");
    }

    @AfterEach
    void tearDown() {
        // 清理 ThreadLocal（防止内存泄漏）
        UserContextHolder.clear();
    }

    @Test
    @DisplayName("createDesign: create table design with fields successfully")
    void shouldCreateDesignWithFields() {
        // Arrange — 准备测试数据
        TableDesignRequest req = buildCreateRequest("TBL_TEST_001");

        // Act — 执行被测方法
        TblDesign design = tblDesignService.createDesign(req);

        // Assert — 验证结果
        assertThat(design.getId()).isNotNull();
        assertThat(design.getStatus()).isEqualTo("DRAFT");
        assertThat(design.getTableCode()).isEqualTo("TBL_TEST_001");
    }

    @Test
    @DisplayName("createDesign: throw error when table code already exists")
    void shouldThrowErrorWhenTableCodeDuplicated() {
        // Arrange
        TableDesignRequest req = buildCreateRequest("TBL_DUP_001");
        tblDesignService.createDesign(req);  // 先创建一个

        // Act & Assert — 验证抛出异常
        assertThatThrownBy(() -> tblDesignService.createDesign(req))
            .isInstanceOf(BusinessException.class)
            .hasMessageContaining("库表编号已存在");
    }

    // --- 辅助方法 ---
    private TableDesignRequest buildCreateRequest(String tableCode) {
        TableDesignRequest req = new TableDesignRequest();
        req.setTableCode(tableCode);
        req.setTableEnName("test_table");
        req.setTableCnName("测试表");
        req.setDbType("MySQL");
        req.setSchemaName("test_schema");
        return req;
    }
}
```

## 状态机测试

所有审核流程的状态机必须覆盖全部合法流转和非法流转：

```java
@Test
@DisplayName("state machine: DRAFT → PENDING → PUBLISHED (happy path)")
void shouldTransitionFromDraftToPublished() {
    // 1. 创建 → 状态为 DRAFT
    TblDesign design = createDesign("TBL_FLOW");
    assertThat(design.getStatus()).isEqualTo("DRAFT");

    // 2. 提交审核 → 状态变为 PENDING
    tblDesignService.submitReview(design.getId());
    design = tblDesignService.getById(design.getId());
    assertThat(design.getStatus()).isEqualTo("PENDING");

    // 3. 审核通过 → 状态变为 PUBLISHED
    tblDesignService.approveReview(design.getId(), "通过");
    design = tblDesignService.getById(design.getId());
    assertThat(design.getStatus()).isEqualTo("PUBLISHED");
}

@Test
@DisplayName("state machine: reject illegal transition from PUBLISHED to DRAFT")
void shouldRejectIllegalTransition() {
    TblDesign design = createAndPublish("TBL_ILLEGAL");

    // PUBLISHED 状态不能直接编辑提交
    assertThatThrownBy(() -> tblDesignService.submitReview(design.getId()))
        .isInstanceOf(BusinessException.class);
}
```

## 测试数据库

- 使用 **MySQL** 作为测试数据库（不使用 H2 内存数据库）
- 确保 DDL 生成、SQL 方言等行为与生产环境一致
- `@Transactional` 确保每个测试方法自动回滚，测试间不互相影响

## 测试原则

1. **测试外部行为，不测试实现细节**：验证返回值、状态变更、异常，不验证内部方法调用
2. **每个 Service 公开方法至少覆盖正常路径和关键异常路径**
3. **状态机测试覆盖所有合法流转和非法流转被拒绝的场景**
4. **使用 `UserContextHolder` 模拟用户上下文**（因为没有 HTTP 请求）
5. **测试数据自包含**：每个测试创建自己需要的 fixture，不依赖其他测试的副作用

## 反模式（禁止）

```java
// ❌ 使用 any 绕过类型检查（不适用于 Java，但等价行为）
Object result = someMethod();
((TblDesign) result).getStatus();  // 不安全的强制转换

// ❌ 测试实现细节而非行为
verify(mockMapper).selectById(anyLong());  // 不应 mock Mapper

// ✅ 测试公开行为
TblDesign design = service.getDesignWithFields(1L);
assertThat(design.getFields()).isNotEmpty();

// ❌ 测试之间互相依赖
private static Long sharedDesignId;  // 不要用静态变量在测试间传数据

// ✅ 每个测试自给自足
TblDesign design = createDesign("TBL_SELF_CONTAINED");
```
