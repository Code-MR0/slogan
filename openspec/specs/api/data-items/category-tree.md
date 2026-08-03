# GET /api/data-items/category-tree

## 概述

获取标准数据项的分类树，按"信息大类 → 信息小类"两级组织。

## 请求

```
GET /api/data-items/category-tree
```

## 响应

```json
{
  "code": 200,
  "data": [
    {
      "label": "源生数据",
      "children": [
        { "label": "产品" },
        { "label": "客户" },
        { "label": "账户" }
      ]
    }
  ]
}
```

外层节点为信息大类，`children` 为信息小类。
