# 数据库表设计

- **概述**：在线创建、编辑、审核和发布数据库表设计。支持搜索标准数据项添加字段、配置主键和索引、预览 DDL（MySQL/Oracle）、导出 Excel。左右分栏全页面编辑模式。
- **涉及代码**：
  - `TblDesignController.java`, `TblDesignService.java`
  - `TblFieldController.java`, `TblFieldService.java`
  - `TblIndexController.java`, `TblIndexService.java`
  - 实体: `TblDesign`, `TblField`, `TblIndex`
- **子模块**：[DDL 生成](ddl-generation/)
- **关联模块**：[data-item](../data-item/), [review](../review/), [version-management](../version-management/)
