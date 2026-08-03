package com.ccb.slogan.service;

import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.FieldRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.entity.ReviewRecord;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblDesignVersion;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblDesignVersionMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class ReviewRecordServiceTest {

    @Autowired
    private ReviewRecordService reviewRecordService;

    @Autowired
    private TblDesignMapper tblDesignMapper;

    @Autowired
    private TblDesignVersionMapper tblDesignVersionMapper;

    @Autowired
    private StdDataItemMapper stdDataItemMapper;

    @BeforeEach
    void setUp() {
        UserContextHolder.setUserId(1L);
        UserContextHolder.setUsername("test");
        UserContextHolder.setSystemId("TEST_SYS");
    }

    @AfterEach
    void tearDown() {
        UserContextHolder.clear();
    }

    private TblDesign createDesign(String tableCode, String status) {
        TblDesign design = new TblDesign();
        design.setTableCode(tableCode);
        design.setSchemaName("TEST");
        design.setTableEnName("tb_" + tableCode.toLowerCase());
        design.setTableCnName("Test " + tableCode);
        design.setSystemId("TEST_SYS");
        design.setDbType("MYSQL");
        design.setTableComment("Test");
        design.setStatus(status);
        design.setCreatorId(1L);
        design.setCreatedTime(LocalDateTime.now());
        design.setUpdatedTime(LocalDateTime.now());
        tblDesignMapper.insert(design);
        return design;
    }

    // ============================================================
    // Seam 16: approve(designId, comment)
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("approve: approve pending design, status becomes PUBLISHED and version incremented")
    void shouldApprovePendingDesign() {
        TblDesign design = createDesign("RV001", "PENDING");

        ReviewRecord record = reviewRecordService.approve(design.getId(), "Looks good");

        assertThat(record.getReviewResult()).isEqualTo("PASS");
        assertThat(record.getReviewComment()).isEqualTo("Looks good");

        TblDesign updated = tblDesignMapper.selectById(design.getId());
        assertThat(updated.getStatus()).isEqualTo("PUBLISHED");
        assertThat(updated.getVersion()).isNotNull();
        assertThat(updated.getVersion()).startsWith("V");
    }

    @Test
    @Order(2)
    @DisplayName("approve: creates version snapshot on approval")
    void shouldCreateSnapshotOnApproval() {
        TblDesign design = createDesign("RV002", "PENDING");

        reviewRecordService.approve(design.getId(), null);

        List<TblDesignVersion> versions = tblDesignVersionMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<TblDesignVersion>()
                        .eq(TblDesignVersion::getTableDesignId, design.getId()));
        assertThat(versions).hasSize(1);
    }

    @Test
    @Order(3)
    @DisplayName("approve: reject approval when status is not PENDING")
    void shouldRejectApproveWhenNotPending() {
        TblDesign design = createDesign("RV003", "DRAFT");

        assertThatThrownBy(() -> reviewRecordService.approve(design.getId(), null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前状态不可审核");
    }

    // ============================================================
    // Seam 17: reject(designId, comment)
    // ============================================================

    @Test
    @Order(4)
    @DisplayName("reject: reject pending design with required comment, status becomes REJECTED")
    void shouldRejectPendingDesign() {
        TblDesign design = createDesign("RV010", "PENDING");

        ReviewRecord record = reviewRecordService.reject(design.getId(), "Missing required fields");

        assertThat(record.getReviewResult()).isEqualTo("REJECT");
        assertThat(record.getReviewComment()).isEqualTo("Missing required fields");

        TblDesign updated = tblDesignMapper.selectById(design.getId());
        assertThat(updated.getStatus()).isEqualTo("REJECTED");
    }

    @Test
    @Order(5)
    @DisplayName("reject: requires non-empty comment")
    void shouldRequireCommentOnReject() {
        TblDesign design = createDesign("RV011", "PENDING");

        assertThatThrownBy(() -> reviewRecordService.reject(design.getId(), ""))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("驳回时必须填写审核意见");

        assertThatThrownBy(() -> reviewRecordService.reject(design.getId(), null))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("驳回时必须填写审核意见");
    }

    @Test
    @Order(6)
    @DisplayName("reject: reject when status is not PENDING")
    void shouldRejectRejectWhenNotPending() {
        TblDesign design = createDesign("RV012", "PUBLISHED");

        assertThatThrownBy(() -> reviewRecordService.reject(design.getId(), "reason"))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("当前状态不可审核");
    }

    // ============================================================
    // Seam 18: listByDesignId(designId)
    // ============================================================

    @Test
    @Order(7)
    @DisplayName("listByDesignId: get review records for a design")
    void shouldListByDesignId() {
        TblDesign design = createDesign("RV020", "PENDING");
        reviewRecordService.reject(design.getId(), "First reject");

        // Reset status to PENDING and approve
        design.setStatus("PENDING");
        tblDesignMapper.updateById(design);
        reviewRecordService.approve(design.getId(), "Approved after fix");

        List<ReviewRecord> records = reviewRecordService.listByDesignId(design.getId());

        assertThat(records).hasSize(2);
        assertThat(records).extracting(ReviewRecord::getReviewResult)
                .containsExactlyInAnyOrder("PASS", "REJECT");
    }

    @Test
    @Order(8)
    @DisplayName("listByDesignId: empty list for design with no reviews")
    void shouldReturnEmptyForNoReviews() {
        TblDesign design = createDesign("RV021", "DRAFT");

        List<ReviewRecord> records = reviewRecordService.listByDesignId(design.getId());

        assertThat(records).isEmpty();
    }
}
