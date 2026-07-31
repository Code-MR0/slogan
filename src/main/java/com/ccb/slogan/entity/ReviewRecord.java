package com.ccb.slogan.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.Setter;

/**
 * <p>
 * 审核记录
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
@Getter
@Setter
@TableName("review_record")
public class ReviewRecord implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    /**
     * 审核对象类型(TABLE/API)
     */
    @TableField("target_type")
    private String targetType;

    /**
     * 审核对象ID
     */
    @TableField("target_id")
    private Long targetId;

    /**
     * 审核人ID
     */
    @TableField("reviewer_id")
    private Long reviewerId;

    /**
     * 审核结果(PASS/REJECT)
     */
    @TableField("review_result")
    private String reviewResult;

    /**
     * 审核意见
     */
    @TableField("review_comment")
    private String reviewComment;

    /**
     * 审核时间
     */
    @TableField("reviewed_time")
    private LocalDateTime reviewedTime;
}
