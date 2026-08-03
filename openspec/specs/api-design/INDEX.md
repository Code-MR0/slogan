# 接口设计

- **概述**：在线创建、编辑、审核和发布接口设计。支持请求/响应报文树形设计、从标准数据项选字段、引用已发布表字段、树形字段操作（添加子字段/上移/下移/升级/降级）、Excel 导出。
- **涉及代码**：
  - `ApiDesignController.java`, `ApiDesignService.java`
  - 实体: `ApiDesign`, `ApiMessageField`
- **子模块**：[报文树](message-tree/)
- **关联模块**：[data-item](../data-item/), [table-design](../table-design/), [review](../review/), [version-management](../version-management/)
