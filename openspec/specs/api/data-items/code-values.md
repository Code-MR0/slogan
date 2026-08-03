# GET /api/data-items/{id}/code-values

## 概述

获取数据项关联的码值列表。通过数据项的 `domainCode` 关联码值表。

## 请求

```
GET /api/data-items/{id}/code-values
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "domainId": "13451",
      "domainCnName": "客户编号",
      "codeValue": "013-01",
      "codeCnName": "ATM自助业务系统",
      "codeEnShort": "013-01",
      "codeEnTranslation": "ATM self-service business systems"
    }
  ]
}
```

若数据项无 `domainCode`，返回空数组。
