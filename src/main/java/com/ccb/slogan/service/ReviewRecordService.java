package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.entity.ReviewRecord;

import java.util.List;

public interface ReviewRecordService extends IService<ReviewRecord> {

    /** 审核通过 */
    ReviewRecord approve(Long designId, String comment);

    /** 审核驳回 */
    ReviewRecord reject(Long designId, String comment);

    /** 获取待审核列表 */
    List<ReviewRecord> listPending();

    /** 获取某设计的审核记录 */
    List<ReviewRecord> listByDesignId(Long designId);
}
