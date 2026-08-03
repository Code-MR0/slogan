# PUT /api/apis/{id}/fields/{fieldId}

## 概述

更新报文字段的可配置属性。

## 请求

```
PUT /api/apis/{id}/fields/{fieldId}
Content-Type: application/json
```

```json
{
  "fieldEnName": "Cert_List_V2",
  "fieldCnName": "证件列表V2",
  "isRequired": "Y"
}
```

SCALAR 类型字段的 `fieldEnName`、`fieldCnName`、`xmlDataType`、`xmlDataLength` 由数据项决定，不可修改。ARRAY/OBJECT 可修改中文名和英文名。

## 响应

```json
{
  "code": 200,
  "data": { ... }
}
```
