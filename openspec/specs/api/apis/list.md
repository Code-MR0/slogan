# GET /api/apis

## 概述

接口设计列表，支持关键字搜索和状态筛选。受多租户隔离。

## 请求

```
GET /api/apis?keyword=&status=
```

| 参数 | 类型 | 说明 |
|------|------|------|
| keyword | String | 服务名称模糊搜索 |
| status | String | DRAFT / PENDING / PUBLISHED / REJECTED |

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "serviceCode": "A0042U016",
      "serviceCnName": "客户新增维护交易",
      "serviceEnName": null,
      "serviceVersion": "V1.0",
      "componentCode": "F5001_NC_ST",
      "systemId": "DCTUP",
      "serviceCategory": "组件服务",
      "protocol": "HTTP",
      "priority": 1,
      "flowControl": 100,
      "reversible": "N",
      "available": "Y",
      "description": "客户新增维护交易（正常客户）",
      "status": "PUBLISHED",
      "version": "V1.0",
      "createdTime": "2026-08-01 10:00:00",
      "updatedTime": "2026-08-01 15:30:00"
    }
  ]
}
```
