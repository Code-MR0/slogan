# 在线数据库与接口设计平台 — 架构设计 Spec

**Spec 版本:** V1.1  
**编写日期:** 2026-07-31  
**更新:** 基于 MVP 原型验证结果同步  
**来源:** Grilling 访谈 → MVP 原型 → 交互验证

---

## Problem Statement

当前团队在设计接口和数据库表时，依赖手工维护 Excel 文件，存在字段命名不规范、数据库重复定义、缺乏统一审核发布流程、接口与表之间缺乏关联引用等痛点。需要构建一个在线数据库与接口设计平台，实现标准化管理、在线设计、审核发布、版本控制和关联复用。

---

## Solution

构建一个基于 **Vue 2 + Spring Boot + MySQL** 的单体 Web 应用。

### MVP 范围（V1）

| 模块 | 说明 |
|------|------|
| 标准数据项管理 | Excel 导入、分类树浏览、搜索、详情、码值管理（导入+查询） |
| 数据库表设计 | 在线建表、左右分栏选字段（标准数据项 + 存量表）、DDL 预览、Excel 导出 |
| 审核发布 | 提交审核（确认）、审核通过/驳回（确认+意见）、审核通过生成版本快照 |
| 用户与权限 | 自建账号、3 角色 RBAC、按系统数据隔离、多角色切换 |

### 后续版本

- 接口设计模块
- 版本对比 (Diff) 与版本回滚
- 批量审核
- 操作日志
- 并发编辑乐观锁
- 索引配置

---

## User Stories

### 标准数据项管理

1. As a 管理员/架构师, I want to 通过 Excel 全量导入标准数据项, so that 平台的数据项库能与企业标准保持同步
2. As a 管理员/架构师, I want to 导入后在页面看到新增、更新、停用的统计结果, so that 我能确认导入是否成功
3. As a 开发工程师, I want to 按"信息大类-信息小类"树形浏览数据项, so that 我能快速定位需要的字段
4. As a 开发工程师, I want to 通过名称模糊搜索、编号精确查找、分类筛选来查找数据项, so that 我能高效找到目标数据项
5. As a 开发工程师, I want to 查看数据项的完整属性（各数据库格式、报文格式等）, so that 我能确认该数据项是否适用于当前设计
6. As a 开发工程师, I want to 查看数据项关联的码值列表, so that 我能了解该字段的合法取值范围
7. As a 管理员/架构师, I want to 切换到码值 Tab 页查看和搜索所有码值, so that 我能全局了解码值库
8. As a 管理员/架构师, I want to 通过 Excel 导入码值数据, so that 码值库与企业标准保持同步

### 数据库表设计

9. As a 开发工程师, I want to 在新 tab 全页中创建/编辑表设计（而非弹窗）, so that 我有更大的操作空间
10. As a 开发工程师, I want to 在左侧面板从标准数据项中搜索并勾选字段, so that 选中后点击"添加选中"即可加入右侧字段列表
11. As a 开发工程师, I want to 在左侧面板切换到"存量表"选项卡，选择一张已发布表后勾选其字段加入, so that 我能复用已有表结构
12. As a 开发工程师, I want to 添加字段后自动带出字段的英文名、中文名、数据格式且不可修改, so that 字段属性与标准数据项保持一致
13. As a 开发工程师, I want to 在右侧字段列表中配置是否主键、是否可空、缺省值、自定义备注, so that 我能完成字段级精细设计
14. As a 开发工程师, I want to 通过 ↑↓ 按钮调整字段顺序, so that 字段排列符合业务逻辑
15. As a 开发工程师, I want to 点击字段行的 👁 图标查看该字段关联的码值列表, so that 我能确认该字段的合法取值
16. As a 开发工程师, I want to 删除字段时弹出确认提示, so that 我避免误操作
17. As a 开发工程师, I want to 清空全部字段时弹出确认提示, so that 我避免误操作
18. As a 开发工程师, I want to 预览自动生成的 DDL（支持 MySQL 和 Oracle 两种格式）, so that 我能确认建表语句是否正确
19. As a 开发工程师, I want to 提交审核时弹出确认提示, so that 我明确知晓提交后不可编辑
20. As a 开发工程师, I want to 按所属系统、表名、状态筛选和搜索表, so that 我能快速找到目标表
21. As a 开发工程师, I want to 按标准模板导出表设计为 Excel, so that 我能提交给其他系统使用

### 审核发布流程

22. As a 开发工程师, I want to 将草稿状态的表提交审核（含确认）, so that 设计进入正式评审流程
23. As a 审核员, I want to 查看待审核的表列表, so that 我能按计划进行审核工作
24. As a 审核员, I want to 点击"通过"弹出确认对话框（含选填审核意见）后确认通过, so that 审核操作经过二次确认
25. As a 审核员, I want to 驳回时填写驳回理由（必填）, so that 提交人能明确知道需要修改什么
26. As a 审核员, I want to 审核通过后系统自动生成版本号, so that 每次发布都有版本记录

### 用户与权限

27. As a 管理员/架构师, I want to 创建、编辑（含多角色勾选）、删除用户账号, so that 我能管理平台的使用者
28. As a 管理员/架构师, I want to 为用户分配角色（管理员+架构师合并 / 开发工程师 / 审核员）, so that 用户的权限得到正确控制
29. As a 管理员/架构师, I want to 配置用户所属的系统/子系统, so that 数据隔离规则生效
30. As a 用户, I want to 通过用户名和密码登录平台, so that 我能安全访问平台
31. As a 多角色用户, I want to 在 header 下拉菜单中切换当前角色, so that 我能以不同身份使用平台
32. As a 用户, I want to 侧栏只显示当前角色有权访问的菜单, so that 界面简洁不混乱
33. As a 用户, I want to 只能看到自己所属系统的表, so that 不同系统的数据互相隔离
34. As a 用户, I want to 所有系统的标准数据项和码值全局可见, so that 我能参考企业级的标准字段库

---

## Implementation Decisions

### MVP 角色权限矩阵（3 角色）

| 角色 | 标准数据项 | 码值管理 | 表设计 | 审核 | 用户管理 | 可见菜单 |
|------|:---:|:---:|:---:|:---:|:---:|------|
| admin（管理员/架构师） | ✅ 导入 | ✅ 导入 | — | — | ✅ | 工作台、标准数据项、用户管理 |
| developer（开发工程师） | ✅ 浏览 | ✅ 浏览 | ✅ | — | — | 工作台、标准数据项、表设计 |
| reviewer（审核员） | ✅ 浏览 | ✅ 浏览 | — | ✅ | — | 工作台、标准数据项、审核中心 |

> 原 spec 中「系统管理员」与「数据架构师」合并为 admin 角色，同时承担数据项/码值导入和用户管理职责。

### 项目结构

- **单模块 Maven 项目**：一个 `pom.xml`，所有代码在同一个模块中
- **按技术层分包**：`controller` / `service` / `mapper` / `entity` / `dto` / `config`，各层内按业务模块分子包
- **Lombok**：使用 `@Data`、`@Builder`、`@Slf4j` 减少样板代码

### 数据库访问

- **MyBatis-Plus** 作为 ORM 层
- **数据库自增 ID (AUTO_INCREMENT BIGINT)** 作为所有表的主键策略
- **MyBatis-Plus Generator** 根据数据字典表结构生成 Entity、Mapper、Service、Controller 骨架代码
- **MyBatis-Plus 多租户插件 (TenantLineHandler)** 实现数据隔离：自动为表设计和接口设计查询注入 `WHERE system_id = ?`，标准数据项和码值表配置忽略

### API 设计

- **RESTful JSON API**，统一前缀 `/api/`
- Action 类操作（审核通过/驳回/导出等）允许动词结尾路径，如 `POST /api/tables/{id}/approve`
- **统一响应体**：`Result<T> { code, message, data }`，通过 `@RestControllerAdvice` 全局异常处理
- **Spring Validation (`@Valid` + JSR-303)** 做后端参数校验
- **Knife4j** 生成在线 API 文档（`/doc.html`）

### 认证与鉴权

- **Spring Security + JWT 无状态认证**
- 登录接口返回 JWT token，前端存 localStorage，请求通过 `Authorization: Bearer` 头传递
- `@PreAuthorize` 注解做方法级角色权限控制
- 密码 BCrypt 加密存储
- 支持一人多角色，登录后可在 header 下拉切换

### 前端页面布局约定

- **表编辑**：新 tab 全页面（非弹窗），铺满内容区，点击表行或新建表导航至 `tableEdit` 页，顶部"返回列表"按钮
- **字段选择**：左右分栏同层操作
  - 左侧 38%：字段来源面板，顶部 Tab 切换「标准数据项」/「存量表」
  - 右侧自适应：当前字段列表，弹性列宽
  - 面板高度 `calc(100vh - 430px)` 自适应窗口
- **流程确认**：所有涉及状态流转的操作（提交审核、审核通过、审核驳回、清空字段、删除字段）均需弹窗确认
- **侧栏权限**：无权限的菜单项直接隐藏（不显示 disabled 状态）

### 码值管理

- 标准数据项页面顶部 `数据项` / `码值` Tab 切换
- 码值 Tab：搜索（域名称/代码取值/代码中文名称） + 导入按钮
- 导入策略同数据项（全量覆盖，域编号+代码取值组合唯一）

### 表字段详细属性

- 从数据项添加字段时自动带出：英文名、中文名、数据格式（不可修改）
- 用户可配置：是否主键、是否可空、缺省值、自定义备注
- 支持 ↑↓ 按钮同层调整字段顺序
- 点击 👁 图标弹出该字段关联的码值列表（从数据项的域编号关联）
- 右侧字段列表有完整表头：`#` `英文名` `中文名` `格式` `PK` `空` `默认值` `备注` `域` `操作`

### 版本管理策略（MVP 简化）

- **主表 + 版本快照表** 分离
  - 主表（`tbl_design`）始终存当前生效版本
  - 审核通过时将当前版本 JSON 序列化写入快照表，自动递增版本号
  - MVP 不做版本 diff 和回滚，仅记录版本快照

### DDL 生成

- **模板引擎拼接**（StringBuilder 逐行拼接）
  - MySQL：反引号 + `COMMENT` 内联注释
  - Oracle：`COMMENT ON TABLE/COLUMN` 独立语句
  - 字段类型从标准数据项的 `mysql_format` / `oracle_format` 直接取值

### 审核流程状态机

- **枚举状态机**：`DRAFT` → `PENDING` → `PUBLISHED` / `REJECTED` → `DRAFT`（重新编辑）
- Service 层在每个状态变更操作前校验当前状态是否允许该操作

### Excel 处理

- **EasyExcel** 处理所有 Excel 导入导出
  - 数据项导入：流式逐行解析（SAX），支持百万级数据
  - 码值导入：同上
  - 导入策略：**同步上传 + `@Async` 异步解析**。上传后立即返回"已接收"，后台解析完成后更新状态
  - 表导出：EasyExcel 模板填充（`{fieldName}` 占位符）

### 数据项搜索

- **纯 MySQL 查询**，不做额外缓存
  - 数据项编号建唯一索引
  - 信息大类/小类建普通索引
  - 名称模糊搜索用 `LIKE '%keyword%'`

### 跨域 CORS

- **Spring Boot 全局 CORS 配置**（`WebMvcConfigurer.addCorsMappings`）
- 开发环境允许 `localhost` 跨域，生产环境前后端同源（前端 `dist/` 打包进 JAR 的 `static/` 目录）

### 前端架构

- **Vue 2 + Element UI**，**Vue Router History 模式**
- **Vuex** 管理全局状态（用户信息、token、所属系统、当前角色）
- **Axios** 封装 HTTP 请求（拦截器注入 JWT、统一错误处理、401 跳转登录）
- **Element UI Form Rules** 做前端表单校验
- 部署：`npm run build` 产出 `dist/`，Maven `maven-resources-plugin` 在打包阶段复制到 `target/classes/static/`

### 部署

- **单一 JAR 包部署**，`java -jar`
- 前端静态文件内嵌于 `static/` 目录
- 无外部中间件依赖（无 Redis、无 Nginx、无外部 API）

---

## Testing Decisions

### 测试数据库

- 使用 **MySQL** 作为测试数据库（不使用 H2 内存数据库），确保 DDL 生成、SQL 方言等行为与生产环境一致

### 测试层级

| 层级 | 范围 | 方式 |
|------|------|------|
| Service 层集成测试 | 核心业务逻辑 | Spring Boot Test + MySQL，注入 Service 测试状态机流转、DDL 生成、版本快照、Excel 解析、权限过滤等 |
| Repository 层测试 | 复杂 SQL | MyBatis-Plus Test + MySQL，测试多表关联、递归查询报文树等 |
| Controller 层 | 可选 | Mock MVC 测试 API 契约（如时间允许） |
| 前端 | 暂不写自动化测试 | 先快速出 MVP |

### 测试原则

- 测试外部行为，不测试实现细节
- 每个 Service 的公开方法至少覆盖正常路径和关键异常路径
- 状态机测试覆盖所有合法流转和非法流转被拒绝的场景

---

## Out of Scope (MVP)

- **接口设计模块**（整体推迟到 V2）
- 外键约束（需求明确禁止使用）
- Redis 缓存（纯 MySQL 查询，用户可接受 >3s 响应）
- 外部 API 集成（无第三方依赖）
- 表的批量导入（需求标注为 P1）
- 批量审核（需求标注为 P1）
- 审核通知（需求标注为 P1）
- 版本 Diff 与版本回滚（MVP 仅记录版本快照）
- 操作日志（MVP 延后）
- 并发编辑乐观锁（MVP 简化）
- 索引配置（P1 延后）
- 前端自动化测试（先出 MVP）
- SSO / OAuth2 / LDAP 集成（自建账号体系）
- 国际化 / 多语言
- 移动端适配

---

## Further Notes

- 标准数据项导入为全量覆盖策略：模板中存在且平台不存在→新增，模板中存在且平台已存在→更新，模板中不存在但平台已存在→标记为"已停用"
- 码值导入为全量覆盖策略：域编号+代码取值组合唯一
- 版本号格式 `V[主版本].[次版本]`，审核通过时自动递增
- 原型验证结论：表设计采用全页面（新 tab）+ 左右分栏同层选字段模式，替换原弹窗方案；角色从 4 个精简为 3 个（合并管理员与架构师）
- 原型文件：`prototype/mvp.html`
