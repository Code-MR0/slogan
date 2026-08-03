# GET /api/apis/{id}/export

## 概述

导出接口设计为 Excel 文件。直接返回文件流。草稿状态也可导出。

## 请求

```
GET /api/apis/{id}/export
```

## 响应

```
Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet
Content-Disposition: attachment; filename*=UTF-8''A0042U016_导出.xlsx
```

文件包含 1 个 Sheet（联机服务接口）：

- **基本信息区域**：服务码、服务名称、服务版本、所属组件、服务类别、通讯协议、优先级、流量控制、是否可冲正、可用状态、描述
- **请求报文区域**：栏位项目名称、中文名称、数据项编号、字段类型、报文数据类型、长度、是否必须
- **响应报文区域**：格式同上，区域间用分隔行隔开

数组字段前缀 `[LIST]`，对象字段前缀 `[OBJ]`。

使用 Apache POI 自定义构建。

**404：** 接口设计不存在
