# GET /api/code-values/by-domain

## 概述

按域编号获取码值列表。

## 请求

```
GET /api/code-values/by-domain?domainCode=13451
```

| 参数 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| domainCode | String | ✓ | 域编号 |

## 响应

```json
{
  "code": 200,
  "data": [ ... ]
}
```

格式同码值搜索响应。
