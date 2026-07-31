package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.entity.StdDataItem;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.service.StdDataItemService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class StdDataItemServiceImpl extends ServiceImpl<StdDataItemMapper, StdDataItem> implements StdDataItemService {

    @Override
    public List<Map<String, Object>> getCategoryTree() {
        // 查询所有有效数据项的大类小类
        List<StdDataItem> items = baseMapper.selectList(
                new LambdaQueryWrapper<StdDataItem>()
                        .eq(StdDataItem::getStatus, "Y")
                        .select(StdDataItem::getMajorClass, StdDataItem::getMinorClass)
        );

        // 构建树形结构
        Map<String, Set<String>> treeMap = new LinkedHashMap<>();
        for (StdDataItem item : items) {
            String major = item.getMajorClass();
            String minor = item.getMinorClass();
            if (major == null || major.isEmpty()) continue;
            treeMap.computeIfAbsent(major, k -> new LinkedHashSet<>());
            if (minor != null && !minor.isEmpty()) {
                treeMap.get(major).add(minor);
            }
        }

        List<Map<String, Object>> tree = new ArrayList<>();
        for (Map.Entry<String, Set<String>> entry : treeMap.entrySet()) {
            Map<String, Object> majorNode = new LinkedHashMap<>();
            majorNode.put("label", entry.getKey());
            majorNode.put("type", "major");
            List<Map<String, Object>> children = new ArrayList<>();
            for (String minor : entry.getValue()) {
                Map<String, Object> minorNode = new LinkedHashMap<>();
                minorNode.put("label", minor);
                minorNode.put("type", "minor");
                minorNode.put("majorClass", entry.getKey());
                minorNode.put("minorClass", minor);
                children.add(minorNode);
            }
            majorNode.put("children", children);
            tree.add(majorNode);
        }
        return tree;
    }

    @Override
    public List<StdDataItem> search(String keyword, String itemCode, String majorClass, String minorClass) {
        LambdaQueryWrapper<StdDataItem> wrapper = new LambdaQueryWrapper<StdDataItem>()
                .eq(StdDataItem::getStatus, "Y");

        if (StringUtils.hasText(itemCode)) {
            wrapper.eq(StdDataItem::getItemCode, itemCode);
        }
        if (StringUtils.hasText(majorClass)) {
            wrapper.eq(StdDataItem::getMajorClass, majorClass);
        }
        if (StringUtils.hasText(minorClass)) {
            wrapper.eq(StdDataItem::getMinorClass, minorClass);
        }
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(StdDataItem::getCnName, keyword)
                    .or()
                    .like(StdDataItem::getEnShortName, keyword));
        }

        wrapper.orderByAsc(StdDataItem::getItemCode);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<StdDataItem> getByCategory(String majorClass, String minorClass) {
        LambdaQueryWrapper<StdDataItem> wrapper = new LambdaQueryWrapper<StdDataItem>()
                .eq(StdDataItem::getStatus, "Y")
                .eq(StringUtils.hasText(majorClass), StdDataItem::getMajorClass, majorClass)
                .eq(StringUtils.hasText(minorClass), StdDataItem::getMinorClass, minorClass)
                .orderByAsc(StdDataItem::getItemCode);
        return baseMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public Map<String, Object> importFromExcel(InputStream inputStream) {
        int added = 0, updated = 0, deactivated = 0;
        List<String> errors = new ArrayList<>();

        try {
            // 使用 EasyExcel 同步读取
            List<Map<Integer, String>> rows = com.alibaba.excel.EasyExcel.read(inputStream)
                    .sheet(0)
                    .headRowNumber(1)
                    .doReadSync();

            // 记录导入中出现的所有编号
            Set<String> importedCodes = new LinkedHashSet<>();

            for (int i = 0; i < rows.size(); i++) {
                Map<Integer, String> row = rows.get(i);
                int rowNum = i + 2; // Excel 行号（从第2行开始，第1行是表头）

                try {
                    String itemCode = getCell(row, 0);
                    if (itemCode == null || itemCode.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 数据项编号不能为空");
                        continue;
                    }
                    itemCode = itemCode.trim();
                    importedCodes.add(itemCode);

                    String cnName = getCell(row, 5);
                    if (cnName == null || cnName.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 中文名称不能为空");
                        continue;
                    }

                    String dataCategory = getCell(row, 15);
                    if (dataCategory != null && !isValidDataCategory(dataCategory.trim())) {
                        errors.add("第" + rowNum + "行: 数据类别必须为: 数值类/编码类/日期类/文本类");
                        continue;
                    }

                    String oracleFormat = getCell(row, 27);
                    if (oracleFormat == null || oracleFormat.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: ORACLE数据格式不能为空");
                        continue;
                    }

                    String mysqlFormat = getCell(row, 32);
                    if (mysqlFormat == null || mysqlFormat.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: MYSQL数据格式不能为空");
                        continue;
                    }

                    String status = getCell(row, 41);
                    if (status != null && !"Y".equals(status.trim()) && !"N".equals(status.trim())) {
                        errors.add("第" + rowNum + "行: 数据项状态必须为 Y 或 N");
                        continue;
                    }

                    // 查找已有记录
                    StdDataItem existing = baseMapper.selectOne(
                            new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, itemCode));

                    StdDataItem entity = buildEntity(row);
                    entity.setItemCode(itemCode);

                    if (existing != null) {
                        entity.setId(existing.getId());
                        entity.setCreatedTime(existing.getCreatedTime());
                        baseMapper.updateById(entity);
                        updated++;
                    } else {
                        baseMapper.insert(entity);
                        added++;
                    }
                } catch (Exception e) {
                    errors.add("第" + rowNum + "行: " + e.getMessage());
                    log.warn("导入数据项行{}失败: {}", rowNum, e.getMessage());
                }
            }

            // 标记停用：平台中存在但导入文件中不存在的编号
            List<StdDataItem> allActive = baseMapper.selectList(
                    new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getStatus, "Y"));
            for (StdDataItem item : allActive) {
                if (!importedCodes.contains(item.getItemCode())) {
                    item.setStatus("N");
                    item.setUpdatedTime(LocalDateTime.now());
                    baseMapper.updateById(item);
                    deactivated++;
                }
            }

        } catch (Exception e) {
            log.error("导入数据项失败", e);
            throw new BusinessException("导入失败: " + e.getMessage());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("added", added);
        result.put("updated", updated);
        result.put("deactivated", deactivated);
        result.put("errorCount", errors.size());
        result.put("errors", errors);
        return result;
    }

    private StdDataItem buildEntity(Map<Integer, String> row) {
        StdDataItem entity = new StdDataItem();
        entity.setCategory(getCell(row, 1));           // 数据项分类
        entity.setMajorClass(getCell(row, 2));          // 信息大类
        entity.setMinorClass(getCell(row, 3));          // 信息小类
        entity.setEnShortName(getCell(row, 4));         // 英文简称
        entity.setCnName(getCell(row, 5));              // 中文名称
        entity.setEnName(getCell(row, 6));              // 英文名称
        entity.setBusinessPurpose(getCell(row, 7));     // 业务目的
        entity.setBusinessDefinition(getCell(row, 8));  // 业务定义
        entity.setDataCategory(getCell(row, 15));
        entity.setDataFormat(getCell(row, 16));
        entity.setValidDomainValue(getCell(row, 17));
        entity.setDomainCode(getCell(row, 19));         // 域编号
        entity.setDomainCnName(getCell(row, 20));       // 域中文名
        entity.setCobolFormat(getCell(row, 24));
        entity.setCFormat(getCell(row, 25));
        entity.setJavaFormat(getCell(row, 26));
        entity.setOracleFormat(getCell(row, 27));
        entity.setMysqlFormat(getCell(row, 32));
        entity.setXmlDataType(getCell(row, 34));
        String lenStr = getCell(row, 35);
        entity.setXmlDataLength(lenStr != null ? Integer.parseInt(lenStr) : null);
        String status = getCell(row, 41);
        entity.setStatus(status != null ? status.trim() : "Y");
        entity.setUpdatedTime(LocalDateTime.now());
        return entity;
    }

    private String getCell(Map<Integer, String> row, int index) {
        String val = row.get(index);
        return val != null ? val.trim() : null;
    }

    private boolean isValidDataCategory(String val) {
        return Arrays.asList("数值类", "编码类", "日期类", "文本类").contains(val);
    }
}
