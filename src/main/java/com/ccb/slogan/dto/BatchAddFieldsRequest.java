package com.ccb.slogan.dto;

import lombok.Data;

import javax.validation.constraints.NotEmpty;
import java.util.List;

@Data
public class BatchAddFieldsRequest {

    @NotEmpty(message = "字段列表不能为空")
    private List<FieldRequest> fields;
}
