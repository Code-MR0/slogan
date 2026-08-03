package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("api_design")
public class ApiDesign {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 服务码(9位,唯一) */
    private String serviceCode;

    /** 服务中文名称 */
    private String serviceCnName;

    /** 服务英文名称 */
    private String serviceEnName;

    /** 服务版本 */
    private String serviceVersion;

    /** 所属组件 */
    private String componentCode;

    /** 所属系统 */
    private String systemId;

    /** 服务类别 */
    private String serviceCategory;

    /** 通讯协议 */
    private String protocol;

    /** 服务优先级 */
    private Integer priority;

    /** 服务流量控制 */
    private Integer flowControl;

    /** 是否可冲正 */
    private String reversible;

    /** 服务可用状态 */
    private String available;

    /** 服务信息描述 */
    private String description;

    /** 状态: DRAFT/PENDING/PUBLISHED/REJECTED */
    private String status;

    /** 版本号 */
    private String version;

    /** 创建人ID */
    private Long creatorId;

    /** 创建时间 */
    private LocalDateTime createdTime;

    /** 更新时间 */
    private LocalDateTime updatedTime;
}
