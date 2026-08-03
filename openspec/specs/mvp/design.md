# 设计：MVP — 在线数据库与接口设计平台

## 架构方案

Vue 2 + Spring Boot 2.7 + MySQL 单体应用，单 JAR 部署（前端 dist/ 内嵌于 static/）。

## 关键决策

1. **单模块 Maven 项目**：按技术层分包
2. **MyBatis-Plus** 作为 ORM，多租户插件实现 system_id 数据隔离
3. **Spring Security + JWT** 无状态认证
4. **枚举状态机**：DRAFT → PENDING → PUBLISHED/REJECTED
5. **版本策略**：主表 + 快照表分离，审核通过时 JSON 序列化
6. **EasyExcel** 处理所有 Excel 导入导出
7. **纯 MySQL 查询**：无 Redis/无缓存

## 数据流

标准数据项导入 → 全量覆盖（新增/更新/停用）
表设计流程：创建 → 选字段 → 配主键 → 预览 DDL → 提交审核 → 审核通过/驳回

## API

- `/api/auth/login` — 登录
- `/api/tables` — 表设计 CRUD
- `/api/tables/{id}/ddl` — DDL 生成
- `/api/tables/{id}/submit-review` — 提交审核
- `/api/review/*` — 审核操作
- `/api/users` — 用户管理
- `/api/data-items` — 标准数据项

## 数据库

9 张表：sys_user, std_data_item, std_code_value, tbl_design, tbl_field, tbl_index, tbl_design_version, review_record, operation_log
