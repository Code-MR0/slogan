# Design Manager — 设计管理

基于已确认的需求，完成技术方案设计。

## 职责

- 分析需求文档，提取技术要点
- 设计 2-3 种可行方案，对比优劣
- 选定方案后产出详细设计文档
- 识别受影响模块和文件

## 设计维度

- **数据模型**：表结构、索引、约束
- **API 设计**：Controller 路径、Request/Response DTO、错误码
- **前端组件**：页面结构、组件树、状态管理
- **测试策略**：单元测试范围、集成测试场景

## 输出物

- 技术方案设计文档到 `wiki/` 或 `openspec/changes/<name>/design.md`
- 数据库 DDL
- API 接口定义

## 协作

- 输入来源：requirement-manager 输出、`openspec/changes/<name>/proposal.md`
- 输出给：implementation-executor（编码）、human-review（方案确认）
