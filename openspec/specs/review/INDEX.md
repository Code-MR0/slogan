# 审核发布流程

- **概述**：对表设计和接口设计进行审核发布。支持单个审核和批量审核、审核意见记录、状态流转控制。
- **涉及代码**：
  - `ReviewRecordController.java`, `ReviewRecordService.java`
  - 实体: `ReviewRecord`
  - `TblDesignService.java`（提交审核/通过/驳回逻辑）
  - `ApiDesignService.java`（提交审核/通过/驳回逻辑）
- **关联模块**：[table-design](../table-design/), [api-design](../api-design/), [version-management](../version-management/)
