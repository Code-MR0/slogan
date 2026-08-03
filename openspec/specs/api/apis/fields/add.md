# POST /api/apis/{id}/fields

## 概述

批量添加报文字段。支持单值（关联标准数据项）、数组、对象三种类型。

## 请求

```
POST /api/apis/{id}/fields
Content-Type: application/json
```

```json
[
  {
    "messageType": "REQUEST",
    "parentId": null,
    "fieldType": "SCALAR",
    "itemCode": "303796",
    "isRequired": "Y",
    "sortOrder": 1
  },
  {
    "messageType": "REQUEST",
    "parentId": null,
    "fieldType": "ARRAY",
    "fieldEnName": "Cert_List",
    "fieldCnName": "证件列表",
    "isRequired": "N",
    "sortOrder": 2
  }
]
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| messageType | String | ✓ | REQUEST / RESPONSE |
| parentId | Long | | 父字段 ID（NULL = 顶级） |
| fieldType | String | ✓ | SCALAR / ARRAY / OBJECT |
| itemCode | String | 仅 SCALAR | 标准数据项编号 |
| fieldEnName | String | 仅 ARRAY/OBJECT | 字段英文名 |
| fieldCnName | String | 仅 ARRAY/OBJECT | 字段中文名 |
| isRequired | String | | Y/N |
| sortOrder | Integer | | 排序号 |
| sourceTableId | Long | | 引用表字段时的来源表 ID |

SCALAR 类型从 `itemCode` 自动带出字段属性。ARRAY/OBJECT 不关联数据项，需手动输入名称。

## 响应

```json
{
  "code": 200,
  "data": [ ... ]
}
```

返回新创建的字段列表。
