package com.ccb.slogan.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.ccb.slogan.common.Result;
import com.ccb.slogan.entity.ApiDesign;
import com.ccb.slogan.entity.TblDesign;
import com.ccb.slogan.mapper.ApiDesignMapper;
import com.ccb.slogan.mapper.StdDataItemMapper;
import com.ccb.slogan.mapper.TblDesignMapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Api(tags = "工作台")
@RestController
@RequestMapping("/api/home")
@RequiredArgsConstructor
public class HomeController {

    private final StdDataItemMapper stdDataItemMapper;
    private final TblDesignMapper tblDesignMapper;
    private final ApiDesignMapper apiDesignMapper;

    @ApiOperation("获取工作台统计数据")
    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("dataItems", stdDataItemMapper.selectCount(null));
        data.put("tables", tblDesignMapper.selectCount(null));
        data.put("pending", tblDesignMapper.selectCount(
                new LambdaQueryWrapper<TblDesign>().eq(TblDesign::getStatus, "PENDING")
        ));
        data.put("apis", apiDesignMapper.selectCount(null));
        data.put("pendingApis", apiDesignMapper.selectCount(
                new LambdaQueryWrapper<ApiDesign>().eq(ApiDesign::getStatus, "PENDING")));
        return Result.success(data);
    }
}
