# POST /api/code-values/import

## 概述

Excel 导入码值。全量覆盖策略。仅 admin 角色可操作。

## 请求

```
POST /api/code-values/import
Content-Type: multipart/form-data

file: code_values.xlsx
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| file | MultipartFile | ✓ | Excel 文件（.xlsx） |

## 响应

```json
{
  "code": 200,
  "data": {
    "total": 5000,
    "added": 4500,
    "updated": 500,
    "failed": 0
  }
}
```

唯一键：域编号 + 代码取值组合。

**403：** 非 admin 角色
