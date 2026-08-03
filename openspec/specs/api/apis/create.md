# POST /api/apis

## 概述

创建接口设计。

## 请求

```
POST /api/apis
Content-Type: application/json
```

```json
{
  "serviceCode": "A0042U017",
  "serviceCnName": "客户查询交易",
  "serviceEnName": "CustomerQuery",
  "serviceVersion": "V1.0",
  "componentCode": "F5001_NC_ST",
  "systemId": "DCTUP",
  "serviceCategory": "组件服务",
  "protocol": "HTTP",
  "priority": 1,
  "flowControl": 100,
  "reversible": "N",
  "available": "Y",
  "description": "根据客户编号查询客户基本信息"
}
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| serviceCode | String | ✓ | 服务码，9 位，唯一 |
| serviceCnName | String | ✓ | 服务中文名称 |
| serviceEnName | String | | 服务英文名称 |
| serviceVersion | String | | 版本号 |
| componentCode | String | | 所属组件 |
| systemId | String | ✓ | 所属系统 |
| serviceCategory | String | | 组件服务 / 代理服务 |
| protocol | String | | HTTP / TUXEDO / TCP/IP 等 |
| priority | Integer | | 服务优先级 |
| flowControl | Integer | | 服务流量控制 |
| reversible | String | | 是否可冲正 Y/N |
| available | String | | 服务可用状态 Y/N |
| description | String | | 服务信息描述 |

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 2,
    "serviceCode": "A0042U017",
    "status": "DRAFT",
    "version": null,
    ...
  }
}
```

**400：** 服务码重复
