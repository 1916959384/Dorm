package com.sxgc.dormrepair.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.entity.Dormitory;
import com.sxgc.dormrepair.mapper.DormitoryMapper;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/common")
public class CommonController {
    private final DormitoryMapper dormitoryMapper;

    public CommonController(DormitoryMapper dormitoryMapper) {
        this.dormitoryMapper = dormitoryMapper;
    }

    @GetMapping("/dormitory/list")
    public ApiResponse<List<Dormitory>> dormitoryList() {
        return ApiResponse.ok(
            dormitoryMapper.selectList(new LambdaQueryWrapper<Dormitory>().orderByAsc(Dormitory::getId))
        );
    }
}
