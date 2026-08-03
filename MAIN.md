# slogan — 在线数据库与接口设计平台

口号生成与管理平台，支持接口设计、表设计、版本管理等模块。

## 开发规范

所有开发流程、技能和规则统一在 `.claude/` 目录下定义。
请始终从项目根目录的 `CLAUDE.md` 和 `AGENTS.md` 开始。

## 核心目录

| 目录 | 用途 |
|------|------|
| `code/backend/` | Spring Boot 后端 (Java/Maven) |
| `code/frontend/` | Vue 前端 |
| `.claude/` | AI 工作流核心：规则、技能、命令、记忆、钩子 |
| `openspec/` | 规范驱动框架：增量 specs + 变更提案 + 归档 |
| `wiki/` | 项目知识库：架构规格、DDL、Agent 配置 |
| `agent/` | AI 代理角色定义 |
| `requirement/` | 需求文档、规范 |
| `reference/` | 参考实现、测试素材 |
| `mcp/` | 外部工具（MCP）配置 |

## 技术栈

| 层 | 技术 |
|----|------|
| 后端 | Spring Boot 2.7 + MyBatis-Plus + MySQL |
| 前端 | Vue 2 + Vue Router + Element UI + Axios |
| AI 工具 | superpowers + gstack + OpenSpec (openspec-cn) |
