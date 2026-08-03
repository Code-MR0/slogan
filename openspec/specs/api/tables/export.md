# GET /api/tables/{id}/export

## 概述

导出表设计为 Excel 文件。直接返回文件流。

## 请求

```
GET /api/tables/{id}/export
```

## 响应

```
Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet
Content-Disposition: attachment; filename*=UTF-8''TB_PCI1010_导出.xlsx
```

文件包含 2 个 Sheet：
- **库结构**：21 列，表基本信息（管理批次、子系统、库表编号、模式名、表名等）
- **表结构**：28 列，字段详情（数据项编号、字段英文名、中文名、数据格式、PK、可空、安全分级等）

**404：** 表设计不存在

> 草稿状态也可导出。
