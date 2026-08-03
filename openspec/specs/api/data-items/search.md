# GET /api/data-items/search

## 概述

搜索标准数据项。支持名称模糊、编号精确、分类筛选。全部可选，无参数时返回全部。

## 请求

```
GET /api/data-items/search?keyword=客户&itemCode=102024&majorClass=源生数据&minorClass=客户
```

| 参数 | 类型 | 说明 |
|------|------|------|
| keyword | String | 中文名/英文名模糊搜索 |
| itemCode | String | 编号精确查找 |
| majorClass | String | 信息大类筛选 |
| minorClass | String | 信息小类筛选 |

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "id": 1,
      "itemCode": "102024",
      "cnName": "客户编号",
      "enShortName": "Cst_ID",
      "majorClass": "源生数据",
      "minorClass": "客户",
      "oracleFormat": "CHAR(18)",
      "mysqlFormat": "CHAR(18)",
      "xmlDataType": "C",
      "xmlDataLength": 18,
      "status": "Y",
      ...
    }
  ]
}
```

数据项完整字段见 `requirement/需求.md` §5.1.1 数据字典。
