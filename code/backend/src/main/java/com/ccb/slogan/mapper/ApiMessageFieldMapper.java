package com.ccb.slogan.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.ccb.slogan.entity.ApiMessageField;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface ApiMessageFieldMapper extends BaseMapper<ApiMessageField> {

    /**
     * 查询指定接口的报文树（按 messageType 筛选，按 sortOrder 排序）
     */
    List<ApiMessageField> selectByDesignIdAndType(@Param("designId") Long designId,
                                                  @Param("messageType") String messageType);

    /**
     * 查询指定父字段下的最大 sort_order（用于新增子字段时计算排序号）
     */
    Integer selectMaxSortOrder(@Param("designId") Long designId,
                               @Param("parentId") Long parentId);
}
