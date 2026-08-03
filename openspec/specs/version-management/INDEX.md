# 版本管理

- **概述**：管理表设计和接口设计的历史版本。支持版本快照、版本列表、版本详情、版本 Diff（左右分栏对比）、版本回滚。
- **涉及代码**：
  - `TblDesignVersionController.java`, `TblDesignVersionService.java`
  - `ApiDesignService.java`（版本相关方法）
  - `VersionDiffService.java`（或 TblDesignVersionServiceImpl 中的 diff 逻辑）
  - 实体: `TblDesignVersion`, `ApiDesignVersion`
- **关联模块**：[table-design](../table-design/), [api-design](../api-design/), [review](../review/)
