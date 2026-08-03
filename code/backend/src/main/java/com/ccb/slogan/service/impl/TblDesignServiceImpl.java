package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.FieldRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.dto.TableDesignUpdateRequest;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblFieldMapper;
import com.ccb.slogan.service.TblDesignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TblDesignServiceImpl extends ServiceImpl<TblDesignMapper, TblDesign> implements TblDesignService {

    private final TblFieldMapper tblFieldMapper;
    private final StdDataItemMapper stdDataItemMapper;

    @Override
    @Transactional
    public TblDesign createDesign(TableDesignRequest request) {
        // 检查库表编号唯一性
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<TblDesign>().eq(TblDesign::getTableCode, request.getTableCode()));
        if (count > 0) {
            throw new BusinessException("库表编号已存在: " + request.getTableCode());
        }

        TblDesign design = new TblDesign();
        design.setTableCode(request.getTableCode());
        design.setSchemaName(request.getSchemaName());
        design.setTableEnName(request.getTableEnName());
        design.setTableCnName(request.getTableCnName());
        design.setSystemId(UserContextHolder.getSystemId());
        design.setDbType(request.getDbType());
        design.setTableComment(request.getTableComment());
        design.setStatus("DRAFT");
        design.setCreatorId(UserContextHolder.getUserId());
        design.setCreatedTime(LocalDateTime.now());
        design.setUpdatedTime(LocalDateTime.now());

        baseMapper.insert(design);

        // 添加初始字段
        if (request.getFields() != null && !request.getFields().isEmpty()) {
            addFields(design.getId(), request.getFields());
        }

        log.info("创建表设计: {} (ID={})", design.getTableCode(), design.getId());
        return design;
    }

    @Override
    @Transactional
    public TblDesign updateDesign(Long id, TableDesignUpdateRequest request) {
        TblDesign design = baseMapper.selectById(id);
        if (design == null) {
            throw new BusinessException("表设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑");
        }
        if (request.getSchemaName() != null) design.setSchemaName(request.getSchemaName());
        if (request.getTableEnName() != null) design.setTableEnName(request.getTableEnName());
        if (request.getTableCnName() != null) design.setTableCnName(request.getTableCnName());
        if (request.getDbType() != null) design.setDbType(request.getDbType());
        if (request.getTableComment() != null) design.setTableComment(request.getTableComment());
        // REJECTED 状态重新编辑后回到 DRAFT
        if ("REJECTED".equals(design.getStatus())) {
            design.setStatus("DRAFT");
        }
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);
        return design;
    }

    @Override
    public TblDesign getDesignWithFields(Long id) {
        TblDesign design = baseMapper.selectById(id);
        if (design == null) return null;
        return design;
    }

    @Override
    public List<TblDesign> listDesigns(String keyword, String status) {
        LambdaQueryWrapper<TblDesign> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(TblDesign::getTableCnName, keyword)
                    .or()
                    .like(TblDesign::getTableEnName, keyword)
                    .or()
                    .eq(TblDesign::getTableCode, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(TblDesign::getStatus, status);
        }
        wrapper.orderByDesc(TblDesign::getUpdatedTime);
        return baseMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public List<TblField> addFields(Long designId, List<FieldRequest> fields) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) {
            throw new BusinessException("表设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑字段");
        }

        // 当前最大排序号
        Integer maxSort = tblFieldMapper.selectMaxSortOrder(designId);
        if (maxSort == null) maxSort = 0;

        // 已有字段编号集合（去重）
        List<TblField> existingFields = getFields(designId);
        java.util.Set<String> existingCodes = existingFields.stream()
                .map(TblField::getItemCode)
                .collect(Collectors.toSet());

        List<TblField> added = new ArrayList<>();
        int sort = maxSort;

        for (FieldRequest fieldReq : fields) {
            // 去重：同一数据项不能在表中出现两次
            if (fieldReq.getItemCode() != null && existingCodes.contains(fieldReq.getItemCode())) {
                continue;
            }
            if (fieldReq.getItemCode() != null) {
                existingCodes.add(fieldReq.getItemCode());
            }

            TblField field = new TblField();
            field.setTableDesignId(designId);
            field.setItemCode(fieldReq.getItemCode());
            field.setFieldEnName(fieldReq.getFieldEnName());
            field.setFieldCnName(fieldReq.getFieldCnName());
            field.setDataFormat(fieldReq.getDataFormat());
            field.setIsPrimaryKey(fieldReq.getIsPrimaryKey() != null ? fieldReq.getIsPrimaryKey() : "N");
            field.setIsNullable(fieldReq.getIsNullable() != null ? fieldReq.getIsNullable() : "Y");
            field.setDefaultValue(fieldReq.getDefaultValue());
            field.setRemark(fieldReq.getRemark());
            field.setSecurityLevel(fieldReq.getSecurityLevel());
            field.setSortOrder(++sort);

            tblFieldMapper.insert(field);
            added.add(field);
        }

        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);

        return added;
    }

    @Override
    @Transactional
    public TblField updateField(Long designId, Long fieldId, FieldRequest request) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑字段");
        }

        TblField field = tblFieldMapper.selectById(fieldId);
        if (field == null || !field.getTableDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        if (request.getIsPrimaryKey() != null) field.setIsPrimaryKey(request.getIsPrimaryKey());
        if (request.getIsNullable() != null) field.setIsNullable(request.getIsNullable());
        if (request.getDefaultValue() != null) field.setDefaultValue(request.getDefaultValue());
        if (request.getRemark() != null) field.setRemark(request.getRemark());
        if (request.getSecurityLevel() != null) field.setSecurityLevel(request.getSecurityLevel());

        tblFieldMapper.updateById(field);
        return field;
    }

    @Override
    @Transactional
    public void deleteField(Long designId, Long fieldId) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑字段");
        }

        TblField field = tblFieldMapper.selectById(fieldId);
        if (field == null || !field.getTableDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        tblFieldMapper.deleteById(fieldId);
    }

    @Override
    @Transactional
    public void moveField(Long designId, Long fieldId, String direction) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");

        TblField field = tblFieldMapper.selectById(fieldId);
        if (field == null || !field.getTableDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        List<TblField> fields = getFields(designId);
        int idx = -1;
        for (int i = 0; i < fields.size(); i++) {
            if (fields.get(i).getId().equals(fieldId)) {
                idx = i;
                break;
            }
        }
        if (idx < 0) return;

        if ("up".equals(direction) && idx > 0) {
            // 交换 sortOrder
            TblField prev = fields.get(idx - 1);
            int tmp = field.getSortOrder();
            field.setSortOrder(prev.getSortOrder());
            prev.setSortOrder(tmp);
            tblFieldMapper.updateById(field);
            tblFieldMapper.updateById(prev);
        } else if ("down".equals(direction) && idx < fields.size() - 1) {
            TblField next = fields.get(idx + 1);
            int tmp = field.getSortOrder();
            field.setSortOrder(next.getSortOrder());
            next.setSortOrder(tmp);
            tblFieldMapper.updateById(field);
            tblFieldMapper.updateById(next);
        }
    }

    @Override
    public List<TblField> getFields(Long designId) {
        return tblFieldMapper.selectList(
                new LambdaQueryWrapper<TblField>()
                        .eq(TblField::getTableDesignId, designId)
                        .orderByAsc(TblField::getSortOrder));
    }

    @Override
    @Transactional
    public TblDesign submitForReview(Long designId) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) {
            throw new BusinessException("表设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可提交审核");
        }
        // 检查是否有字段
        Long fieldCount = tblFieldMapper.selectCount(
                new LambdaQueryWrapper<TblField>().eq(TblField::getTableDesignId, designId));
        if (fieldCount == 0) {
            throw new BusinessException("请至少添加一个字段后再提交审核");
        }

        design.setStatus("PENDING");
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);

        log.info("提交审核: 表 {} (ID={})", design.getTableCode(), designId);
        return design;
    }

    @Override
    public String generateDDL(Long designId, String dbType) {
        TblDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("表设计不存在");

        List<TblField> fields = getFields(designId);
        if ("ORACLE".equalsIgnoreCase(dbType)) {
            return buildOracleDDL(design, fields);
        } else {
            return buildMySQLDDL(design, fields);
        }
    }

    private String buildMySQLDDL(TblDesign design, List<TblField> fields) {
        StringBuilder sb = new StringBuilder();
        String tableName = design.getTableEnName() != null ? design.getTableEnName().toLowerCase() : "undefined";

        sb.append("CREATE TABLE `").append(tableName).append("` (\n");

        // 字段
        List<String> pkFields = new ArrayList<>();
        for (int i = 0; i < fields.size(); i++) {
            TblField f = fields.get(i);
            String colName = f.getFieldEnName() != null ? f.getFieldEnName().toLowerCase() : "col_" + i;
            String dataType = design.getDbType() != null && design.getDbType().equalsIgnoreCase("MYSQL")
                    ? f.getDataFormat() : getMysqlFormatFromField(f);

            sb.append("  `").append(colName).append("` ").append(dataType != null ? dataType : "VARCHAR(255)");
            if ("Y".equals(f.getIsNullable())) {
                sb.append(" DEFAULT NULL");
            } else {
                sb.append(" NOT NULL");
            }
            if (f.getDefaultValue() != null && !f.getDefaultValue().isEmpty()) {
                sb.append(" DEFAULT '").append(f.getDefaultValue()).append("'");
            }
            if (f.getFieldCnName() != null) {
                sb.append(" COMMENT '").append(f.getFieldCnName()).append("'");
            }
            if (i < fields.size() - 1 || !pkFields.isEmpty()) {
                sb.append(",");
            }
            sb.append("\n");

            if ("Y".equals(f.getIsPrimaryKey())) {
                pkFields.add("`" + colName + "`");
            }
        }

        // 主键
        if (!pkFields.isEmpty()) {
            sb.append("  PRIMARY KEY (").append(String.join(", ", pkFields)).append(")\n");
        }

        sb.append(") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        if (design.getTableComment() != null && !design.getTableComment().isEmpty()) {
            sb.append(" COMMENT='").append(design.getTableComment()).append("'");
        }
        sb.append(";\n");
        return sb.toString();
    }

    private String buildOracleDDL(TblDesign design, List<TblField> fields) {
        StringBuilder sb = new StringBuilder();
        String tableName = design.getTableEnName() != null ? design.getTableEnName().toUpperCase() : "UNDEFINED";

        sb.append("CREATE TABLE ").append(tableName).append(" (\n");

        List<String> pkFields = new ArrayList<>();
        List<String> comments = new ArrayList<>();

        for (int i = 0; i < fields.size(); i++) {
            TblField f = fields.get(i);
            String colName = f.getFieldEnName() != null ? f.getFieldEnName().toUpperCase() : "COL_" + i;
            String dataType = design.getDbType() != null && design.getDbType().equalsIgnoreCase("ORACLE")
                    ? f.getDataFormat() : getOracleFormatFromField(f);

            sb.append("  ").append(colName).append(" ").append(dataType != null ? dataType : "VARCHAR2(255)");
            if ("Y".equals(f.getIsNullable())) {
                sb.append(" DEFAULT NULL");
            } else {
                sb.append(" NOT NULL");
            }
            if (i < fields.size() - 1 || !pkFields.isEmpty()) {
                sb.append(",");
            }
            sb.append("\n");

            if ("Y".equals(f.getIsPrimaryKey())) {
                pkFields.add(colName);
            }
            if (f.getFieldCnName() != null) {
                comments.add("COMMENT ON COLUMN " + tableName + "." + colName + " IS '" + f.getFieldCnName() + "';\n");
            }
        }

        if (!pkFields.isEmpty()) {
            sb.append("  PRIMARY KEY (").append(String.join(", ", pkFields)).append(")\n");
        }

        sb.append(");\n");
        if (design.getTableComment() != null && !design.getTableComment().isEmpty()) {
            sb.append("COMMENT ON TABLE ").append(tableName).append(" IS '").append(design.getTableComment()).append("';\n");
        }
        for (String c : comments) {
            sb.append(c);
        }
        return sb.toString();
    }

    private String getMysqlFormatFromField(TblField field) {
        if (field.getItemCode() == null) return field.getDataFormat();
        StdDataItem item = stdDataItemMapper.selectOne(
                new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, field.getItemCode()));
        return item != null ? item.getMysqlFormat() : field.getDataFormat();
    }

    private String getOracleFormatFromField(TblField field) {
        if (field.getItemCode() == null) return field.getDataFormat();
        StdDataItem item = stdDataItemMapper.selectOne(
                new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, field.getItemCode()));
        return item != null ? item.getOracleFormat() : field.getDataFormat();
    }
}
