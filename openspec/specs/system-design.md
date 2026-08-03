# 系统设计总规格

跨模块的全局架构决策。每个模块的详细规格见对应 `specs/<module>/` 目录。

## 架构选型

- **单体应用**：Spring Boot 2.7 + Vue 2，单一 JAR 部署，前端 dist/ 内嵌 static/
- **单模块 Maven 项目**：按技术层分包 `controller / service / mapper / entity / dto / config`
- **无外部中间件**：无 Redis、无 Nginx、无外部 API 依赖

## 状态机

所有设计实体（表设计、接口设计）使用相同的枚举状态机：

```
DRAFT ──提交审核──→ PENDING ──审核通过──→ PUBLISHED
  ↑                    │
  └─── 审核驳回 ────────┘
```

- DRAFT 可编辑、可删除、可导出
- PENDING 只读，审核员可见
- PUBLISHED 只读，生成版本快照
- REJECTED 可重新编辑，回到 DRAFT

## 多租户数据隔离

- **机制**：MyBatis-Plus TenantLineHandler，自动为查询注入 `WHERE system_id = ?`
- **隔离范围**：tbl_design、api_design
- **全局可见**：std_data_item、std_code_value（所有用户可浏览）
- **用户归属**：每个用户绑定一个或多个 system_id，通过当前角色上下文获取

## 版本策略

- **主表 + 快照表分离**：主表存当前版本，审核通过时 JSON 序列化写入快照表
- **版本号格式**：`V[主版本].[次版本]`，审核通过时主版本自动递增
- **版本 Diff**：后端返回两个版本快照，前端递归对比 + 分栏渲染（绿增/红删/黄改）
- **版本回滚**：读取历史快照覆盖当前数据，生成新版本号

## DDL 生成

- **方式**：StringBuilder 模板拼接
- **MySQL**：反引号 + COMMENT 内联注释 + `ENGINE=InnoDB DEFAULT CHARSET=utf8mb4`
- **Oracle**：COMMENT ON TABLE/COLUMN 独立语句
- **字段类型来源**：从标准数据项的 `mysql_format` / `oracle_format` 直接取值
- **包含内容**：表注释、字段注释、主键约束、索引、不含外键

## Excel 处理

- **导入**：EasyExcel 流式逐行解析（SAX），全量覆盖策略
- **导出**：Apache POI 自定义构建（表导出 2 Sheets，接口导出 1 Sheet）
- **异步导入**：同步上传 + `@Async` 后台解析

## 认证与鉴权

- **认证**：Spring Security + JWT 无状态认证，BCrypt 密码加密
- **鉴权**：`@PreAuthorize` 方法级角色权限控制
- **前端**：Axios 拦截器注入 `Authorization: Bearer` 头，Vuex 管理 token 和角色
- **多角色切换**：一人多角色，header 下拉菜单切换，切换后刷新侧栏菜单和权限
- **角色定义**：
  - `admin`：数据项/码值导入 + 用户管理
  - `developer`：表设计 + 接口设计 + 提交审核 + 导出
  - `reviewer`：审核通过/驳回

## API 规范

- **前缀**：`/api/`
- **风格**：RESTful JSON API，Action 类操作允许动词结尾路径
- **统一响应体**：`Result<T> { code: Integer, message: String, data: T }`
- **参数校验**：Spring Validation (`@Valid` + JSR-303)
- **API 文档**：Knife4j (`/doc.html`)

## 测试策略

- **测试数据库**：MySQL（不使用 H2），确保 DDL 方言一致
- **Service 层集成测试**：Spring Boot Test + MySQL，覆盖状态机流转、DDL 生成、版本快照、权限过滤
- **前端**：暂无自动化测试，通过浏览器验证
