# GET /api/code-values/search

## 概述

搜索码值。支持域名称、代码取值、代码中文名模糊搜索。

## 请求

```
GET /api/code-values/search?domainName=客户&codeValue=013&codeName=自助
```

| 参数 | 类型 | 说明 |
|------|------|------|
| domainName | String | 域名称模糊搜索 |
| codeValue | String | 代码取值模糊搜索 |
| codeName | String | 代码中文名称模糊搜索 |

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
