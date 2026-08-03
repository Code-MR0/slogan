package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.entity.ReviewRecord;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.mapper.ReviewRecordMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblFieldMapper;
import com.ccb.slogan.service.ReviewRecordService;
import com.ccb.slogan.service.TblDesignVersionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReviewRecordServiceImpl extends ServiceImpl<ReviewRecordMapper, ReviewRecord> implements ReviewRecordService {

    private final TblDesignMapper tblDesignMapper;
    private final TblFieldMapper tblFieldMapper;
    private final TblDesignVersionService versionService;

    @Override
    @Transactional
    public ReviewRecord approve(Long designId, String comment) {
        TblDesign design = tblDesignMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");
        if (!"PENDING".equals(design.getStatus())) {
            throw new BusinessException("当前状态不可审核");
        }

        // 更新状态和版本
        design.setStatus("PUBLISHED");
        design.setVersion(incrementVersion(design.getVersion()));
        design.setUpdatedTime(LocalDateTime.now());
        tblDesignMapper.updateById(design);

        // 创建审核记录
        ReviewRecord record = new ReviewRecord();
        record.setTargetType("TABLE");
        record.setTargetId(designId);
        record.setReviewerId(UserContextHolder.getUserId());
        record.setReviewResult("PASS");
        record.setReviewComment(comment);
        record.setReviewedTime(LocalDateTime.now());
        baseMapper.insert(record);

        // 创建版本快照
        versionService.createSnapshot(designId);

        log.info("审核通过: 表 {} (版本 {})", design.getTableCode(), design.getVersion());
        return record;
    }

    @Override
    @Transactional
    public ReviewRecord reject(Long designId, String comment) {
        TblDesign design = tblDesignMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");
        if (!"PENDING".equals(design.getStatus())) {
            throw new BusinessException("当前状态不可审核");
        }
        if (comment == null || comment.trim().isEmpty()) {
            throw new BusinessException("驳回时必须填写审核意见");
        }

        design.setStatus("REJECTED");
        design.setUpdatedTime(LocalDateTime.now());
        tblDesignMapper.updateById(design);

        ReviewRecord record = new ReviewRecord();
        record.setTargetType("TABLE");
        record.setTargetId(designId);
        record.setReviewerId(UserContextHolder.getUserId());
        record.setReviewResult("REJECT");
        record.setReviewComment(comment);
        record.setReviewedTime(LocalDateTime.now());
        baseMapper.insert(record);

        log.info("审核驳回: 表 {}, 理由: {}", design.getTableCode(), comment);
        return record;
    }

    @Override
    public List<ReviewRecord> listPending() {
        // 获取当前所有PENDING状态的设计ID
        List<TblDesign> pendingDesigns = tblDesignMapper.selectList(
                new LambdaQueryWrapper<TblDesign>().eq(TblDesign::getStatus, "PENDING"));
        // 暂不关联审核记录查询，返回空
        return baseMapper.selectList(
                new LambdaQueryWrapper<ReviewRecord>()
                        .orderByDesc(ReviewRecord::getReviewedTime));
    }

    @Override
    public List<ReviewRecord> listByDesignId(Long designId) {
        return baseMapper.selectList(
                new LambdaQueryWrapper<ReviewRecord>()
                        .eq(ReviewRecord::getTargetId, designId)
                        .eq(ReviewRecord::getTargetType, "TABLE")
                        .orderByDesc(ReviewRecord::getReviewedTime));
    }

    private String incrementVersion(String currentVersion) {
        if (currentVersion == null || currentVersion.isEmpty()) {
            return "V1.0";
        }
        // 格式：V[主版本].[次版本]
        try {
            String num = currentVersion.substring(1); // 去掉 'V'
            String[] parts = num.split("\\.");
            int major = Integer.parseInt(parts[0]);
            return "V" + (major + 1) + ".0";
        } catch (Exception e) {
            return "V1.0";
        }
    }
}
