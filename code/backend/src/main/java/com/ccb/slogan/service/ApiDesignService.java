package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.dto.ApiDesignRequest;
import com.ccb.slogan.dto.ApiDesignUpdateRequest;
import com.ccb.slogan.dto.MessageFieldRequest;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.ApiDesignVersion;
import com.ccb.slogan.entity.ApiMessageField;

import java.util.List;
import java.util.Map;

public interface ApiDesignService extends IService<ApiDesign> {

    // --- CRUD ---
    ApiDesign createDesign(ApiDesignRequest request);
    ApiDesign updateDesign(Long id, ApiDesignUpdateRequest request);
    ApiDesign getDesignWithFields(Long id);

    /** 列表查询（含筛选）；pageNum/pageSize 为 null 时返回全量 List，否则返回 IPage */
    Object listDesigns(String keyword, String status, Integer pageNum, Integer pageSize);

    // --- 报文树管理 ---
    List<ApiMessageField> addFields(Long designId, List<MessageFieldRequest> fields);
    ApiMessageField updateField(Long designId, Long fieldId, MessageFieldRequest request);
    void deleteField(Long designId, Long fieldId);
    void moveField(Long designId, Long fieldId, String direction);
    List<ApiMessageField> getFields(Long designId, String messageType);

    // --- 审核流程 ---
    ApiDesign submitForReview(Long designId);
    ApiDesign approveDesign(Long designId, String reviewComment);
    ApiDesign rejectDesign(Long designId, String reviewComment);

    // --- 报文树工具 ---
    List<Map<String, Object>> buildFieldTree(List<ApiMessageField> flatFields);

    // --- DDL生成 ---
    String generateDDL(Long designId, String dbType);

    /** Excel 导出接口设计（1 个 Sheet：联机服务接口） */
    void exportToExcel(Long id, javax.servlet.http.HttpServletResponse response) throws java.io.IOException;

    // --- 版本管理 ---
    List<ApiDesignVersion> getVersions(Long designId);
    ApiDesignVersion getVersionDetail(Long versionId);
    Map<String, Object> diffVersions(Long designId, Long versionId1, Long versionId2);
    ApiDesign rollbackToVersion(Long designId, Long versionId);
}
