# GET /api/apis/{id}/fields

## 概述

获取报文树。返回扁平列表和树形结构。

## 请求

```
GET /api/apis/{id}/fields?messageType=REQUEST
```

| 参数 | 类型 | 默认 | 说明 |
|------|------|------|------|
| messageType | String | REQUEST | REQUEST / RESPONSE |

## 响应

```json
{
  "code": 200,
  "data": {
    "flat": [
      { "id": 1, "parentId": null, "fieldType": "SCALAR", "sortOrder": "1", "level": 0, ... },
      { "id": 5, "parentId": null, "fieldType": "ARRAY", "sortOrder": "4", "level": 0, ... },
      { "id": 6, "parentId": 5, "fieldType": "SCALAR", "sortOrder": "4.1", "level": 1, ... }
    ],
    "tree": [
      { "id": 1, "children": [], ... },
      { "id": 5, "children": [{ "id": 6, "children": [], ... }], ... }
    ]
  }
}
```
