package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.entity.StdCodeValue;
import com.ccb.slogan.mapper.StdCodeValueMapper;
import com.ccb.slogan.service.StdCodeValueService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.io.InputStream;
import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class StdCodeValueServiceImpl extends ServiceImpl<StdCodeValueMapper, StdCodeValue> implements StdCodeValueService {

    @Override
    public List<StdCodeValue> search(String domainName, String codeValue, String codeName) {
        LambdaQueryWrapper<StdCodeValue> wrapper = new LambdaQueryWrapper<>();

        if (StringUtils.hasText(domainName)) {
            wrapper.like(StdCodeValue::getDomainCnName, domainName);
        }
        if (StringUtils.hasText(codeValue)) {
            wrapper.like(StdCodeValue::getCodeValue, codeValue);
        }
        if (StringUtils.hasText(codeName)) {
            wrapper.like(StdCodeValue::getCodeCnName, codeName);
        }

        wrapper.orderByAsc(StdCodeValue::getDomainCode, StdCodeValue::getCodeValue);
        return baseMapper.selectList(wrapper);
    }

    @Override
    public List<StdCodeValue> getByDomainCode(String domainCode) {
        return baseMapper.selectList(
                new LambdaQueryWrapper<StdCodeValue>()
                        .eq(StdCodeValue::getDomainCode, domainCode)
                        .orderByAsc(StdCodeValue::getCodeValue)
        );
    }

    @Override
    @Transactional
    public Map<String, Object> importFromExcel(InputStream inputStream) {
        int added = 0, updated = 0;
        List<String> errors = new ArrayList<>();

        try {
            List<Map<Integer, String>> rows = com.alibaba.excel.EasyExcel.read(inputStream)
                    .sheet(0)
                    .headRowNumber(1)
                    .doReadSync();

            for (int i = 0; i < rows.size(); i++) {
                Map<Integer, String> row = rows.get(i);
                int rowNum = i + 2;

                try {
                    String domainCode = getCell(row, 0);
                    if (domainCode == null || domainCode.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 域编号不能为空");
                        continue;
                    }
                    domainCode = domainCode.trim();

                    String domainCnName = getCell(row, 1);
                    if (domainCnName == null || domainCnName.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 域中文名称不能为空");
                        continue;
                    }

                    String codeValue = getCell(row, 2);
                    if (codeValue == null || codeValue.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 代码取值不能为空");
                        continue;
                    }
                    codeValue = codeValue.trim();

                    String codeCnName = getCell(row, 3);
                    if (codeCnName == null || codeCnName.trim().isEmpty()) {
                        errors.add("第" + rowNum + "行: 代码中文名称不能为空");
                        continue;
                    }

                    StdCodeValue existing = baseMapper.selectOne(
                            new LambdaQueryWrapper<StdCodeValue>()
                                    .eq(StdCodeValue::getDomainCode, domainCode)
                                    .eq(StdCodeValue::getCodeValue, codeValue));

                    StdCodeValue entity = new StdCodeValue();
                    entity.setDomainCode(domainCode);
                    entity.setDomainCnName(domainCnName);
                    entity.setCodeValue(codeValue);
                    entity.setCodeCnName(codeCnName);
                    entity.setCodeEnShort(getCell(row, 4));
                    entity.setCodeEnTranslation(getCell(row, 5));

                    if (existing != null) {
                        entity.setId(existing.getId());
                        baseMapper.updateById(entity);
                        updated++;
                    } else {
                        baseMapper.insert(entity);
                        added++;
                    }
                } catch (Exception e) {
                    errors.add("第" + rowNum + "行: " + e.getMessage());
                    log.warn("导入码值行{}失败: {}", rowNum, e.getMessage());
                }
            }
        } catch (Exception e) {
            log.error("导入码值失败", e);
            throw new BusinessException("导入失败: " + e.getMessage());
        }

        Map<String, Object> result = new LinkedHashMap<>();
        result.put("added", added);
        result.put("updated", updated);
        result.put("errorCount", errors.size());
        result.put("errors", errors);
        return result;
    }

    private String getCell(Map<Integer, String> row, int index) {
        String val = row.get(index);
        return val != null ? val.trim() : null;
    }
}
