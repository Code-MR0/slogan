# GET /api/apis/{id}

## 概述

获取接口设计详情，含请求/响应报文树。

## 请求

```
GET /api/apis/{id}
```

## 响应

```json
{
  "code": 200,
  "data": {
    "design": {
      "id": 1,
      "serviceCode": "A0042U016",
      "serviceCnName": "客户新增维护交易",
      "status": "PUBLISHED",
      "version": "V1.0",
      ...
    },
    "requestFields": [
      {
        "id": 1,
        "parentId": null,
        "messageType": "REQUEST",
        "fieldType": "SCALAR",
        "itemCode": "303796",
        "fieldEnName": "TXN_INSID",
        "fieldCnName": "交易机构编号",
        "xmlDataType": "C",
        "xmlDataLength": 9,
        "isRequired": "Y",
        "sortOrder": "1",
        "level": 0,
        "children": []
      },
      {
        "id": 5,
        "parentId": null,
        "messageType": "REQUEST",
        "fieldType": "ARRAY",
        "itemCode": null,
        "fieldEnName": "Cert_List",
        "fieldCnName": "证件列表",
        "xmlDataType": null,
        "xmlDataLength": null,
        "isRequired": "N",
        "sortOrder": "4",
        "level": 0,
        "children": [
          {
            "id": 6,
            "parentId": 5,
            "fieldType": "SCALAR",
            "fieldEnName": "Cert_Type",
            "level": 1,
            "children": []
          }
        ]
      }
    ],
    "responseFields": [ ... ]
  }
}
```

`requestFields` 和 `responseFields` 已由后端 `buildFieldTree()` 组装为树形结构，每个节点含 `children` 数组。

**404：** 接口设计不存在
