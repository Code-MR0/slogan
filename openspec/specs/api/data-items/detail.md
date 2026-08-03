# GET /api/data-items/{id}

## 概述

获取标准数据项详情。

## 请求

```
GET /api/data-items/{id}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "id": 1,
    "itemCode": "102024",
    "cnName": "客户编号",
    "enShortName": "Cst_ID",
    "enName": "Customer Identifier",
    "majorClass": "源生数据",
    "minorClass": "客户",
    "dataCategory": "编码类",
    "dataFormat": "18|n",
    "oracleFormat": "CHAR(18)",
    "mysqlFormat": "CHAR(18)",
    "xmlDataType": "C",
    "xmlDataLength": 18,
    "businessPurpose": "唯一标识客户",
    "businessDefinition": "用于唯一标识客户的编号",
    "validDomainValue": "[0, 9999999999]",
    "domainCode": "13451",
    "domainCnName": "客户编号",
    "status": "Y",
    "createdTime": "2026-05-01 18:06:00",
    "updatedTime": "2026-06-01 10:00:00"
  }
}
```
