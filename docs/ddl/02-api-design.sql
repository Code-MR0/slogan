-- ============================================================
-- Slogan Phase 2 — 接口设计模块 DDL
-- MySQL 5.7+ 兼容
-- ============================================================

USE slogan;

-- -----------------------------------------------------------
-- 1. 接口设计主表
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS api_design (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    service_code     VARCHAR(20)  NOT NULL COMMENT '服务码(9位)',
    service_cn_name  VARCHAR(100) DEFAULT NULL COMMENT '服务中文名称',
    service_en_name  VARCHAR(100) DEFAULT NULL COMMENT '服务英文名称',
    service_version  VARCHAR(10)  DEFAULT NULL COMMENT '服务版本',
    component_code   VARCHAR(50)  DEFAULT NULL COMMENT '所属组件',
    system_id        VARCHAR(50)  DEFAULT NULL COMMENT '所属系统',
    service_category VARCHAR(20)  DEFAULT NULL COMMENT '服务类别(组件服务/代理服务)',
    protocol         VARCHAR(50)  DEFAULT NULL COMMENT '通讯协议(HTTP/TUXEDO/TCP/IP)',
    priority         INT          DEFAULT NULL COMMENT '服务优先级',
    flow_control     INT          DEFAULT NULL COMMENT '服务流量控制',
    reversible       CHAR(1)      DEFAULT 'N' COMMENT '是否可冲正(Y/N)',
    available        CHAR(1)      DEFAULT 'Y' COMMENT '服务可用状态(Y/N)',
    description      TEXT         DEFAULT NULL COMMENT '服务信息描述',
    status           VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态(DRAFT/PENDING/PUBLISHED/REJECTED)',
    version          VARCHAR(20)  DEFAULT NULL COMMENT '版本号',
    creator_id       BIGINT       DEFAULT NULL COMMENT '创建人ID',
    created_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_service_code (service_code),
    INDEX idx_system_id (system_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口设计';

-- -----------------------------------------------------------
-- 2. 接口报文字段 (邻接表实现树形结构)
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS api_message_field (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    api_design_id   BIGINT       NOT NULL COMMENT '关联接口设计ID',
    parent_id       BIGINT       DEFAULT NULL COMMENT '父字段ID(NULL=顶级字段)',
    message_type    VARCHAR(20)  NOT NULL COMMENT '报文类型(REQUEST/RESPONSE)',
    field_type      VARCHAR(20)  NOT NULL COMMENT '字段类型(SCALAR=单值/ARRAY=数组/OBJECT=对象)',
    item_code       VARCHAR(20)  DEFAULT NULL COMMENT '数据项编号(仅SCALAR类型有值)',
    field_en_name   VARCHAR(100) DEFAULT NULL COMMENT '栏位项目名称(字段英文名)',
    field_cn_name   VARCHAR(200) DEFAULT NULL COMMENT '中文名称',
    xml_data_type   VARCHAR(20)  DEFAULT NULL COMMENT '报文数据类型(XML)',
    xml_data_length INT          DEFAULT NULL COMMENT '报文数据长度(XML)',
    is_required     CHAR(1)      DEFAULT 'N' COMMENT '是否必须(Y/N)',
    description     TEXT         DEFAULT NULL COMMENT '数据项说明',
    sort_order      VARCHAR(100) NOT NULL DEFAULT '1' COMMENT '排序序号(支持多级编号如5.3.1)',
    level           INT          NOT NULL DEFAULT 0 COMMENT '嵌套层级(0=根级,1=二级,2=三级...)',
    source_table_id BIGINT       DEFAULT NULL COMMENT '来源表ID(引用表字段时记录)',
    PRIMARY KEY (id),
    INDEX idx_api_design_id (api_design_id),
    INDEX idx_parent_id (parent_id),
    INDEX idx_message_type (message_type)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口报文字段';

-- -----------------------------------------------------------
-- 3. 接口设计版本快照
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS api_design_version (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    api_design_id   BIGINT       NOT NULL COMMENT '关联接口设计ID',
    version         VARCHAR(20)  NOT NULL COMMENT '版本号',
    snapshot_json   MEDIUMTEXT   NOT NULL COMMENT '设计JSON快照',
    created_time    DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_api_design_id (api_design_id),
    INDEX idx_version (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口设计版本快照';
