# 设计：Phase 2 — 接口设计模块与增强功能

## 架构方案

Phase 2 在现有单体 Java + Vue 2 架构上**增量添加模块**，不改变任何已有架构决策：

```
┌─────────────────────────────────────────────────────────┐
│                    Vue 2 前端 (slogan-web)               │
│  ┌──────────┐ ┌────────────┐ ┌───────────────────────┐ │
│  │ 已有页面  │ │ 新增页面    │ │ 增强已有页面           │ │
│  │ Home     │ │ ApiList    │ │ TableEdit + 索引配置   │ │
│  │ DataItems│ │ ApiEdit    │ │ Review + 批量审核      │ │
│  │ TableList│ │ ApiDetail  │ │ TableDetail + 操作日志  │ │
│  │ TableEdit│ │ ApiHistory │ │ ApiDetail + 操作日志   │ │
│  │ Review   │ │ ApiDiff    │ │ TableList + 操作入口   │ │
│  │ Users    │ │            │ │ ApiList + 操作入口     │ │
│  └──────────┘ └────────────┘ └───────────────────────┘ │
└────────────────────────────────────────────────────────┘
                           │ HTTP JSON
┌─────────────────────────────────────────────────────────┐
│                Spring Boot 后端 (src/)                   │
│  ┌───────────────┐ ┌──────────────┐ ┌───────────────┐ │
│  │ 新增 Controller │ │ 新增 Service  │ │ 新增 Entity    │ │
│  │ ApiDesign      │ │ ApiDesign     │ │ ApiDesign     │ │
│  │ ApiMsgField    │ │ ApiMsgField   │ │ ApiMsgField   │ │
│  │ OperationLog   │ │ OperationLog  │ │ (已有)        │ │
│  │ VersionDiff    │ │ VersionDiff   │ │ TblIndex(已有)│ │
│  └───────────────┘ └──────────────┘ └───────────────┘ │
│  ┌────────────────────────────────────────────────────┐ │
│  │ 修改已有组件                                        │ │
│  │ TblDesignController  + 索引API                     │ │
│  │ TblDesignService     + 索引CRUD + DDL含索引        │ │
│  │ ReviewController     + 批量审核API                 │ │
│  │ ReviewService        + 批量审核逻辑                │ │
│  └────────────────────────────────────────────────────┘ │
└─────────────────────────────────────────────────────────┘
                           │ MyBatis-Plus
┌─────────────────────────────────────────────────────────┐
│                      MySQL                              │
│  新增表: api_design, api_message_field                   │
│  已有表: tbl_index (已建表, 补充CRUD)                    │
│          operation_log (已建表, 补充写入+查询)            │
│  已有表不变: sys_user, std_data_item, std_code_value,     │
│             tbl_design, tbl_field, tbl_design_version,   │
│             review_record                               │
└─────────────────────────────────────────────────────────┘
```

### 新增数据库表

接口设计模块需要 2 张新表（PRD 已定义）：

**`api_design`** — 接口设计主表（14 个业务字段 + status/version/creator）
**`api_message_field`** — 报文结构树（parent_id 自引用实现无限嵌套，邻接表模型）

## 关键决策

### 决策 1：报文树形结构存储方案

- **选项**: A) 邻接表 (parent_id) / B) 物化路径 (path like '1/4/7') / C) 嵌套集 (lft/rgt)
- **选择**: A — 邻接表 (parent_id)
- **理由**:
  - 接口报文字段数通常 < 200，邻接表性能完全够用
  - 字段拖拽移动（升级/降级/排序）时只需要改 parent_id 和 sort_order，SQL 最简单
  - 与现有 `tbl_field` 的扁平设计一致，团队无学习成本
  - 查询时通过递归或应用层组装树，不需要数据库特定功能（兼容 MySQL 5.7+）
- **影响**: 查询报文时需要递归或应用层组装树；报文树操作（移动/升级/降级）需要事务保证一致性

### 决策 2：版本快照 vs 差量存储

- **选项**: A) JSON 快照（全量） / B) 差量存储（只存变更）
- **选择**: A — JSON 快照
- **理由**:
  - 与现有 `tbl_design_version` 表策略一致
  - 接口和表的变更粒度细，差量回放复杂且容易出错
  - 每个接口/表的版本数一般 < 100，全量 JSON 存储空间可接受（每条 ~10-50KB）
- **影响**: 版本对比需要在应用层对两个 JSON 快照做 diff

### 决策 3：版本 Diff 实现方式

- **选项**: A) 前端用 jsondiff 库 / B) 后端 Java 做 diff 返回结构化差异 / C) 返回两个快照前端对比
- **选择**: C — 返回两个快照，前端使用 `jsdiff` 或自定义对比逻辑
- **理由**:
  - 差异展示是纯 UI 逻辑，放前端更灵活
  - 简化后端 API（只返回两个版本快照）
  - 报文树 diff 需要特殊处理（递归对比树节点），放前端可配合 Vue 响应式渲染
- **影响**: 前端需引入轻量 diff 工具（如 `diff` npm 包，~5KB）

### 决策 4：操作日志写入策略

- **选项**: A) 切面注解 AOP / B) Service 层显式调用 / C) 数据库触发器
- **选择**: B — Service 层显式调用
- **理由**:
  - 与现有代码风格一致（记录日志前需要获取上下文信息如用户ID、操作对象等）
  - AOP 对业务侵入小但调试困难，且不同操作的日志内容差异大
  - Service 层显式调用最清晰，日志内容可定制
- **影响**: 每个需要记录日志的 Service 方法需添加 log 调用；后续可封装 `OperationLogRecorder` 工具类减少重复

### 决策 5：接口导出 Excel 方式

- **选项**: A) EasyExcel 模板填充 / B) Apache POI 自定义构建（与现有表导出一致）
- **选择**: B — Apache POI 自定义构建
- **理由**:
  - 与已有 `TblDesignController.exportWithPOI()` 风格一致
  - 接口导出模板复杂（单 Sheet，多区域：基本信息 + 请求报文 + 响应报文），EasyExcel 模板填充灵活性不足
- **影响**: 代码量较大，但可复用已有 POI 工具模式

### 决策 6：并发编辑乐观锁实现

- **选项**: A) 版本号乐观锁 (`updated_time` 匹配) / B) 悲观锁 (`SELECT ... FOR UPDATE`)
- **选择**: A — 乐观锁（基于 `updated_time` 字段）
- **理由**:
  - 并发编辑场景少（同一接口/表被多人同时编辑概率低）
  - 不阻塞读操作
  - 实现简单：保存时比较请求中的 `updatedTime` 与数据库当前值
- **影响**: 前端需在加载时保存 `updatedTime`，提交时回传；冲突时返回 409 让用户选择覆盖或放弃

## 数据流

### 接口设计核心流程

```
前端 ApiEdit.vue                   后端 ApiDesignController
     │                                    │
     ├─ POST /api/apis ──────────────────►│ createDesign()
     │  {基本信息}                         │   ├─ 检查服务码唯一性
     │                                    │   ├─ INSERT api_design
     │  ◄─── 返回 apiDesign (含ID) ────────┤   └─ 初始状态 DRAFT
     │                                    │
     ├─ POST /api/apis/{id}/fields ───────►│ addFields()
     │  [{parentId, fieldType, ...}]       │   ├─ 校验状态(仅DRAFT/REJECTED)
     │                                    │   ├─ 校验容器类型(仅ARRAY/OBJECT可加子)
     │  ◄─── 返回字段列表 ─────────────────┤   └─ INSERT api_message_field
     │                                    │
     ├─ PUT /api/apis/{id}/fields/{fid} ──►│ updateField() / moveField()
     │  移动/升级/降级                      │
     │                                    │
     ├─ POST /api/apis/{id}/submit ───────►│ submitForReview()
     │                                    │   ├─ 校验有报文
     │  ◄─── 状态 → PENDING ──────────────┤   └─ UPDATE status
     │                                    │
     ├─ POST /api/apis/{id}/approve ──────►│ approveDesign()  (审核员)
     │                                    │   ├─ 校验状态=PENDING
     │  ◄─── 状态 → PUBLISHED ────────────┤   ├─ 生成版本号 V{n}.0
     │                                    │   ├─ JSON序列化当前设计
     │                                    │   ├─ INSERT api_design_version
     │                                    │   └─ UPDATE status + version
     │                                    │
     ├─ GET /api/apis/{id}/export ────────►│ exportExcel()
     │  ◄─── .xlsx 文件流 ─────────────────┤   用 POI 构建导出
```

### 版本 Diff 流程

```
前端 ApiHistory.vue                    后端
     │
     ├─ GET /api/apis/{id}/versions ────► 返回版本列表 [{version, time, status}]
     │
     ├─ GET /api/apis/{id}/versions/{v} ► 返回该版本 JSON 快照 + 字段树
     │
     ├─ 用户选择 v1, v2 对比
     │   前端递归对比两个 JSON 快照
     │   差异渲染：绿色(新增)、红色(删除)、黄色(修改)
     │
     ├─ POST /api/apis/{id}/rollback ───► rollbackToVersion(versionId)
     │  {versionId}                       ├─ 读取历史快照
     │                                    ├─ 覆盖当前 api_design + api_message_field
     │                                    ├─ 生成新版本号 (如 V2.1)
     │                                    └─ INSERT 新版本快照
```

### 批量审核流程

```
前端 ReviewCenter.vue                 后端
     │
     ├─ 用户勾选多个待审核项
     │
     ├─ POST /api/review/batch ────────► batchReview()
     │  {                                  ├─ 遍历每个 targetId
     │    "targetType": "TABLE",           ├─ 逐个校验状态 = PENDING
     │    "ids": [1,2,3],                  ├─ 逐个通过/驳回
     │    "result": "PASS",                ├─ 通过的生成版本快照
     │    "comment": "批量通过"             └─ 返回成功/失败统计
     │  }
     ◄─── {success: 3, failed: 0}
```

## 数据库变更

### 新增 DDL

```sql
-- 接口设计主表
CREATE TABLE IF NOT EXISTS api_design (
    id              BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    service_code    VARCHAR(20) NOT NULL COMMENT '服务码(9位)',
    service_cn_name VARCHAR(100) DEFAULT NULL COMMENT '服务中文名称',
    service_en_name VARCHAR(100) DEFAULT NULL COMMENT '服务英文名称',
    service_version VARCHAR(10) DEFAULT NULL COMMENT '服务版本',
    component_code  VARCHAR(50) DEFAULT NULL COMMENT '所属组件',
    system_id       VARCHAR(50) DEFAULT NULL COMMENT '所属系统',
    service_category VARCHAR(20) DEFAULT NULL COMMENT '服务类别',
    protocol        VARCHAR(50) DEFAULT NULL COMMENT '通讯协议',
    priority        INT DEFAULT NULL COMMENT '服务优先级',
    flow_control    INT DEFAULT NULL COMMENT '服务流量控制',
    reversible      CHAR(1) DEFAULT 'N' COMMENT '是否可冲正',
    available       CHAR(1) DEFAULT 'Y' COMMENT '服务可用状态',
    description     TEXT DEFAULT NULL COMMENT '服务信息描述',
    status          VARCHAR(20) NOT NULL DEFAULT 'DRAFT' COMMENT '状态',
    version         VARCHAR(20) DEFAULT NULL COMMENT '版本号',
    creator_id      BIGINT DEFAULT NULL COMMENT '创建人ID',
    created_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE INDEX uk_service_code (service_code),
    INDEX idx_system_id (system_id),
    INDEX idx_status (status)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口设计';

-- 报文字段树(邻接表)
CREATE TABLE IF NOT EXISTS api_message_field (
    id              BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    api_design_id   BIGINT NOT NULL COMMENT '关联接口设计ID',
    parent_id       BIGINT DEFAULT NULL COMMENT '父字段ID(NULL=顶级)',
    message_type    VARCHAR(20) NOT NULL COMMENT '报文类型(REQUEST/RESPONSE)',
    field_type      VARCHAR(20) NOT NULL COMMENT '字段类型(SCALAR/ARRAY/OBJECT)',
    item_code       VARCHAR(20) DEFAULT NULL COMMENT '数据项编号(仅SCALAR)',
    field_en_name   VARCHAR(100) DEFAULT NULL COMMENT '字段英文名',
    field_cn_name   VARCHAR(200) DEFAULT NULL COMMENT '字段中文名',
    xml_data_type   VARCHAR(20) DEFAULT NULL COMMENT '报文数据类型',
    xml_data_length INT DEFAULT NULL COMMENT '报文数据长度',
    is_required     CHAR(1) DEFAULT 'N' COMMENT '是否必须(Y/N)',
    description     TEXT DEFAULT NULL COMMENT '数据项说明',
    sort_order      VARCHAR(100) NOT NULL DEFAULT '1' COMMENT '排序号(多级如5.3.1)',
    level           INT NOT NULL DEFAULT 0 COMMENT '嵌套层级',
    source_table_id BIGINT DEFAULT NULL COMMENT '来源表ID',
    PRIMARY KEY (id),
    INDEX idx_api_design_id (api_design_id),
    INDEX idx_parent_id (parent_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口报文字段';

-- 接口设计版本快照
CREATE TABLE IF NOT EXISTS api_design_version (
    id              BIGINT NOT NULL AUTO_INCREMENT COMMENT '主键',
    api_design_id   BIGINT NOT NULL COMMENT '关联接口设计ID',
    version         VARCHAR(20) NOT NULL COMMENT '版本号',
    snapshot_json   MEDIUMTEXT NOT NULL COMMENT '设计JSON快照',
    created_time    DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id),
    INDEX idx_api_design_id (api_design_id),
    INDEX idx_version (version)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='接口设计版本快照';
```

## API 定义

### 接口设计 (前缀 `/api/apis`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/apis` | 接口列表（筛选 keyword, status） |
| GET | `/api/apis/{id}` | 接口详情（含报文树） |
| POST | `/api/apis` | 创建接口 |
| PUT | `/api/apis/{id}` | 更新接口基本信息 |
| DELETE | `/api/apis/{id}` | 删除接口（仅 DRAFT 可删） |
| GET | `/api/apis/{id}/fields` | 获取报文树（按 messageType 筛选） |
| POST | `/api/apis/{id}/fields` | 添加报文字段（批量） |
| PUT | `/api/apis/{id}/fields/{fid}` | 更新字段属性 |
| DELETE | `/api/apis/{id}/fields/{fid}` | 删除字段（级联删子字段） |
| PUT | `/api/apis/{id}/fields/{fid}/move` | 移动字段（上移/下移/升级/降级） |
| POST | `/api/apis/{id}/submit` | 提交审核 |
| POST | `/api/apis/{id}/approve` | 审核通过（审核员） |
| POST | `/api/apis/{id}/reject` | 审核驳回（审核员） |
| GET | `/api/apis/{id}/export` | 导出 Excel |
| GET | `/api/apis/{id}/versions` | 版本列表 |
| GET | `/api/apis/{id}/versions/{vid}` | 版本详情（快照） |
| POST | `/api/apis/{id}/rollback` | 回滚到指定版本 |

### 表设计索引 (扩展现有 `/api/tables`)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/tables/{id}/indexes` | 索引列表 |
| POST | `/api/tables/{id}/indexes` | 添加索引 |
| PUT | `/api/tables/{id}/indexes/{idxId}` | 编辑索引 |
| DELETE | `/api/tables/{id}/indexes/{idxId}` | 删除索引 |

### 版本管理 (通用)

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/tables/{id}/versions` | 表版本列表 |
| GET | `/api/tables/{id}/versions/{vid}` | 表版本详情 |
| POST | `/api/tables/{id}/rollback` | 表回滚 |

### 审核 (扩展)

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/review/batch` | 批量审核 `{targetType, ids:[], result, comment}` |

### 操作日志

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/logs?targetType={}&targetId={}` | 按对象查询操作日志 |

## 前端页面

### 新增页面

| 路由 | 页面 | 说明 |
|------|------|------|
| `/apis` | ApiList.vue | 接口列表（筛选、搜索、新建入口） |
| `/apis/create` | ApiEdit.vue | 新建接口（基本信息 + 报文设计双区域） |
| `/apis/:id/edit` | ApiEdit.vue | 编辑接口（复用新建页面） |
| `/apis/:id/history` | VersionHistory.vue | 版本历史（列表 + 对比 + 回滚，通用：表/接口共用） |

### 修改页面

| 页面 | 修改内容 |
|------|----------|
| TableEdit.vue | 增加索引配置区域（右侧字段列表下方） |
| TableList.vue | 增加"操作日志"入口 |
| ReviewCenter.vue | 增加批量选择 + 批量审核按钮 |

## 影响分析

| 影响范围 | 变更类型 | 说明 |
|----------|----------|------|
| DDL | 新增 | 3 张新表 (api_design, api_message_field, api_design_version) |
| Entity | 新增 | 新增 ApiDesign, ApiMessageField, ApiDesignVersion 实体 |
| DTO | 新增 | ApiDesignRequest, ApiDesignUpdateRequest, MessageFieldRequest 等 |
| Controller | 新增 | ApiDesignController (~300 行) |
| Controller | 修改 | TblDesignController + 索引 API, + 版本列表/回滚 |
| Controller | 修改 | ReviewRecordController + 批量审核 |
| Controller | 新增 | OperationLogController |  
| Service | 新增 | ApiDesignService + impl (~500 行核心逻辑) |
| Service | 修改 | TblDesignService + 版本 diff 工具方法, + DDL 含索引 |
| Service | 新增 | OperationLogService 增强（切面或显式调用） |
| Security | 修改 | 接口设计按 system_id 数据隔离（多租户插件扩展） |
| 前端 Router | 修改 | 新增 4 条路由 |
| 前端 Store | 修改 | 扩展菜单权限（developer 可见"接口设计"菜单） |
| 前端 Views | 新增 | 3 个新页面，修改 3 个已有页面 |
| 已有功能 | 无影响 | 标准数据项、用户管理、表设计核心流程不受影响 |
