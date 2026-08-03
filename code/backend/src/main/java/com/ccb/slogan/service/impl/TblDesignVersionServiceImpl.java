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
import java.util.*;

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

    @Override
    public Map<String, Object> diffVersions(Long versionId1, Long versionId2) {
        TblDesignVersion v1 = baseMapper.selectById(versionId1);
        TblDesignVersion v2 = baseMapper.selectById(versionId2);
        if (v1 == null || v2 == null) throw new BusinessException("版本不存在");

        Map<String, Object> diff = new LinkedHashMap<>();
        diff.put("version1", v1.getVersion());
        diff.put("version2", v2.getVersion());
        diff.put("version1Time", v1.getCreatedTime());
        diff.put("version2Time", v2.getCreatedTime());

        try {
            Map<String, Object> snap1 = objectMapper.readValue(v1.getSnapshotJson(), Map.class);
            Map<String, Object> snap2 = objectMapper.readValue(v2.getSnapshotJson(), Map.class);

            List<Map<String, Object>> fields1 = (List<Map<String, Object>>) snap1.get("fields");
            List<Map<String, Object>> fields2 = (List<Map<String, Object>>) snap2.get("fields");

            Map<String, Map<String, Object>> fields1Map = new LinkedHashMap<>();
            if (fields1 != null) {
                for (Map<String, Object> f : fields1) {
                    fields1Map.put(String.valueOf(f.get("fieldEnName")), f);
                }
            }
            Map<String, Map<String, Object>> fields2Map = new LinkedHashMap<>();
            if (fields2 != null) {
                for (Map<String, Object> f : fields2) {
                    fields2Map.put(String.valueOf(f.get("fieldEnName")), f);
                }
            }

            List<Map<String, Object>> added = new ArrayList<>();
            List<Map<String, Object>> removed = new ArrayList<>();
            List<Map<String, Object>> modified = new ArrayList<>();

            for (String key : fields2Map.keySet()) {
                if (!fields1Map.containsKey(key)) added.add(fields2Map.get(key));
            }
            for (String key : fields1Map.keySet()) {
                if (!fields2Map.containsKey(key)) removed.add(fields1Map.get(key));
            }
            for (String key : fields1Map.keySet()) {
                if (fields2Map.containsKey(key)) {
                    Map<String, Object> f1 = fields1Map.get(key);
                    Map<String, Object> f2 = fields2Map.get(key);
                    if (!f1.equals(f2)) {
                        Map<String, Object> change = new LinkedHashMap<>();
                        change.put("fieldEnName", key);
                        change.put("before", f1);
                        change.put("after", f2);
                        modified.add(change);
                    }
                }
            }

            diff.put("added", added);
            diff.put("removed", removed);
            diff.put("modified", modified);
        } catch (Exception e) {
            diff.put("error", "Diff失败: " + e.getMessage());
        }
        return diff;
    }

    @Override
    @Transactional
    public TblDesignVersion rollbackToVersion(Long designId, Long versionId) {
        TblDesign design = tblDesignMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");

        TblDesignVersion targetVersion = baseMapper.selectById(versionId);
        if (targetVersion == null || !targetVersion.getTableDesignId().equals(designId)) {
            throw new BusinessException("版本不存在");
        }

        String newVersion = computeNextVersion(design.getVersion());

        try {
            Map<String, Object> snap = objectMapper.readValue(targetVersion.getSnapshotJson(), Map.class);
            Map<String, Object> snapDesign = (Map<String, Object>) snap.get("design");
            if (snapDesign != null) {
                design.setTableEnName((String) snapDesign.get("tableEnName"));
                design.setTableCnName((String) snapDesign.get("tableCnName"));
                design.setSchemaName((String) snapDesign.get("schemaName"));
                design.setDbType((String) snapDesign.get("dbType"));
                design.setTableComment((String) snapDesign.get("tableComment"));
            }
            design.setVersion(newVersion);
            design.setUpdatedTime(LocalDateTime.now());
            tblDesignMapper.updateById(design);

            tblFieldMapper.delete(
                    new LambdaQueryWrapper<TblField>().eq(TblField::getTableDesignId, designId));

            List<Map<String, Object>> snapFields = (List<Map<String, Object>>) snap.get("fields");
            if (snapFields != null) {
                for (Map<String, Object> f : snapFields) {
                    TblField field = new TblField();
                    field.setTableDesignId(designId);
                    field.setItemCode((String) f.get("itemCode"));
                    field.setFieldEnName((String) f.get("fieldEnName"));
                    field.setFieldCnName((String) f.get("fieldCnName"));
                    field.setDataFormat((String) f.get("dataFormat"));
                    field.setIsPrimaryKey((String) f.get("isPrimaryKey"));
                    field.setIsNullable((String) f.get("isNullable"));
                    field.setDefaultValue((String) f.get("defaultValue"));
                    field.setRemark((String) f.get("remark"));
                    field.setSecurityLevel((String) f.get("securityLevel"));
                    if (f.get("sortOrder") instanceof Integer) {
                        field.setSortOrder((Integer) f.get("sortOrder"));
                    }
                    tblFieldMapper.insert(field);
                }
            }

            TblDesignVersion snapshot = new TblDesignVersion();
            snapshot.setTableDesignId(designId);
            snapshot.setVersion(newVersion);
            snapshot.setSnapshotJson(targetVersion.getSnapshotJson());
            snapshot.setCreatedTime(LocalDateTime.now());
            baseMapper.insert(snapshot);

            log.info("回滚表 {} 到版本 {}，生成新版本 {}", design.getTableCode(), targetVersion.getVersion(), newVersion);
            return snapshot;
        } catch (Exception e) {
            throw new BusinessException("回滚失败: " + e.getMessage());
        }
    }

    private String computeNextVersion(String currentVersion) {
        if (currentVersion != null && currentVersion.startsWith("V")) {
            try {
                int major = Integer.parseInt(currentVersion.substring(1, currentVersion.indexOf('.')));
                return "V" + (major + 1) + ".0";
            } catch (Exception ignored) {}
        }
        return "V1.0";
    }
}
