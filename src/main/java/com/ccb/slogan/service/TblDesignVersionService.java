package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.entity.TblDesignVersion;

import java.util.List;

public interface TblDesignVersionService extends IService<TblDesignVersion> {

    /** 创建版本快照 */
    TblDesignVersion createSnapshot(Long designId);

    /** 获取某设计的所有版本 */
    List<TblDesignVersion> listByDesignId(Long designId);
}
