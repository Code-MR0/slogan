package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.entity.StdCodeValue;

import java.util.List;
import java.util.Map;

public interface StdCodeValueService extends IService<StdCodeValue> {

    /** 搜索码值 */
    List<StdCodeValue> search(String domainName, String codeValue, String codeName);

    /** 根据域编号获取码值 */
    List<StdCodeValue> getByDomainCode(String domainCode);

    /** Excel 导入（全量覆盖），返回 {added, updated, errors} */
    Map<String, Object> importFromExcel(java.io.InputStream inputStream);
}
