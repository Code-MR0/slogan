# PUT /api/apis/{id}

## 概述

更新接口基本信息。

## 请求

```
PUT /api/apis/{id}
Content-Type: application/json
```

```json
{
  "serviceCnName": "客户查询交易V2",
  "serviceEnName": "CustomerQueryV2",
  "serviceVersion": "V1.1",
  "componentCode": "F5001_NC_ST",
  "systemId": "DCTUP",
  "serviceCategory": "组件服务",
  "protocol": "HTTP",
  "priority": 2,
  "flowControl": 200,
  "reversible": "N",
  "available": "Y",
  "description": "更新后的描述",
  "updatedTime": "2026-08-01 15:30:00"
}
```

`updatedTime` 用于乐观锁校验，不匹配返回 409。

## 响应

**200：** 返回更新后的 ApiDesign 对象。

**409：** 并发编辑冲突。
