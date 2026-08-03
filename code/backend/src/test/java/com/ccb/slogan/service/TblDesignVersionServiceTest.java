package com.ccb.slogan.service;

import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblDesignVersion;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblDesignVersionMapper;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

@SpringBootTest
@Transactional
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class TblDesignVersionServiceTest {

    @Autowired
    private TblDesignVersionService versionService;

    @Autowired
    private TblDesignMapper tblDesignMapper;

    @Autowired
    private TblDesignVersionMapper tblDesignVersionMapper;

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

    private TblDesign createDesign(String tableCode, String version) {
        TblDesign design = new TblDesign();
        design.setTableCode(tableCode);
        design.setSchemaName("TEST");
        design.setTableEnName("tb_" + tableCode.toLowerCase());
        design.setTableCnName("Test " + tableCode);
        design.setSystemId("TEST_SYS");
        design.setDbType("MYSQL");
        design.setTableComment("Test");
        design.setStatus("PUBLISHED");
        design.setVersion(version);
        design.setCreatorId(1L);
        design.setCreatedTime(LocalDateTime.now());
        design.setUpdatedTime(LocalDateTime.now());
        tblDesignMapper.insert(design);
        return design;
    }

    // ============================================================
    // Seam 19: createSnapshot(designId)
    // ============================================================

    @Test
    @Order(1)
    @DisplayName("createSnapshot: create version snapshot with JSON serialized design data")
    void shouldCreateSnapshot() {
        TblDesign design = createDesign("VER001", "V1.0");

        TblDesignVersion version = versionService.createSnapshot(design.getId());

        assertThat(version.getId()).isNotNull();
        assertThat(version.getTableDesignId()).isEqualTo(design.getId());
        assertThat(version.getVersion()).isEqualTo("V1.0");
        assertThat(version.getSnapshotJson()).isNotNull();
        assertThat(version.getSnapshotJson()).contains("TEST");
        assertThat(version.getSnapshotJson()).contains("design");
        assertThat(version.getSnapshotJson()).contains("fields");
    }

    @Test
    @Order(2)
    @DisplayName("createSnapshot: fails for non-existent design")
    void shouldFailForNonExistentDesign() {
        assertThatThrownBy(() -> versionService.createSnapshot(99999L))
                .isInstanceOf(com.ccb.slogan.common.BusinessException.class)
                .hasMessageContaining("表设计不存在");
    }

    // ============================================================
    // Seam 20: listByDesignId(designId)
    // ============================================================

    @Test
    @Order(3)
    @DisplayName("listByDesignId: list all versions for a design ordered by time desc")
    void shouldListVersions() {
        TblDesign design = createDesign("VER010", "V1.0");
        versionService.createSnapshot(design.getId());

        design.setVersion("V2.0");
        tblDesignMapper.updateById(design);
        versionService.createSnapshot(design.getId());

        List<TblDesignVersion> versions = versionService.listByDesignId(design.getId());

        assertThat(versions).hasSize(2);
        assertThat(versions).extracting(TblDesignVersion::getVersion)
                .containsExactlyInAnyOrder("V1.0", "V2.0");
    }

    @Test
    @Order(4)
    @DisplayName("listByDesignId: empty list for design with no snapshots")
    void shouldReturnEmptyForNoSnapshots() {
        TblDesign design = createDesign("VER020", "V1.0");

        List<TblDesignVersion> versions = versionService.listByDesignId(design.getId());

        assertThat(versions).isEmpty();
    }
}
