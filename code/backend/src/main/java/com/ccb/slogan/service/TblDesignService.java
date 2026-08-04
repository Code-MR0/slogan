package com.ccb.slogan.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.ccb.slogan.dto.FieldRequest;
import com.ccb.slogan.dto.TableDesignRequest;
import com.ccb.slogan.dto.TableDesignUpdateRequest;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.entity.TblField;

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.List;

public interface TblDesignService extends IService<TblDesign> {

    /** 创建表设计（含首批字段） */
    TblDesign createDesign(TableDesignRequest request);

    /** 更新表基本信息 */
    TblDesign updateDesign(Long id, TableDesignUpdateRequest request);

    /** 带字段列表的查询 */
    TblDesign getDesignWithFields(Long id);

    /** 列表查询（含筛选）；pageNum/pageSize 为 null 时返回全量 List，否则返回 IPage */
    Object listDesigns(String keyword, String status, Integer pageNum, Integer pageSize);

    /** 批量添加字段 */
    List<TblField> addFields(Long designId, List<FieldRequest> fields);

    /** 更新字段 */
    TblField updateField(Long designId, Long fieldId, FieldRequest request);

    /** 删除字段 */
    void deleteField(Long designId, Long fieldId);

    /** 上移/下移字段 */
    void moveField(Long designId, Long fieldId, String direction);

    /** 生成 DDL */
    String generateDDL(Long designId, String dbType);

    /** 获取表的字段列表 */
    List<TblField> getFields(Long designId);

    /** 提交审核（DRAFT/REJECTED → PENDING） */
    TblDesign submitForReview(Long designId);

    /** Excel 导出表设计（双 Sheet：库结构 + 表结构） */
    void exportToExcel(Long id, HttpServletResponse response) throws IOException;
}
