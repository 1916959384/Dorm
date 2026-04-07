package com.sxgc.dormrepair.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.dto.CreateRepairRequest;
import com.sxgc.dormrepair.dto.ReviewRequest;
import com.sxgc.dormrepair.entity.Dormitory;
import com.sxgc.dormrepair.entity.RepairRequest;
import com.sxgc.dormrepair.mapper.DormitoryMapper;
import com.sxgc.dormrepair.security.LoginUserPrincipal;
import com.sxgc.dormrepair.security.SecurityUtil;
import com.sxgc.dormrepair.service.RepairService;
import java.util.List;
import javax.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@PreAuthorize("hasRole('STUDENT')")
public class StudentController {
    private final RepairService repairService;
    private final DormitoryMapper dormitoryMapper;

    public StudentController(RepairService repairService, DormitoryMapper dormitoryMapper) {
        this.repairService = repairService;
        this.dormitoryMapper = dormitoryMapper;
    }

    @GetMapping("/dormitory/list")
    public ApiResponse<List<Dormitory>> dormitoryList() {
        return ApiResponse.ok(dormitoryMapper.selectList(new LambdaQueryWrapper<Dormitory>().orderByAsc(Dormitory::getId)));
    }

    @PostMapping("/repair/create")
    public ApiResponse<Void> create(@Valid @RequestBody CreateRepairRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.createRepair(user.getId(), request);
        return ApiResponse.ok("提交成功", null);
    }

    @GetMapping("/repair/list")
    public ApiResponse<List<RepairRequest>> list() {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        return ApiResponse.ok(repairService.listStudentRepairs(user.getId()));
    }

    @PostMapping("/repair/review")
    public ApiResponse<Void> review(@Valid @RequestBody ReviewRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.review(user.getId(), request);
        return ApiResponse.ok("评价成功", null);
    }
}
