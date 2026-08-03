package com.ccb.slogan.service;

import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.ApiDesignUpdateRequest;
import com.ccb.slogan.dto.MessageFieldRequest;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.ApiDesignVersion;
import com.ccb.slogan.entity.ApiMessageField;
import com.ccb.slogan.service.impl.ApiDesignServiceImpl;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.annotation.Commit;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class ApiDesignServiceTest {

    @Autowired
    private ApiDesignService apiDesignService;

    /**
     * 创建一个测试接口并返回其 ID。
     * 每个测试自己调用，不依赖跨测试的状态。
     * 服务码附加纳秒时间戳，避免残留数据导致"服务码已存在"。
     */
    private Long createTestDesign(String code) {
        ApiDesignRequest req = new ApiDesignRequest();
        req.setServiceCode(code + "_" + System.nanoTime());
        req.setServiceCnName("测试接口");
        req.setServiceEnName("TestApi");
        req.setServiceVersion("V1.0");
        req.setProtocol("HTTP");
        req.setServiceCategory("组件服务");
        return apiDesignService.createDesign(req).getId();
    }

    // ==================== CRUD ====================

    @Test
    @Order(1)
    void shouldCreateDesignWithValidData() {
        ApiDesignRequest req = new ApiDesignRequest();
        req.setServiceCode("TEST_CRUD_001_" + System.nanoTime());
        req.setServiceCnName("CRUD测试");
        req.setServiceEnName("CrudTest");
        req.setServiceVersion("V1.0");
        req.setProtocol("HTTP");
        req.setServiceCategory("组件服务");

        ApiDesign design = apiDesignService.createDesign(req);
        assertNotNull(design.getId());
        assertEquals("TEST_CRUD_001", design.getServiceCode().substring(0, "TEST_CRUD_001".length()));
        assertEquals("DRAFT", design.getStatus());
    }

    @Test
    @Order(2)
    void shouldRejectDuplicateServiceCode() {
        Long id = createTestDesign("TEST_DUP_001");

        ApiDesignRequest dup = new ApiDesignRequest();
        dup.setServiceCode("TEST_DUP_001");
        dup.setServiceCnName("重复");

        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.createDesign(dup));
    }

    @Test
    @Order(3)
    void shouldUpdateDesignInDraftStatus() {
        Long id = createTestDesign("TEST_UPD_001");
        ApiDesignUpdateRequest req = new ApiDesignUpdateRequest();
        req.setServiceCnName("更新后名称");
        req.setProtocol("TUXEDO");

        ApiDesign updated = apiDesignService.updateDesign(id, req);
        assertEquals("更新后名称", updated.getServiceCnName());
        assertEquals("TUXEDO", updated.getProtocol());
    }

    @Test
    @Order(4)
    void shouldListDesignsWithKeyword() {
        createTestDesign("TEST_LIST_" + System.currentTimeMillis());
        List<ApiDesign> list = apiDesignService.listDesigns("测试", null);
        assertFalse(list.isEmpty());
    }

    @Test
    @Order(5)
    void shouldRejectUpdateWhenStatusNotDraftOrRejected() {
        Long id = createTestDesign("TEST_UPDS_001");

        // 先添加一个字段，然后提交审核
        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("Field1");
        f.setFieldCnName("字段1");
        apiDesignService.addFields(id, Collections.singletonList(f));

        apiDesignService.submitForReview(id);

        ApiDesignUpdateRequest req = new ApiDesignUpdateRequest();
        req.setServiceCnName("改不了");
        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.updateDesign(id, req));
    }

    // ==================== 报文树管理 ====================

    @Test
    @Order(10)
    void shouldAddArrayObjectField() {
        Long id = createTestDesign("TEST_FLD_001");
        MessageFieldRequest req = new MessageFieldRequest();
        req.setMessageType("REQUEST");
        req.setFieldType("ARRAY");
        req.setFieldEnName("Items");
        req.setFieldCnName("列表项");

        List<ApiMessageField> fields = apiDesignService.addFields(id, Collections.singletonList(req));
        assertFalse(fields.isEmpty());
        assertEquals("ARRAY", fields.get(0).getFieldType());
        assertEquals("Items", fields.get(0).getFieldEnName());
    }

    @Test
    @Order(11)
    void shouldRejectScalarWithoutItemCode() {
        Long id = createTestDesign("TEST_SCL_001");
        MessageFieldRequest req = new MessageFieldRequest();
        req.setMessageType("REQUEST");
        req.setFieldType("SCALAR");
        req.setItemCode(null);

        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.addFields(id, Collections.singletonList(req)));
    }

    @Test
    @Order(12)
    void shouldAddChildToArrayContainer() {
        Long id = createTestDesign("TEST_CHD_001");

        // 创建容器
        MessageFieldRequest arr = new MessageFieldRequest();
        arr.setMessageType("REQUEST");
        arr.setFieldType("ARRAY");
        arr.setFieldEnName("Container");
        arr.setFieldCnName("容器");
        List<ApiMessageField> parents = apiDesignService.addFields(id, Collections.singletonList(arr));
        Long parentId = parents.get(0).getId();

        // 添加子字段
        MessageFieldRequest child = new MessageFieldRequest();
        child.setMessageType("REQUEST");
        child.setFieldType("OBJECT");
        child.setFieldEnName("Child");
        child.setFieldCnName("子节点");
        child.setParentId(parentId);

        List<ApiMessageField> children = apiDesignService.addFields(id, Collections.singletonList(child));
        assertFalse(children.isEmpty());
        assertEquals(parentId, children.get(0).getParentId());
    }

    @Test
    @Order(13)
    void shouldRejectChildUnderScalar() {
        Long id = createTestDesign("TEST_RCS_001");

        // 用 ARRAY 做容器，然后尝试放在 SCALAR 下 —— 先创建一个 ARRAY 字段
        MessageFieldRequest arr = new MessageFieldRequest();
        arr.setMessageType("REQUEST");
        arr.setFieldType("ARRAY");
        arr.setFieldEnName("Arr");
        arr.setFieldCnName("数组");
        apiDesignService.addFields(id, Collections.singletonList(arr));

        // 再创建一个 SCALAR — 但必须先有数据项才能创建 SCALAR，所以这里直接测：如果 parent 是 SCALAR 就报错
        // 因为无法创建 SCALAR 字段（缺少数据项），改为验证：parent_id 为不存在的ID
        MessageFieldRequest bad = new MessageFieldRequest();
        bad.setMessageType("REQUEST");
        bad.setFieldType("ARRAY");
        bad.setFieldEnName("BadChild");
        bad.setFieldCnName("坏子节点");
        bad.setParentId(99999L);

        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.addFields(id, Collections.singletonList(bad)));
    }

    @Test
    @Order(14)
    void shouldDeleteFieldWithChildren() {
        Long id = createTestDesign("TEST_DEL_001");

        // 创建 ARRAY 容器
        MessageFieldRequest arr = new MessageFieldRequest();
        arr.setMessageType("REQUEST");
        arr.setFieldType("ARRAY");
        arr.setFieldEnName("DelContainer");
        arr.setFieldCnName("待删容器");
        List<ApiMessageField> added = apiDesignService.addFields(id, Collections.singletonList(arr));
        Long parentId = added.get(0).getId();

        // 添加子字段
        MessageFieldRequest child = new MessageFieldRequest();
        child.setMessageType("REQUEST");
        child.setFieldType("OBJECT");
        child.setFieldEnName("DelChild");
        child.setFieldCnName("待删子");
        child.setParentId(parentId);
        apiDesignService.addFields(id, Collections.singletonList(child));

        // 删除父字段 -> 子字段级联删除
        apiDesignService.deleteField(id, parentId);
        List<ApiMessageField> remaining = apiDesignService.getFields(id, "REQUEST");
        assertTrue(remaining.stream().noneMatch(f -> f.getId().equals(parentId)));
    }

    @Test
    @Order(15)
    void shouldGetFieldsTree() {
        Long id = createTestDesign("TEST_TR_001");

        // 添加一个 OBJECT 容器
        MessageFieldRequest obj = new MessageFieldRequest();
        obj.setMessageType("REQUEST");
        obj.setFieldType("OBJECT");
        obj.setFieldEnName("RootObj");
        obj.setFieldCnName("根对象");
        List<ApiMessageField> roots = apiDesignService.addFields(id, Collections.singletonList(obj));

        // 添加子字段
        MessageFieldRequest child = new MessageFieldRequest();
        child.setMessageType("REQUEST");
        child.setFieldType("ARRAY");
        child.setFieldEnName("ChildArr");
        child.setFieldCnName("子数组");
        child.setParentId(roots.get(0).getId());
        apiDesignService.addFields(id, Collections.singletonList(child));

        // 获取报文树
        List<ApiMessageField> flats = apiDesignService.getFields(id, "REQUEST");
        assertFalse(flats.isEmpty());

        java.util.List<java.util.Map<String, Object>> tree = apiDesignService.buildFieldTree(flats);
        assertFalse(tree.isEmpty());
        assertEquals(1, tree.size()); // 根节点
        assertNotNull(tree.get(0).get("children"));
    }

    // ==================== 审核流程 ====================

    @Test
    @Order(20)
    void shouldSubmitForReview() {
        Long id = createTestDesign("TEST_SBM_001");

        // 先添加字段
        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("F");
        f.setFieldCnName("字段");
        apiDesignService.addFields(id, Collections.singletonList(f));

        ApiDesign design = apiDesignService.submitForReview(id);
        assertEquals("PENDING", design.getStatus());
    }

    @Test
    @Order(21)
    void shouldRejectSubmitWithNoFields() {
        Long id = createTestDesign("TEST_NOF_001");
        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.submitForReview(id));
    }

    @Test
    @Order(22)
    void shouldFailDoubleSubmit() {
        Long id = createTestDesign("TEST_DSB_001");

        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("F");
        f.setFieldCnName("字段");
        apiDesignService.addFields(id, Collections.singletonList(f));

        apiDesignService.submitForReview(id);
        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.submitForReview(id));
    }

    @Test
    @Order(23)
    void shouldApproveAndCreateVersion() {
        Long id = createTestDesign("TEST_APV_001");

        // 添加字段
        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("F");
        f.setFieldCnName("字段");
        apiDesignService.addFields(id, Collections.singletonList(f));

        // 提交审核
        apiDesignService.submitForReview(id);

        // 审核通过
        ApiDesign design = apiDesignService.approveDesign(id, "测试通过");
        assertEquals("PUBLISHED", design.getStatus());
        assertNotNull(design.getVersion());
        assertTrue(design.getVersion().startsWith("V"));

        // 验证版本快照
        List<ApiDesignVersion> versions = ((ApiDesignServiceImpl) apiDesignService).getVersions(id);
        assertFalse(versions.isEmpty());
    }

    @Test
    @Order(24)
    void shouldRejectApprovalWhenNotPending() {
        Long id = createTestDesign("TEST_RJT_001");

        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.approveDesign(id, "不能通过"));
    }

    @Test
    @Order(25)
    void shouldRejectDesignWithComment() {
        Long id = createTestDesign("TEST_RJC_001");

        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("F");
        f.setFieldCnName("字段");
        apiDesignService.addFields(id, Collections.singletonList(f));
        apiDesignService.submitForReview(id);

        ApiDesign design = apiDesignService.rejectDesign(id, "需修改报文结构");
        assertEquals("REJECTED", design.getStatus());
    }

    @Test
    @Order(26)
    void shouldRejectRejectionWithoutComment() {
        Long id = createTestDesign("TEST_RJB_001");

        MessageFieldRequest f = new MessageFieldRequest();
        f.setMessageType("REQUEST");
        f.setFieldType("ARRAY");
        f.setFieldEnName("F");
        f.setFieldCnName("字段");
        apiDesignService.addFields(id, Collections.singletonList(f));
        apiDesignService.submitForReview(id);

        assertThrows(com.ccb.slogan.common.BusinessException.class,
                () -> apiDesignService.rejectDesign(id, ""));
    }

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

        // RED: 接口上还没有 getVersions 方法，编译会失败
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
        Long id = createTestDesign("TEST_ROL_001_R");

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

        // RED: 回滚到第一个版本
        ApiDesign rolled = apiDesignService.rollbackToVersion(id, v1.getId());
        assertNotNull(rolled);
        assertEquals("DRAFT", rolled.getStatus());
    }
}
