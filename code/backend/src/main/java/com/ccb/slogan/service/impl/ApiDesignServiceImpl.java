package com.ccb.slogan.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.ccb.slogan.common.BusinessException;
import com.ccb.slogan.config.UserContextHolder;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.ApiDesignUpdateRequest;
import com.ccb.slogan.dto.MessageFieldRequest;
import com.ccb.slogan.entity.*;
import com.ccb.slogan.mapper.*;
import com.ccb.slogan.service.ApiDesignService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ApiDesignServiceImpl extends ServiceImpl<ApiDesignMapper, ApiDesign> implements ApiDesignService {

    private final ApiMessageFieldMapper fieldMapper;
    private final ApiDesignVersionMapper versionMapper;
    private final StdDataItemMapper stdDataItemMapper;

    // ==================== CRUD ====================

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "创建")
    public ApiDesign createDesign(ApiDesignRequest request) {
        Long count = baseMapper.selectCount(
                new LambdaQueryWrapper<ApiDesign>().eq(ApiDesign::getServiceCode, request.getServiceCode()));
        if (count > 0) {
            throw new BusinessException("服务码已存在: " + request.getServiceCode());
        }

        ApiDesign design = new ApiDesign();
        design.setServiceCode(request.getServiceCode());
        design.setServiceCnName(request.getServiceCnName());
        design.setServiceEnName(request.getServiceEnName());
        design.setServiceVersion(request.getServiceVersion());
        design.setComponentCode(request.getComponentCode());
        design.setSystemId(UserContextHolder.getSystemId());
        design.setServiceCategory(request.getServiceCategory());
        design.setProtocol(request.getProtocol());
        design.setPriority(request.getPriority());
        design.setFlowControl(request.getFlowControl());
        design.setReversible(request.getReversible() != null ? request.getReversible() : "N");
        design.setAvailable(request.getAvailable() != null ? request.getAvailable() : "Y");
        design.setDescription(request.getDescription());
        design.setStatus("DRAFT");
        design.setCreatorId(UserContextHolder.getUserId());
        design.setCreatedTime(LocalDateTime.now());
        design.setUpdatedTime(LocalDateTime.now());

        baseMapper.insert(design);
        log.info("创建接口设计: {} (ID={})", design.getServiceCode(), design.getId());
        return design;
    }

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "编辑")
    public ApiDesign updateDesign(Long id, ApiDesignUpdateRequest request) {
        ApiDesign design = baseMapper.selectById(id);
        if (design == null) {
            throw new BusinessException("接口设计不存在");
        }
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑");
        }
        // 乐观锁: 检查是否被他人修改（仅比对 updatedTime，同用户连续保存不拦截）
        // 注意: MySQL DATETIME 为秒级精度，Java LocalDateTime 为纳秒级，
        // 比对前双方截断到秒，避免创建后立即保存被误判为冲突
        if (request.getUpdatedTime() != null
                && !request.getUpdatedTime().withNano(0).equals(design.getUpdatedTime().withNano(0))) {
            ApiDesign latest = baseMapper.selectById(id);
            throw new BusinessException(409,
                    "数据已被他人更新，请刷新后重试。最新更新时间: " + latest.getUpdatedTime());
        }

        if (request.getServiceCnName() != null) design.setServiceCnName(request.getServiceCnName());
        if (request.getServiceEnName() != null) design.setServiceEnName(request.getServiceEnName());
        if (request.getServiceVersion() != null) design.setServiceVersion(request.getServiceVersion());
        if (request.getComponentCode() != null) design.setComponentCode(request.getComponentCode());
        if (request.getServiceCategory() != null) design.setServiceCategory(request.getServiceCategory());
        if (request.getProtocol() != null) design.setProtocol(request.getProtocol());
        if (request.getPriority() != null) design.setPriority(request.getPriority());
        if (request.getFlowControl() != null) design.setFlowControl(request.getFlowControl());
        if (request.getReversible() != null) design.setReversible(request.getReversible());
        if (request.getAvailable() != null) design.setAvailable(request.getAvailable());
        if (request.getDescription() != null) design.setDescription(request.getDescription());

        if ("REJECTED".equals(design.getStatus())) {
            design.setStatus("DRAFT");
        }
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);
        return design;
    }

    @Override
    public ApiDesign getDesignWithFields(Long id) {
        return baseMapper.selectById(id);
    }

    @Override
    public Object listDesigns(String keyword, String status, Integer pageNum, Integer pageSize) {
        LambdaQueryWrapper<ApiDesign> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w
                    .like(ApiDesign::getServiceCnName, keyword)
                    .or()
                    .like(ApiDesign::getServiceEnName, keyword)
                    .or()
                    .eq(ApiDesign::getServiceCode, keyword));
        }
        if (StringUtils.hasText(status)) {
            wrapper.eq(ApiDesign::getStatus, status);
        }
        wrapper.orderByDesc(ApiDesign::getUpdatedTime);

        // 向后兼容: 不传分页参数时返回全量 List
        if (pageNum == null || pageSize == null) {
            return baseMapper.selectList(wrapper);
        }
        // 传了分页参数时返回 IPage
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<ApiDesign> page =
                new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        return baseMapper.selectPage(page, wrapper);
    }

    // ==================== 报文树管理 ====================

    @Override
    @Transactional
    public List<ApiMessageField> addFields(Long designId, List<MessageFieldRequest> fields) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑报文");
        }

        List<ApiMessageField> added = new ArrayList<>();

        for (MessageFieldRequest req : fields) {
            if ("SCALAR".equals(req.getFieldType()) && req.getItemCode() == null) {
                throw new BusinessException("单值类型必须选择数据项");
            }
            if (!"SCALAR".equals(req.getFieldType()) && req.getItemCode() != null) {
                throw new BusinessException("数组和对象类型不应关联数据项");
            }

            ApiMessageField field = new ApiMessageField();
            field.setApiDesignId(designId);
            field.setParentId(req.getParentId());

            if (req.getFieldType() == null) {
                throw new BusinessException("字段类型不能为空");
            }
            field.setFieldType(req.getFieldType());

            if (req.getMessageType() == null) {
                throw new BusinessException("报文类型不能为空");
            }
            field.setMessageType(req.getMessageType());

            if ("SCALAR".equals(req.getFieldType())) {
                // 从标准数据项获取属性
                StdDataItem item = stdDataItemMapper.selectOne(
                        new LambdaQueryWrapper<StdDataItem>().eq(StdDataItem::getItemCode, req.getItemCode()));
                if (item == null) {
                    throw new BusinessException("数据项不存在: " + req.getItemCode());
                }
                field.setItemCode(req.getItemCode());
                field.setFieldEnName(item.getEnShortName());
                field.setFieldCnName(item.getCnName());
                field.setXmlDataType(item.getXmlDataType());
                field.setXmlDataLength(item.getXmlDataLength());
                field.setDescription(item.getBusinessDefinition());
            } else {
                // ARRAY/OBJECT 手动输入
                field.setFieldEnName(req.getFieldEnName());
                field.setFieldCnName(req.getFieldCnName());
            }

            field.setIsRequired(req.getIsRequired() != null ? req.getIsRequired() : "N");
            field.setSourceTableId(req.getSourceTableId());

            // 计算 sort_order 和 level
            int parentLevel = 0;
            int maxSort = 0;
            if (req.getParentId() != null) {
                ApiMessageField parent = fieldMapper.selectById(req.getParentId());
                if (parent == null) throw new BusinessException("父字段不存在");
                if (!"ARRAY".equals(parent.getFieldType()) && !"OBJECT".equals(parent.getFieldType())) {
                    throw new BusinessException("仅数组和对象类型可添加子字段");
                }
                parentLevel = parent.getLevel() + 1;
                maxSort = fieldMapper.selectMaxSortOrder(designId, req.getParentId());
            } else {
                maxSort = fieldMapper.selectMaxSortOrder(designId, null);
            }
            field.setLevel(parentLevel);
            field.setSortOrder(String.valueOf(maxSort + 1));

            fieldMapper.insert(field);
            added.add(field);
        }

        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);
        return added;
    }

    @Override
    @Transactional
    public ApiMessageField updateField(Long designId, Long fieldId, MessageFieldRequest request) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可编辑字段");
        }

        ApiMessageField field = fieldMapper.selectById(fieldId);
        if (field == null || !field.getApiDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        if (request.getIsRequired() != null) field.setIsRequired(request.getIsRequired());
        if (request.getFieldEnName() != null && !"SCALAR".equals(field.getFieldType())) {
            field.setFieldEnName(request.getFieldEnName());
        }
        if (request.getFieldCnName() != null && !"SCALAR".equals(field.getFieldType())) {
            field.setFieldCnName(request.getFieldCnName());
        }

        fieldMapper.updateById(field);
        return field;
    }

    @Override
    @Transactional
    public void deleteField(Long designId, Long fieldId) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可删除字段");
        }

        ApiMessageField field = fieldMapper.selectById(fieldId);
        if (field == null || !field.getApiDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        // 级联删除子字段
        deleteFieldTree(fieldId);
    }

    private void deleteFieldTree(Long parentId) {
        List<ApiMessageField> children = fieldMapper.selectList(
                new LambdaQueryWrapper<ApiMessageField>().eq(ApiMessageField::getParentId, parentId));
        for (ApiMessageField child : children) {
            deleteFieldTree(child.getId());
        }
        fieldMapper.deleteById(parentId);
    }

    @Override
    @Transactional
    public void moveField(Long designId, Long fieldId, String direction) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");

        ApiMessageField field = fieldMapper.selectById(fieldId);
        if (field == null || !field.getApiDesignId().equals(designId)) {
            throw new BusinessException("字段不存在");
        }

        List<ApiMessageField> siblings = fieldMapper.selectList(
                new LambdaQueryWrapper<ApiMessageField>()
                        .eq(ApiMessageField::getApiDesignId, designId)
                        .eq(field.getParentId() != null, ApiMessageField::getParentId, field.getParentId())
                        .isNull(field.getParentId() == null, ApiMessageField::getParentId)
                        .orderByAsc(ApiMessageField::getSortOrder));

        int idx = -1;
        for (int i = 0; i < siblings.size(); i++) {
            if (siblings.get(i).getId().equals(fieldId)) { idx = i; break; }
        }
        if (idx < 0) return;

        if ("up".equals(direction) && idx > 0) {
            swapSort(siblings.get(idx - 1), field);
        } else if ("down".equals(direction) && idx < siblings.size() - 1) {
            swapSort(field, siblings.get(idx + 1));
        } else if ("promote".equals(direction) && field.getParentId() != null) {
            promoteField(field, siblings);
        } else if ("demote".equals(direction) && idx > 0) {
            demoteField(field, siblings.get(idx - 1));
        }
    }

    private void swapSort(ApiMessageField a, ApiMessageField b) {
        String tmp = a.getSortOrder();
        a.setSortOrder(b.getSortOrder());
        b.setSortOrder(tmp);
        fieldMapper.updateById(a);
        fieldMapper.updateById(b);
    }

    private void promoteField(ApiMessageField field, List<ApiMessageField> siblings) {
        ApiMessageField parent = fieldMapper.selectById(field.getParentId());
        if (parent == null) return;

        // 移到父节点同级，插入到父节点之后
        field.setParentId(parent.getParentId());
        field.setLevel(parent.getLevel());
        field.setSortOrder(String.valueOf(Integer.parseInt(parent.getSortOrder()) + 1));
        fieldMapper.updateById(field);

        // 所有子字段降级
        List<ApiMessageField> children = fieldMapper.selectList(
                new LambdaQueryWrapper<ApiMessageField>().eq(ApiMessageField::getParentId, field.getId()));
        for (ApiMessageField child : children) {
            child.setLevel(child.getLevel() - 1);
            fieldMapper.updateById(child);
        }
    }

    private void demoteField(ApiMessageField field, ApiMessageField prevSibling) {
        if (!"ARRAY".equals(prevSibling.getFieldType()) && !"OBJECT".equals(prevSibling.getFieldType())) {
            throw new BusinessException("上一个兄弟字段必须是数组或对象类型才能降级");
        }

        // 移到 prevSibling 之下作为其子字段
        field.setParentId(prevSibling.getId());
        field.setLevel(prevSibling.getLevel() + 1);
        int maxSort = fieldMapper.selectMaxSortOrder(field.getApiDesignId(), prevSibling.getId());
        field.setSortOrder(String.valueOf(maxSort + 1));
        fieldMapper.updateById(field);

        // 所有子字段升级
        List<ApiMessageField> children = fieldMapper.selectList(
                new LambdaQueryWrapper<ApiMessageField>().eq(ApiMessageField::getParentId, field.getId()));
        for (ApiMessageField child : children) {
            child.setLevel(child.getLevel() + 1);
            fieldMapper.updateById(child);
        }
    }

    @Override
    public List<ApiMessageField> getFields(Long designId, String messageType) {
        return fieldMapper.selectByDesignIdAndType(designId, messageType);
    }

    @Override
    public List<Map<String, Object>> buildFieldTree(List<ApiMessageField> flatFields) {
        Map<Long, List<ApiMessageField>> childrenMap = new LinkedHashMap<>();
        List<ApiMessageField> roots = new ArrayList<>();

        for (ApiMessageField f : flatFields) {
            if (f.getParentId() == null) {
                roots.add(f);
            } else {
                childrenMap.computeIfAbsent(f.getParentId(), k -> new ArrayList<>()).add(f);
            }
        }

        List<Map<String, Object>> result = new ArrayList<>();
        for (ApiMessageField root : roots) {
            result.add(buildTreeNode(root, childrenMap));
        }
        return result;
    }

    private Map<String, Object> buildTreeNode(ApiMessageField field, Map<Long, List<ApiMessageField>> childrenMap) {
        Map<String, Object> node = new LinkedHashMap<>();
        node.put("id", field.getId());
        node.put("fieldType", field.getFieldType());
        node.put("fieldEnName", field.getFieldEnName());
        node.put("fieldCnName", field.getFieldCnName());
        node.put("itemCode", field.getItemCode());
        node.put("xmlDataType", field.getXmlDataType());
        node.put("xmlDataLength", field.getXmlDataLength());
        node.put("isRequired", field.getIsRequired());
        node.put("sortOrder", field.getSortOrder());
        node.put("level", field.getLevel());
        node.put("sourceTableId", field.getSourceTableId());
        node.put("description", field.getDescription());

        List<ApiMessageField> children = childrenMap.get(field.getId());
        if (children != null && !children.isEmpty()) {
            List<Map<String, Object>> childNodes = new ArrayList<>();
            for (ApiMessageField child : children) {
                childNodes.add(buildTreeNode(child, childrenMap));
            }
            node.put("children", childNodes);
        } else {
            node.put("children", Collections.emptyList());
        }
        return node;
    }

    // ==================== 审核流程 ====================

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "提交审核")
    public ApiDesign submitForReview(Long designId) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"DRAFT".equals(design.getStatus()) && !"REJECTED".equals(design.getStatus())) {
            throw new BusinessException("仅草稿或已驳回状态可提交审核");
        }

        // 检查是否有报文
        Long fieldCount = fieldMapper.selectCount(
                new LambdaQueryWrapper<ApiMessageField>().eq(ApiMessageField::getApiDesignId, designId));
        if (fieldCount == 0) {
            throw new BusinessException("请至少添加一个报文字段后再提交审核");
        }

        design.setStatus("PENDING");
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);
        log.info("提交审核: 接口 {} (ID={})", design.getServiceCode(), designId);
        return design;
    }

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "审核通过")
    public ApiDesign approveDesign(Long designId, String reviewComment) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"PENDING".equals(design.getStatus())) {
            throw new BusinessException("仅待审核状态可通过");
        }

        // 生成版本号
        String newVersion = computeNextVersion(designId);
        design.setVersion(newVersion);
        design.setStatus("PUBLISHED");
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);

        // 创建版本快照
        saveVersionSnapshot(designId, newVersion);

        log.info("审核通过: 接口 {} (ID={}), 版本 {}", design.getServiceCode(), designId, newVersion);
        return design;
    }

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "审核驳回")
    public ApiDesign rejectDesign(Long designId, String reviewComment) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) throw new BusinessException("接口设计不存在");
        if (!"PENDING".equals(design.getStatus())) {
            throw new BusinessException("仅待审核状态可驳回");
        }

        if (reviewComment == null || reviewComment.trim().isEmpty()) {
            throw new BusinessException("驳回时必须填写审核意见");
        }

        design.setStatus("REJECTED");
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);
        log.info("审核驳回: 接口 {} (ID={}), 原因: {}", design.getServiceCode(), designId, reviewComment);
        return design;
    }

    private String computeNextVersion(Long designId) {
        ApiDesignVersion lastVersion = versionMapper.selectOne(
                new LambdaQueryWrapper<ApiDesignVersion>()
                        .eq(ApiDesignVersion::getApiDesignId, designId)
                        .orderByDesc(ApiDesignVersion::getCreatedTime)
                        .last("LIMIT 1"));
        if (lastVersion == null) {
            return "V1.0";
        }
        // 递增主版本号
        String current = lastVersion.getVersion();
        if (current != null && current.startsWith("V")) {
            try {
                int major = Integer.parseInt(current.substring(1, current.indexOf('.')));
                return "V" + (major + 1) + ".0";
            } catch (Exception e) {
                // fall through
            }
        }
        return "V1.0";
    }

    private void saveVersionSnapshot(Long designId, String version) {
        ApiDesign design = baseMapper.selectById(designId);
        List<ApiMessageField> fields = fieldMapper.selectByDesignIdAndType(designId, "REQUEST");
        fields.addAll(fieldMapper.selectByDesignIdAndType(designId, "RESPONSE"));

        // 构建 JSON 快照
        StringBuilder json = new StringBuilder();
        json.append("{\"design\":{");
        json.append("\"serviceCode\":\"").append(escapeJson(design.getServiceCode())).append("\",");
        json.append("\"serviceCnName\":\"").append(escapeJson(design.getServiceCnName())).append("\",");
        json.append("\"serviceEnName\":\"").append(escapeJson(design.getServiceEnName())).append("\",");
        json.append("\"serviceVersion\":\"").append(escapeJson(design.getServiceVersion())).append("\",");
        json.append("\"protocol\":\"").append(escapeJson(design.getProtocol())).append("\",");
        json.append("\"status\":\"").append(design.getStatus()).append("\"");
        json.append("},\"fields\":[");
        for (int i = 0; i < fields.size(); i++) {
            if (i > 0) json.append(",");
            ApiMessageField f = fields.get(i);
            json.append("{\"id\":").append(f.getId())
                .append(",\"parentId\":").append(f.getParentId() != null ? f.getParentId() : "null")
                .append(",\"fieldType\":\"").append(escapeJson(f.getFieldType())).append("\"")
                .append(",\"messageType\":\"").append(escapeJson(f.getMessageType())).append("\"")
                .append(",\"fieldEnName\":\"").append(escapeJson(f.getFieldEnName())).append("\"")
                .append(",\"fieldCnName\":\"").append(escapeJson(f.getFieldCnName())).append("\"")
                .append(",\"itemCode\":\"").append(escapeJson(f.getItemCode())).append("\"")
                .append(",\"xmlDataType\":\"").append(escapeJson(f.getXmlDataType())).append("\"")
                .append(",\"xmlDataLength\":").append(f.getXmlDataLength() != null ? f.getXmlDataLength() : "null")
                .append(",\"isRequired\":\"").append(escapeJson(f.getIsRequired())).append("\"")
                .append(",\"sortOrder\":\"").append(escapeJson(f.getSortOrder())).append("\"")
                .append(",\"level\":").append(f.getLevel())
                .append(",\"sourceTableId\":").append(f.getSourceTableId() != null ? f.getSourceTableId() : "null")
                .append(",\"description\":\"").append(escapeJson(f.getDescription())).append("\"")
                .append("}");
        }
        json.append("]}");

        ApiDesignVersion snapshot = new ApiDesignVersion();
        snapshot.setApiDesignId(designId);
        snapshot.setVersion(version);
        snapshot.setSnapshotJson(json.toString());
        snapshot.setCreatedTime(LocalDateTime.now());
        versionMapper.insert(snapshot);
    }

    private String escapeJson(String s) {
        if (s == null) return "";
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }

    // ==================== 版本管理 ====================

    @Override
    public List<ApiDesignVersion> getVersions(Long designId) {
        return versionMapper.selectList(
                new LambdaQueryWrapper<ApiDesignVersion>()
                        .eq(ApiDesignVersion::getApiDesignId, designId)
                        .orderByDesc(ApiDesignVersion::getCreatedTime));
    }

    @Override
    public ApiDesignVersion getVersionDetail(Long versionId) {
        return versionMapper.selectById(versionId);
    }

    @Override
    public Map<String, Object> diffVersions(Long designId, Long versionId1, Long versionId2) {
        ApiDesignVersion v1 = versionMapper.selectById(versionId1);
        ApiDesignVersion v2 = versionMapper.selectById(versionId2);
        if (v1 == null || v2 == null) {
            throw new BusinessException("版本不存在");
        }

        Map<String, Object> result = new LinkedHashMap<>();
        Map<String, Object> info1 = new LinkedHashMap<>();
        info1.put("id", v1.getId());
        info1.put("version", v1.getVersion());
        Map<String, Object> info2 = new LinkedHashMap<>();
        info2.put("id", v2.getId());
        info2.put("version", v2.getVersion());
        result.put("version1", info1);
        result.put("version2", info2);

        boolean changed = !Objects.equals(v1.getSnapshotJson(), v2.getSnapshotJson());
        result.put("changed", changed);
        result.put("snapshot1", v1.getSnapshotJson());
        result.put("snapshot2", v2.getSnapshotJson());

        // 字段级 diff（F5: 前端期望 added/removed/modified）
        List<Map<String, Object>> fields1 = parseSnapshotFields(v1.getSnapshotJson());
        List<Map<String, Object>> fields2 = parseSnapshotFields(v2.getSnapshotJson());
        result.put("added", diffAdded(fields1, fields2));
        result.put("removed", diffRemoved(fields1, fields2));
        result.put("modified", diffModified(fields1, fields2));

        return result;
    }

    /** 解析快照 JSON 的 fields 数组 */
    @SuppressWarnings("unchecked")
    private List<Map<String, Object>> parseSnapshotFields(String snapshotJson) {
        List<Map<String, Object>> fields = new ArrayList<>();
        if (!StringUtils.hasText(snapshotJson)) return fields;
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            Map<String, Object> data = mapper.readValue(snapshotJson, Map.class);
            Object f = data.get("fields");
            if (f instanceof List) {
                fields = (List<Map<String, Object>>) f;
            }
        } catch (Exception e) {
            log.warn("解析快照字段失败: {}", e.getMessage());
        }
        return fields;
    }

    /** v2 有而 v1 没有的字段 */
    private List<Map<String, Object>> diffAdded(List<Map<String, Object>> fields1, List<Map<String, Object>> fields2) {
        List<Map<String, Object>> added = new ArrayList<>();
        Set<String> keys1 = fields1.stream()
                .map(f -> String.valueOf(f.get("fieldEnName")) + "#" + f.get("messageType"))
                .collect(Collectors.toSet());
        for (Map<String, Object> f : fields2) {
            String key = String.valueOf(f.get("fieldEnName")) + "#" + f.get("messageType");
            if (!keys1.contains(key)) {
                added.add(f);
            }
        }
        return added;
    }

    /** v1 有而 v2 没有的字段 */
    private List<Map<String, Object>> diffRemoved(List<Map<String, Object>> fields1, List<Map<String, Object>> fields2) {
        List<Map<String, Object>> removed = new ArrayList<>();
        Set<String> keys2 = fields2.stream()
                .map(f -> String.valueOf(f.get("fieldEnName")) + "#" + f.get("messageType"))
                .collect(Collectors.toSet());
        for (Map<String, Object> f : fields1) {
            String key = String.valueOf(f.get("fieldEnName")) + "#" + f.get("messageType");
            if (!keys2.contains(key)) {
                removed.add(f);
            }
        }
        return removed;
    }

    /** 两个版本都存在但属性不同的字段 */
    private List<Map<String, Object>> diffModified(List<Map<String, Object>> fields1, List<Map<String, Object>> fields2) {
        List<Map<String, Object>> modified = new ArrayList<>();
        Map<String, Map<String, Object>> map2 = new LinkedHashMap<>();
        for (Map<String, Object> f : fields2) {
            map2.put(String.valueOf(f.get("fieldEnName")) + "#" + f.get("messageType"), f);
        }
        for (Map<String, Object> f1 : fields1) {
            String key = String.valueOf(f1.get("fieldEnName")) + "#" + f1.get("messageType");
            Map<String, Object> f2 = map2.get(key);
            if (f2 != null && !Objects.equals(f1, f2)) {
                Map<String, Object> m = new LinkedHashMap<>();
                m.put("fieldEnName", f1.get("fieldEnName"));
                m.put("fieldCnName", f1.get("fieldCnName"));
                m.put("before", f1);
                m.put("after", f2);
                modified.add(m);
            }
        }
        return modified;
    }

    @Override
    @Transactional
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "回滚")
    public ApiDesign rollbackToVersion(Long designId, Long versionId) {
        ApiDesign design = baseMapper.selectById(designId);
        if (design == null) {
            throw new BusinessException("接口设计不存在");
        }
        ApiDesignVersion version = versionMapper.selectById(versionId);
        if (version == null || !version.getApiDesignId().equals(designId)) {
            throw new BusinessException("版本不存在或不属于该接口");
        }

        // 删除当前报文字段
        fieldMapper.delete(new LambdaQueryWrapper<ApiMessageField>()
                .eq(ApiMessageField::getApiDesignId, designId));

        // 从快照 JSON 恢复
        String snapshot = version.getSnapshotJson();
        if (StringUtils.hasText(snapshot)) {
            restoreFromSnapshot(designId, snapshot);
        }

        // 生成新版本号
        String newVersion = computeNextVersion(designId);
        design.setVersion(newVersion);
        design.setStatus("DRAFT");
        design.setUpdatedTime(LocalDateTime.now());
        baseMapper.updateById(design);

        log.info("版本回滚: 接口 {} (ID={}) 回滚至版本 {}, 新版本 {}",
                design.getServiceCode(), designId, version.getVersion(), newVersion);

        return design;
    }

    private void restoreFromSnapshot(Long designId, String snapshotJson) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            @SuppressWarnings("unchecked")
            java.util.Map<String, Object> data = mapper.readValue(snapshotJson, java.util.Map.class);
            @SuppressWarnings("unchecked")
            java.util.List<java.util.Map<String, Object>> fields =
                (java.util.List<java.util.Map<String, Object>>) data.get("fields");
            if (fields != null) {
                // id 映射: 旧快照 id → 新插入 id（修复 F2: 子字段 parentId 断链）
                java.util.Map<Long, Long> idMapping = new java.util.HashMap<>();
                for (java.util.Map<String, Object> f : fields) {
                    ApiMessageField mf = new ApiMessageField();
                    mf.setApiDesignId(designId);
                    Object parentIdObj = f.get("parentId");
                    Long oldParentId = parentIdObj != null && !"null".equals(String.valueOf(parentIdObj))
                        ? ((Number) parentIdObj).longValue() : null;
                    // 父节点 id 已在本次恢复中重新生成 → 映射到新 id
                    mf.setParentId(oldParentId != null ? idMapping.get(oldParentId) : null);
                    mf.setMessageType((String) f.get("messageType"));
                    mf.setFieldType((String) f.get("fieldType"));
                    mf.setItemCode((String) f.get("itemCode"));
                    mf.setFieldEnName((String) f.get("fieldEnName"));
                    mf.setFieldCnName((String) f.get("fieldCnName"));
                    mf.setXmlDataType((String) f.get("xmlDataType"));
                    mf.setXmlDataLength(f.get("xmlDataLength") != null ? ((Number) f.get("xmlDataLength")).intValue() : null);
                    mf.setIsRequired((String) f.get("isRequired"));
                    mf.setSortOrder(f.get("sortOrder") != null ? String.valueOf(f.get("sortOrder")) : "1");
                    mf.setLevel(f.get("level") != null ? ((Number) f.get("level")).intValue() : 0);
                    fieldMapper.insert(mf);
                    // 记录旧 id → 新 id（用于后续子字段的 parentId 映射）
                    Object oldIdObj = f.get("id");
                    if (oldIdObj != null) {
                        idMapping.put(((Number) oldIdObj).longValue(), mf.getId());
                    }
                }
            }
        } catch (Exception e) {
            log.error("从快照恢复报文字段失败, designId={}", designId, e);
            throw new BusinessException("快照数据解析失败: " + e.getMessage());
        }
    }

    @Override
    public String generateDDL(Long designId, String dbType) {
        // 接口设计不生成 DDL — 留空或返回提示
        return "-- 接口设计无 DDL。DDL 生成仅适用于数据库表设计。";
    }

    // ==================== Excel 导出 ====================

    @Override
    @com.ccb.slogan.annotation.OperationLog(targetType = "API", operationType = "导出")
    public void exportToExcel(Long id, javax.servlet.http.HttpServletResponse response) throws java.io.IOException {
        ApiDesign design = baseMapper.selectById(id);
        if (design == null) {
            response.sendError(404, "接口设计不存在");
            return;
        }
        List<ApiMessageField> reqFields = getFields(id, "REQUEST");
        List<ApiMessageField> respFields = getFields(id, "RESPONSE");

        String fileName = java.net.URLEncoder.encode(design.getServiceEnName() + "_导出.xlsx", "UTF-8");
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setHeader("Content-Disposition", "attachment; filename*=UTF-8''" + fileName);

        org.apache.poi.ss.usermodel.Workbook workbook = new org.apache.poi.xssf.usermodel.XSSFWorkbook();
        try {
            org.apache.poi.ss.usermodel.Sheet sheet = workbook.createSheet("联机服务接口");

            // 标题行
            org.apache.poi.ss.usermodel.Row titleRow = sheet.createRow(0);
            titleRow.createCell(0).setCellValue("服务基本信息");
            titleRow.createCell(1).setCellValue("服务码: " + (design.getServiceCode() != null ? design.getServiceCode() : ""));
            titleRow.createCell(2).setCellValue("服务名称: " + (design.getServiceCnName() != null ? design.getServiceCnName() : ""));

            // 基本信息行
            String[] basicLabels = {"服务版本", "所属组件", "服务类别", "通讯协议", "服务优先级",
                    "服务流量控制", "是否可冲正", "服务可用状态", "服务信息描述"};
            String[] basicValues = {design.getServiceVersion(), design.getComponentCode(),
                    design.getServiceCategory(), design.getProtocol(),
                    design.getPriority() != null ? String.valueOf(design.getPriority()) : "",
                    design.getFlowControl() != null ? String.valueOf(design.getFlowControl()) : "",
                    design.getReversible(), design.getAvailable(), design.getDescription()};

            for (int i = 0; i < basicLabels.length; i++) {
                org.apache.poi.ss.usermodel.Row row = sheet.createRow(1 + i);
                row.createCell(0).setCellValue(basicLabels[i]);
                row.createCell(1).setCellValue(basicValues[i] != null ? basicValues[i] : "");
            }

            // 请求报文表头
            int reqStart = 1 + basicLabels.length + 1;
            org.apache.poi.ss.usermodel.Row reqHeader = sheet.createRow(reqStart);
            reqHeader.createCell(0).setCellValue("请求报文");
            org.apache.poi.ss.usermodel.Row reqCols = sheet.createRow(reqStart + 1);
            String[] fieldHeaders = {"栏位项目名称", "中文名称", "数据项编号", "字段类型", "报文数据类型", "长度", "是否必须"};
            for (int i = 0; i < fieldHeaders.length; i++) {
                reqCols.createCell(i).setCellValue(fieldHeaders[i]);
            }

            // 请求报文字段
            int rowIdx = reqStart + 2;
            for (ApiMessageField f : reqFields) {
                org.apache.poi.ss.usermodel.Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(f.getFieldEnName() != null ? f.getFieldEnName() : "");
                r.createCell(1).setCellValue(f.getFieldCnName() != null ? f.getFieldCnName() : "");
                r.createCell(2).setCellValue(f.getItemCode() != null ? f.getItemCode() : "");
                r.createCell(3).setCellValue(f.getFieldType() != null ? f.getFieldType() : "");
                r.createCell(4).setCellValue(f.getXmlDataType() != null ? f.getXmlDataType() : "");
                r.createCell(5).setCellValue(f.getXmlDataLength() != null ? String.valueOf(f.getXmlDataLength()) : "");
                r.createCell(6).setCellValue("Y".equals(f.getIsRequired()) ? "是" : "否");
            }

            // 响应报文
            int respStart = rowIdx + 1;
            org.apache.poi.ss.usermodel.Row respHeader = sheet.createRow(respStart);
            respHeader.createCell(0).setCellValue("响应报文");
            org.apache.poi.ss.usermodel.Row respCols = sheet.createRow(respStart + 1);
            for (int i = 0; i < fieldHeaders.length; i++) {
                respCols.createCell(i).setCellValue(fieldHeaders[i]);
            }

            rowIdx = respStart + 2;
            for (ApiMessageField f : respFields) {
                org.apache.poi.ss.usermodel.Row r = sheet.createRow(rowIdx++);
                r.createCell(0).setCellValue(f.getFieldEnName() != null ? f.getFieldEnName() : "");
                r.createCell(1).setCellValue(f.getFieldCnName() != null ? f.getFieldCnName() : "");
                r.createCell(2).setCellValue(f.getItemCode() != null ? f.getItemCode() : "");
                r.createCell(3).setCellValue(f.getFieldType() != null ? f.getFieldType() : "");
                r.createCell(4).setCellValue(f.getXmlDataType() != null ? f.getXmlDataType() : "");
                r.createCell(5).setCellValue(f.getXmlDataLength() != null ? String.valueOf(f.getXmlDataLength()) : "");
                r.createCell(6).setCellValue("Y".equals(f.getIsRequired()) ? "是" : "否");
            }

            workbook.write(response.getOutputStream());
        } finally {
            workbook.close();
        }
    }
}
