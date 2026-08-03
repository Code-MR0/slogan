# POST /api/data-items/import

## 概述

Excel 导入标准数据项。全量覆盖策略。仅 admin 角色可操作。

## 请求

```
POST /api/data-items/import
Content-Type: multipart/form-data

file: data_items.xlsx
```

| 字段 | 类型 | 必填 | 说明 |
|------|------|:--:|------|
| file | MultipartFile | ✓ | Excel 文件（.xlsx），45 列 |

## 响应

```json
{
  "code": 200,
  "data": {
    "total": 10000,
    "added": 1234,
    "updated": 5678,
    "deactivated": 89,
    "failed": 3
  }
}
```

| 字段 | 说明 |
|------|------|
| total | 文件总行数 |
| added | 新增数量 |
| updated | 更新数量 |
| deactivated | 标记停用数量 |
| failed | 失败数量 |

**导入策略：**
- 文件中存在且平台不存在 → 新增
- 文件中存在且平台已存在 → 覆盖更新
- 文件中不存在但平台已存在 → 标记 status='N'（停用）

**400：** 文件为空或格式错误
**403：** 非 admin 角色
