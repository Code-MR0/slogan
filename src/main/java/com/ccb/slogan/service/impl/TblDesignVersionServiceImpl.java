package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblDesignVersion;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblDesignVersionMapper;
import com.ccb.slogan.mapper.TblFieldMapper;
import com.ccb.slogan.service.TblDesignVersionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class TblDesignVersionServiceImpl extends ServiceImpl<TblDesignVersionMapper, TblDesignVersion> implements TblDesignVersionService {

    private final TblDesignMapper tblDesignMapper;
    private final TblFieldMapper tblFieldMapper;
    private final ObjectMapper objectMapper = new ObjectMapper()
            .registerModule(new JavaTimeModule());

    @Override
    @Transactional
    public TblDesignVersion createSnapshot(Long designId) {
        TblDesign design = tblDesignMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");

        List<TblField> fields = tblFieldMapper.selectList(
                new LambdaQueryWrapper<TblField>()
                        .eq(TblField::getTableDesignId, designId)
                        .orderByAsc(TblField::getSortOrder));

        try {
            Map<String, Object> snapshot = new LinkedHashMap<>();
            snapshot.put("design", design);
            snapshot.put("fields", fields);

            TblDesignVersion version = new TblDesignVersion();
            version.setTableDesignId(designId);
            version.setVersion(design.getVersion());
            version.setSnapshotJson(objectMapper.writeValueAsString(snapshot));
            version.setCreatedTime(LocalDateTime.now());

            baseMapper.insert(version);
            log.info("创建版本快照: 表 {} 版本 {}", design.getTableCode(), design.getVersion());
            return version;
        } catch (Exception e) {
            throw new BusinessException("创建版本快照失败: " + e.getMessage());
        }
    }

    @Override
    public List<TblDesignVersion> listByDesignId(Long designId) {
        return baseMapper.selectList(
                new LambdaQueryWrapper<TblDesignVersion>()
                        .eq(TblDesignVersion::getTableDesignId, designId)
                        .orderByDesc(TblDesignVersion::getCreatedTime));
    }
}
