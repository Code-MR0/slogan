package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.entity.StdDataItem;

import java.util.List;
import java.util.Map;

public interface StdDataItemService extends IService<StdDataItem> {

    /** 获取分类树 */
    List<Map<String, Object>> getCategoryTree();

    /** 搜索数据项 */
    List<StdDataItem> search(String keyword, String itemCode, String majorClass, String minorClass);

    /** 按分类获取数据项 */
    List<StdDataItem> getByCategory(String majorClass, String minorClass);

    /** Excel 导入（全量覆盖），返回 {added, updated, deactivated, errors} */
    Map<String, Object> importFromExcel(java.io.InputStream inputStream);
}
