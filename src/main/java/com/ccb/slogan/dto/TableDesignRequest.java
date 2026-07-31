package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import java.util.List;

@Data
public class TableDesignRequest {

    @NotBlank(message = "库表编号不能为空")
    private String tableCode;

    private String schemaName;

    @NotBlank(message = "表英文名不能为空")
    private String tableEnName;

    @NotBlank(message = "表中文名不能为空")
    private String tableCnName;

    @NotBlank(message = "数据库类型不能为空")
    private String dbType;

    private String tableComment;

    /** 新建时附带的首批字段 */
    private List<FieldRequest> fields;
}
