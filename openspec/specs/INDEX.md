# OpenSpec 模块索引

在线数据库与接口设计平台 slogan 的当前系统规格。按模块组织，每个模块有独立的 INDEX.md。

## 全局总览

| 模块 | 路径 | 概述 |
|------|------|------|
| 标准数据项管理 | [data-item/](data-item/) | 标准数据项导入、分类树浏览、搜索、详情；码值管理 |
| 数据库表设计 | [table-design/](table-design/) | 表设计 CRUD、字段管理、DDL 生成（MySQL/Oracle）、Excel 导出 |
| 接口设计 | [api-design/](api-design/) | 接口设计 CRUD、报文树（请求/响应）、从标准数据项选字段、引用表字段、Excel 导出 |
| 审核发布 | [review/](review/) | 提交审核、通过/驳回、批量审核、状态机流转 |
| 用户认证与权限 | [user-auth/](user-auth/) | 登录认证、RBAC 三角色、多租户数据隔离、角色切换 |
| 版本管理 | [version-management/](version-management/) | 版本快照、版本列表、版本 Diff、版本回滚 |

## 跨模块设计

详见 [system-design.md](system-design.md) — 记录跨模块的全局决策：

- 架构选型（单体 JAR、按技术层分包）
- 状态机（DRAFT → PENDING → PUBLISHED/REJECTED）
- 多租户隔离（MyBatis-Plus TenantLineHandler）
- 版本策略（主表 + 快照表，JSON 全量序列化）
- DDL 生成（模板引擎拼接，MySQL/Oracle 双方言）
- Excel 处理（EasyExcel 导入 + Apache POI 导出）
- 认证鉴权（Spring Security + JWT）

## 完整需求文档

原始需求不在此目录，位于 `requirement/` 和 `wiki/architecture/`：

- `requirement/需求.md` — 软件需求规格说明书 (PRD/SRS V1.0)
- `requirement/导入导出规范.md` — 导入导出格式规范
- `wiki/architecture/architecture-spec.md` — 架构设计 Spec V1.1
