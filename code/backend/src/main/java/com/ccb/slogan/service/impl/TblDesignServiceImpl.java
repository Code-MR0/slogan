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
import com.ccb.slogan.entity.TblIndex;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import com.ccb.slogan.mapper.TblFieldMapper;
import com.ccb.slogan.service.TblDesignService;
import com.ccb.slogan.service.TblIndexService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.net.URLEncoder;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class TblDesignServiceImpl extends ServiceImpl<TblDesignMapper, TblDesign> implements TblDesignService {

    private final TblFieldMapper tblFieldMapper;
    private final StdDataItemMapper stdDataItemMapper;
    private final TblIndexService tblIndexService;

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "TABLE", operationType = "创建")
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
    @com.ccb.slogan.annotation.OperationLog(targetType = "TABLE", operationType = "编辑")
    public TblDesign updateDesign(Long id, TableDesignUpdateRequest request) {
        TblDesign design = baseMapper.selectById(id);
        if (design == null) {
            throw new BusinessException("表设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑");
        }
        // 乐观锁: 检查是否被他人修改（仅比对 updatedTime，同用户连续保存不拦截）
        // 注意: MySQL DATETIME 为秒级精度，Java LocalDateTime 为纳秒级，
        // 比对前双方截断到秒，避免创建后立即保存被误判为冲突
        if (request.getUpdatedTime() != null
                && !request.getUpdatedTime().withNano(0).equals(design.getUpdatedTime().withNano(0))) {
            TblDesign latest = baseMapper.selectById(id);
            throw new BusinessException(409,
                    "数据已被他人更新，请刷新后重试。最新更新时间: " + latest.getUpdatedTime());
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
    public Object listDesigns(String keyword, String status, Integer pageNum, Integer pageSize) {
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

        // 向后兼容: 不传分页参数时返回全量 List
        if (pageNum == null || pageSize == null) {
            return baseMapper.selectList(wrapper);
        }
        // 传了分页参数时返回 IPage
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<TblDesign> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        return baseMapper.selectPage(page, wrapper);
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
    @com.ccb.slogan.annotation.OperationLog(targetType = "TABLE", operationType = "提交审核")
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

        // 预取索引（决定逗号逻辑: 有索引时最后一个字段行/主键行需要逗号）
        List<TblIndex> indexes = tblIndexService.list(
                new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, design.getId()));
        boolean hasIndexes = indexes.stream()
                .anyMatch(idx -> StringUtils.hasText(parseIndexFields(idx.getFieldList())));

        sb.append("CREATE TABLE `").append(tableName).append("` (\n");

        // 字段（先扫描主键字段，再生成 — 逗号逻辑依赖完整 pkFields）
        List<String> pkFields = new ArrayList<>();
        for (TblField f : fields) {
            if ("Y".equals(f.getIsPrimaryKey())) {
                pkFields.add("`" + (f.getFieldEnName() != null ? f.getFieldEnName().toLowerCase() : "col") + "`");
            }
        }
        boolean hasPk = !pkFields.isEmpty();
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
            // 逗号规则: 非最后字段行 → 逗号; 最后字段行 → 后面有主键或索引则逗号
            if (i < fields.size() - 1 || hasPk || hasIndexes) {
                sb.append(",");
            }
            sb.append("\n");
        }

        // 主键（有索引时主键行需要逗号）
        if (!pkFields.isEmpty()) {
            sb.append("  PRIMARY KEY (").append(String.join(", ", pkFields)).append(")");
            if (hasIndexes) {
                sb.append(",");
            }
            sb.append("\n");
        }

        // 索引（并入逗号逻辑: 索引行最后一行不加逗号）
        boolean firstIndex = true;
        for (TblIndex idx : indexes) {
            String idxFields = parseIndexFields(idx.getFieldList());
            if (!StringUtils.hasText(idxFields)) {
                continue;
            }
            if (!firstIndex) {
                sb.append(",\n");
            }
            if ("UNIQUE".equals(idx.getIndexType())) {
                sb.append("  UNIQUE KEY `").append(idx.getIndexName())
                  .append("` (").append(idxFields).append(")");
            } else {
                sb.append("  KEY `").append(idx.getIndexName())
                  .append("` (").append(idxFields).append(")");
            }
            firstIndex = false;
        }
        if (!firstIndex) {
            sb.append("\n");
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

        // 字段（先扫描主键字段，再生成 — 逗号逻辑依赖完整 pkFields）
        List<String> pkFields = new ArrayList<>();
        List<String> comments = new ArrayList<>();
        for (TblField f : fields) {
            if ("Y".equals(f.getIsPrimaryKey())) {
                pkFields.add(f.getFieldEnName() != null ? f.getFieldEnName().toUpperCase() : "COL");
            }
        }
        boolean hasPk = !pkFields.isEmpty();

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
            if (i < fields.size() - 1 || hasPk) {
                sb.append(",");
            }
            sb.append("\n");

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

        // Oracle 索引: 独立 CREATE INDEX 语句
        List<TblIndex> indexes = tblIndexService.list(
                new LambdaQueryWrapper<TblIndex>().eq(TblIndex::getTableDesignId, design.getId()));
        for (TblIndex idx : indexes) {
            String idxFields = parseIndexFields(idx.getFieldList());
            if (!StringUtils.hasText(idxFields)) {
                continue;
            }
            if ("UNIQUE".equals(idx.getIndexType())) {
                sb.append("\nCREATE UNIQUE INDEX ").append(idx.getIndexName())
                  .append(" ON ").append(tableName).append(" (").append(idxFields).append(");");
            } else {
                sb.append("\nCREATE INDEX ").append(idx.getIndexName())
                  .append(" ON ").append(tableName).append(" (").append(idxFields).append(");");
            }
        }

        return sb.toString();
    }

    /** 解析索引字段列表（JSON 数组 → "col1, col2"） */
    private String parseIndexFields(String fieldList) {
        if (fieldList == null || fieldList.isEmpty()) return "";
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            List<String> list = mapper.readValue(fieldList,
                    new com.fasterxml.jackson.core.type.TypeReference<List<String>>() {});
            return list.stream().map(f -> "`" + f + "`").collect(Collectors.joining(", "));
        } catch (Exception e) {
            // fallback: plain text
            return fieldList;
        }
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

    // ==================== Excel 导出 ====================

    @Override
    @com.ccb.slogan.annotation.OperationLog(targetType = "TABLE", operationType = "导出")
    public void exportToExcel(Long id, HttpServletResponse response) throws IOException {
        TblDesign design = baseMapper.selectById(id);
        if (design == null) {
            response.sendError(404, "表设计不存在");
            return;
        }
        List<TblField> fields = tblFieldMapper.selectList(
                new LambdaQueryWrapper<TblField>().eq(TblField::getTableDesignId, id));

        String batchNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"));
        String fileName = URLEncoder.encode(design.getTableEnName() + "_导出.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        Workbook workbook = new XSSFWorkbook();
        try {
            // Sheet 1: 库结构
            Sheet sheet1 = workbook.createSheet("库结构");
            List<List<String>> head1 = sheet1Head();
            List<List<String>> data1 = sheet1Data(design, batchNo);
            int rowIdx = 0;
            Row headerRow1 = sheet1.createRow(rowIdx++);
            for (int i = 0; i < head1.size(); i++) {
                headerRow1.createCell(i).setCellValue(head1.get(i).get(0));
            }
            for (List<String> row : data1) {
                Row r = sheet1.createRow(rowIdx++);
                for (int i = 0; i < row.size(); i++) {
                    r.createCell(i).setCellValue(row.get(i) != null ? row.get(i) : "");
                }
            }

            // Sheet 2: 表结构
            Sheet sheet2 = workbook.createSheet("表结构");
            List<List<String>> head2 = sheet2Head();
            List<List<String>> data2 = sheet2Data(design, fields, batchNo);
            rowIdx = 0;
            Row headerRow2 = sheet2.createRow(rowIdx++);
            for (int i = 0; i < head2.size(); i++) {
                headerRow2.createCell(i).setCellValue(head2.get(i).get(0));
            }
            for (List<String> row : data2) {
                Row r = sheet2.createRow(rowIdx++);
                for (int i = 0; i < row.size(); i++) {
                    r.createCell(i).setCellValue(row.get(i) != null ? row.get(i) : "");
                }
            }

            workbook.write(response.getOutputStream());
        } finally {
            workbook.close();
        }
    }

    private List<List<String>> sheet1Head() {
        return Arrays.asList(
                Arrays.asList("管理批次"), Arrays.asList("逻辑子系统"), Arrays.asList("逻辑子系统英文简称"),
                Arrays.asList("物理子系统"), Arrays.asList("物理子系统英文简称"), Arrays.asList("库表编号"),
                Arrays.asList("模式名"), Arrays.asList("表英文名"), Arrays.asList("表中文名"),
                Arrays.asList("是否入湖"), Arrays.asList("是否数据副本"), Arrays.asList("是否数据主本"),
                Arrays.asList("元数据集群名"), Arrays.asList("数据分类"), Arrays.asList("数据库类型"),
                Arrays.asList("申请原因"), Arrays.asList("申请人账号"), Arrays.asList("申请人联系电话"),
                Arrays.asList("申请人姓名"), Arrays.asList("数据状态"), Arrays.asList("备注")
        );
    }

    private List<List<String>> sheet1Data(TblDesign design, String batchNo) {
        List<String> row = new ArrayList<>();
        row.add(batchNo);                              // 管理批次
        row.add(design.getSystemId());                  // 逻辑子系统
        row.add("");                                    // 逻辑子系统英文简称
        row.add(design.getSystemId());                  // 物理子系统
        row.add("");                                    // 物理子系统英文简称
        row.add(design.getTableCode());                // 库表编号
        row.add(design.getSchemaName());               // 模式名
        row.add(design.getTableEnName());              // 表英文名
        row.add(design.getTableCnName());              // 表中文名
        row.add("是");                                  // 是否入湖
        row.add("否");                                  // 是否数据副本
        row.add("是");                                  // 是否数据主本
        row.add("");                                    // 元数据集群名
        row.add("业务结果数据");                         // 数据分类
        row.add(design.getDbType());                   // 数据库类型
        row.add("数据库表存储策略批量回补");              // 申请原因
        row.add("");                                    // 申请人账号
        row.add("");                                    // 申请人联系电话
        row.add("");                                    // 申请人姓名
        row.add("PUBLISHED".equals(design.getStatus()) ? "有效" : "无效");  // 数据状态
        row.add("");                                    // 备注
        return Arrays.asList(row);
    }

    private List<List<String>> sheet2Head() {
        return Arrays.asList(
                Arrays.asList("管理批次"), Arrays.asList("逻辑子系统"), Arrays.asList("逻辑子系统英文简称"),
                Arrays.asList("物理子系统"), Arrays.asList("物理子系统英文简称"), Arrays.asList("库表编号"),
                Arrays.asList("模式名"), Arrays.asList("表英文名"), Arrays.asList("表中文名"),
                Arrays.asList("元数据集群名"), Arrays.asList("数据项编号"), Arrays.asList("字段英文名"),
                Arrays.asList("字段中文名"), Arrays.asList("域中文名称"), Arrays.asList("取值范围"),
                Arrays.asList("数据格式"), Arrays.asList("是否为主键"), Arrays.asList("是否为空"),
                Arrays.asList("是否为数据生成时间"), Arrays.asList("是否敏感信息"), Arrays.asList("敏感信息种类"),
                Arrays.asList("缺省值"), Arrays.asList("是否有业务数据录入"), Arrays.asList("是否需P9初始化"),
                Arrays.asList("是否表业务日期"), Arrays.asList("是否来源D模型"), Arrays.asList("申请原因"),
                Arrays.asList("安全分级")
        );
    }

    private List<List<String>> sheet2Data(TblDesign design, List<TblField> fields, String batchNo) {
        List<List<String>> data = new ArrayList<>();
        for (TblField f : fields) {
            List<String> row = new ArrayList<>();
            row.add(batchNo);                              // 管理批次
            row.add(design.getSystemId());                  // 逻辑子系统
            row.add("");                                    // 逻辑子系统英文简称
            row.add(design.getSystemId());                  // 物理子系统
            row.add("");                                    // 物理子系统英文简称
            row.add(design.getTableCode());
            row.add(design.getSchemaName());
            row.add(design.getTableEnName());
            row.add(design.getTableCnName());
            row.add("");                                    // 元数据集群名
            row.add(f.getItemCode());                       // 数据项编号
            row.add(f.getFieldEnName());                    // 字段英文名
            row.add(f.getFieldCnName());                    // 字段中文名

            // 域中文名——从数据项查
            String domainCnName = "";
            if (f.getItemCode() != null) {
                StdDataItem item = stdDataItemMapper.selectOne(
                        new LambdaQueryWrapper<StdDataItem>()
                                .eq(StdDataItem::getItemCode, f.getItemCode()));
                if (item != null) domainCnName = item.getDomainCnName() != null ? item.getDomainCnName() : "";
            }
            row.add(domainCnName);
            row.add("");                                    // 取值范围
            row.add(f.getDataFormat());                     // 数据格式
            row.add("Y".equals(f.getIsPrimaryKey()) ? "Y" : "N");
            row.add("Y".equals(f.getIsNullable()) ? "Y" : "N");
            row.add("否");                                  // 是否为数据生成时间
            row.add(f.getSecurityLevel() != null && Integer.parseInt(f.getSecurityLevel()) >= 4 ? "是" : "否");
            row.add("");                                    // 敏感信息种类
            row.add(f.getDefaultValue());                   // 缺省值
            row.add("否");                                  // 是否有业务数据录入
            row.add("否");                                  // 是否需P9初始化
            row.add("否");                                  // 是否表业务日期
            row.add("否");                                  // 是否来源D模型
            row.add("其他原因");                             // 申请原因
            row.add(f.getSecurityLevel());                  // 安全分级
            data.add(row);
        }
        return data;
    }
}
