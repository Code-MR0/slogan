# GET /api/review/pending

## 概述

获取待审核列表（PENDING 状态的设计）。当前实现仅返回表设计，接口设计的待审需通过 `/api/apis?status=PENDING` 查询。

## 请求

```
GET /api/review/pending
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "tableCode": "10275972",
      "tableEnName": "TB_PCI1010",
      "tableCnName": "客户基本信息",
      "dbType": "MYSQL",
      "status": "PENDING",
      "updatedTime": "2026-08-01 15:30:00"
    }
  ]
}
```

> **注意：** 当前 `ReviewRecordController` 仅查询 `tbl_design` 中 PENDING 状态的表。接口设计的待审列表需通过 `/api/apis?status=PENDING` 查询。批量审核、审核操作中 targetType 参数均为预留（Controller 未实现）。
