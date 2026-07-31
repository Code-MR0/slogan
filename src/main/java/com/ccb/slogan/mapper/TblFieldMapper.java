package com.ccb.slogan.mapper;

import com.ccb.slogan.entity.TblField;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

/**
 * <p>
 * 表字段 Mapper 接口
 * </p>
 *
 * @author slogan
 * @since 2026-07-31
 */
public interface TblFieldMapper extends BaseMapper<TblField> {

    @Select("SELECT COALESCE(MAX(sort_order), 0) FROM tbl_field WHERE table_design_id = #{designId}")
    Integer selectMaxSortOrder(@Param("designId") Long designId);
}
