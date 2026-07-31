-- ============================================================
-- Slogan 在线数据库与接口设计平台 — 初始化 DDL
-- MySQL 5.7+ 兼容
-- ============================================================

CREATE DATABASE IF NOT EXISTS slogan
  DEFAULT CHARACTER SET utf8mb4
  DEFAULT COLLATE utf8mb4_general_ci;

USE slogan;

-- -----------------------------------------------------------
-- 1. 系统用户
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS sys_user (
    id            BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    username      VARCHAR(50)  NOT NULL COMMENT '用户名',
    password      VARCHAR(200) NOT NULL COMMENT '密码(BCrypt)',
    name          VARCHAR(50)  DEFAULT NULL COMMENT '姓名',
    system_id     VARCHAR(50)  DEFAULT NULL COMMENT '所属系统',
    roles         VARCHAR(200) DEFAULT NULL COMMENT '角色(逗号分隔: admin,developer,reviewer)',
    default_role  VARCHAR(20)  DEFAULT NULL COMMENT '默认角色',
    enabled       TINYINT(1)   NOT NULL DEFAULT 1 COMMENT '是否启用',
    created_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_username (username)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统用户';

-- -----------------------------------------------------------
-- 2. 标准数据项
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS std_data_item (
    id                 BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    item_code          VARCHAR(20)  NOT NULL COMMENT '数据项编号',
    category           VARCHAR(50)  DEFAULT NULL COMMENT '数据项分类',
    major_class        VARCHAR(50)  DEFAULT NULL COMMENT '信息大类',
    minor_class        VARCHAR(50)  DEFAULT NULL COMMENT '信息小类',
    en_short_name      VARCHAR(50)  DEFAULT NULL COMMENT '英文简称',
    cn_name            VARCHAR(200) DEFAULT NULL COMMENT '中文名称',
    en_name            VARCHAR(200) DEFAULT NULL COMMENT '英文名称',
    business_purpose   TEXT         DEFAULT NULL COMMENT '业务目的',
    business_definition TEXT        DEFAULT NULL COMMENT '业务定义',
    data_category      VARCHAR(20)  DEFAULT NULL COMMENT '数据类别(数值类/编码类/日期类/文本类)',
    data_format        VARCHAR(50)  DEFAULT NULL COMMENT '数据格式',
    valid_domain_value VARCHAR(500) DEFAULT NULL COMMENT '有效域值',
    domain_code        VARCHAR(20)  DEFAULT NULL COMMENT '域编号',
    domain_cn_name     VARCHAR(100) DEFAULT NULL COMMENT '域中文名',
    cobol_format       VARCHAR(50)  DEFAULT NULL COMMENT 'COBOL数据格式',
    c_format           VARCHAR(50)  DEFAULT NULL COMMENT 'C数据格式',
    java_format        VARCHAR(50)  DEFAULT NULL COMMENT 'JAVA数据格式',
    oracle_format      VARCHAR(50)  DEFAULT NULL COMMENT 'ORACLE数据格式',
    mysql_format       VARCHAR(50)  DEFAULT NULL COMMENT 'MYSQL数据格式',
    xml_data_type      VARCHAR(20)  DEFAULT NULL COMMENT '报文数据类型(XML)',
    xml_data_length    INT          DEFAULT NULL COMMENT '报文数据长度(XML)',
    status             CHAR(1)      NOT NULL DEFAULT 'Y' COMMENT '状态(Y有效/N停用)',
    created_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time       DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_item_code (item_code),
    INDEX idx_major_class (major_class),
    INDEX idx_minor_class (minor_class),
    INDEX idx_cn_name (cn_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='标准数据项';

-- -----------------------------------------------------------
-- 3. 码值
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS std_code_value (
    id                  BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    domain_code         VARCHAR(20)  NOT NULL COMMENT '域编号',
    domain_cn_name      VARCHAR(100) DEFAULT NULL COMMENT '域中文名称',
    code_value          VARCHAR(50)  NOT NULL COMMENT '代码取值',
    code_cn_name        VARCHAR(200) DEFAULT NULL COMMENT '代码中文名称',
    code_en_short       VARCHAR(50)  DEFAULT NULL COMMENT '代码英文简称',
    code_en_translation VARCHAR(200) DEFAULT NULL COMMENT '代码英文翻译',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_domain_code_value (domain_code, code_value),
    INDEX idx_domain_code (domain_code),
    INDEX idx_code_cn_name (code_cn_name)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='码值';

-- -----------------------------------------------------------
-- 4. 数据库表设计
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS tbl_design (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    table_code     VARCHAR(50)  NOT NULL COMMENT '库表编号',
    schema_name    VARCHAR(50)  DEFAULT NULL COMMENT '模式名',
    table_en_name  VARCHAR(100) DEFAULT NULL COMMENT '表英文名',
    table_cn_name  VARCHAR(200) DEFAULT NULL COMMENT '表中文名',
    system_id      VARCHAR(50)  DEFAULT NULL COMMENT '所属系统',
    db_type        VARCHAR(20)  DEFAULT NULL COMMENT '数据库类型(MYSQL/ORACLE)',
    table_comment  TEXT         DEFAULT NULL COMMENT '表注释',
    status         VARCHAR(20)  NOT NULL DEFAULT 'DRAFT' COMMENT '状态(DRAFT/PENDING/PUBLISHED/REJECTED)',
    version        VARCHAR(20)  DEFAULT NULL COMMENT '版本号',
    creator_id     BIGINT       DEFAULT NULL COMMENT '创建人ID',
    created_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time   DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_table_code (table_code),
    INDEX idx_system_id (system_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='数据库表设计';

-- -----------------------------------------------------------
-- 5. 表字段
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS tbl_field (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    table_design_id BIGINT       NOT NULL COMMENT '关联表设计ID',
    item_code       VARCHAR(20)  DEFAULT NULL COMMENT '数据项编号',
    field_en_name   VARCHAR(100) DEFAULT NULL COMMENT '字段英文名',
    field_cn_name   VARCHAR(200) DEFAULT NULL COMMENT '字段中文名',
    data_format     VARCHAR(50)  DEFAULT NULL COMMENT '数据格式',
    is_primary_key  CHAR(1)      NOT NULL DEFAULT 'N' COMMENT '是否主键(Y/N)',
    is_nullable     CHAR(1)      NOT NULL DEFAULT 'Y' COMMENT '是否允许为空(Y/N)',
    default_value   VARCHAR(200) DEFAULT NULL COMMENT '缺省值',
    remark          VARCHAR(500) DEFAULT NULL COMMENT '备注',
    security_level  VARCHAR(10)  DEFAULT NULL COMMENT '安全分级',
    sort_order      INT          NOT NULL DEFAULT 0 COMMENT '排序序号',
    PRIMARY KEY (id),
    INDEX idx_table_design_id (table_design_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表字段';

-- -----------------------------------------------------------
-- 6. 表索引
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS tbl_index (
    id              BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    table_design_id BIGINT       NOT NULL COMMENT '关联表设计ID',
    index_name      VARCHAR(100) DEFAULT NULL COMMENT '索引名称',
    index_type      VARCHAR(20)  NOT NULL DEFAULT 'NORMAL' COMMENT '索引类型(NORMAL/UNIQUE)',
    field_list      TEXT         DEFAULT NULL COMMENT '索引字段列表(JSON)',
    PRIMARY KEY (id),
    INDEX idx_table_design_id (table_design_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表索引';

-- -----------------------------------------------------------
-- 7. 表设计版本快照
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS tbl_design_version (
    id               BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    table_design_id  BIGINT       NOT NULL COMMENT '关联表设计ID',
    version          VARCHAR(20)  NOT NULL COMMENT '版本号',
    snapshot_json    MEDIUMTEXT   NOT NULL COMMENT '设计JSON快照',
    created_time     DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_table_design_id (table_design_id),
    INDEX idx_version (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='表设计版本快照';

-- -----------------------------------------------------------
-- 8. 审核记录
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS review_record (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    target_type    VARCHAR(20)  NOT NULL COMMENT '审核对象类型(TABLE/API)',
    target_id      BIGINT       NOT NULL COMMENT '审核对象ID',
    reviewer_id    BIGINT       NOT NULL COMMENT '审核人ID',
    review_result  VARCHAR(20)  NOT NULL COMMENT '审核结果(PASS/REJECT)',
    review_comment TEXT         DEFAULT NULL COMMENT '审核意见',
    reviewed_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '审核时间',
    PRIMARY KEY (id),
    INDEX idx_target (target_type, target_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='审核记录';

-- -----------------------------------------------------------
-- 9. 操作日志
-- -----------------------------------------------------------
CREATE TABLE IF NOT EXISTS operation_log (
    id             BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键',
    target_type    VARCHAR(20)  NOT NULL COMMENT '操作对象类型(TABLE/API)',
    target_id      BIGINT       DEFAULT NULL COMMENT '操作对象ID',
    operator_id    BIGINT       NOT NULL COMMENT '操作人ID',
    operation_type VARCHAR(50)  NOT NULL COMMENT '操作类型',
    operation_desc TEXT         DEFAULT NULL COMMENT '操作说明',
    operated_time  DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '操作时间',
    PRIMARY KEY (id),
    INDEX idx_target (target_type, target_id),
    INDEX idx_operator (operator_id),
    INDEX idx_operated_time (operated_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='操作日志';

-- -----------------------------------------------------------
-- 初始化模拟用户数据
-- -----------------------------------------------------------
-- 密码均为明文 "123456" 的 BCrypt 加密结果
INSERT INTO sys_user (username, password, name, system_id, roles, default_role, enabled) VALUES
('admin',     '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '管理员',   'SYS_ADMIN', 'admin',           'admin',     1),
('zhangsan',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '张三',    'N-CIMP',    'developer',        'developer',  1),
('lisi',      '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '李四',    'N-CIMP',    'developer',        'developer',  1),
('reviewer',  '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '审核员',  'SYS_ADMIN',  'reviewer',         'reviewer',   1),
('superuser', '$2a$10$N.zmdr9k7uOCQb376NoUnuTJ8iAt6Z5EHsM8lE9lBOsl7iAt6Z5Eh', '超级用户','SYS_ADMIN',  'admin,developer,reviewer', 'admin', 1);
