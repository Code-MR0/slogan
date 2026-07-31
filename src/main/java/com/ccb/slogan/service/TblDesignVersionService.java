package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.entity.TblDesignVersion;

import java.util.List;
import java.util.Map;

public interface TblDesignVersionService extends IService<TblDesignVersion> {

    /** 创建版本快照 */
    TblDesignVersion createSnapshot(Long designId);

    /** 获取某设计的所有版本 */
    List<TblDesignVersion> listByDesignId(Long designId);

    /** 对比两个版本差异 */
    Map<String, Object> diffVersions(Long versionId1, Long versionId2);

    /** 回滚到指定历史版本 */
    TblDesignVersion rollbackToVersion(Long designId, Long versionId);
}
