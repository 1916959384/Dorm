package com.sxgc.dormrepair.controller;

import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.dto.AssignRepairRequest;
import com.sxgc.dormrepair.dto.AuditRepairRequest;
import com.sxgc.dormrepair.entity.RepairRequest;
import com.sxgc.dormrepair.entity.SysUser;
import com.sxgc.dormrepair.mapper.SysUserMapper;
import com.sxgc.dormrepair.security.LoginUserPrincipal;
import com.sxgc.dormrepair.security.SecurityUtil;
import com.sxgc.dormrepair.service.RepairService;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/dorm-manager")
@PreAuthorize("hasRole('DORM_MANAGER')")
public class DormManagerController {
    private final RepairService repairService;
    private final SysUserMapper sysUserMapper;

    public DormManagerController(RepairService repairService, SysUserMapper sysUserMapper) {
        this.repairService = repairService;
        this.sysUserMapper = sysUserMapper;
    }

    @GetMapping("/repair/list")
    public ApiResponse<List<RepairRequest>> list() {
        return ApiResponse.ok(repairService.listAllRepairs());
    }

    @GetMapping("/repair/pending-review")
    public ApiResponse<List<RepairRequest>> pendingReview() {
        return ApiResponse.ok(repairService.listByStatus("PENDING_REVIEW"));
    }

    @GetMapping("/repair/pending-assign")
    public ApiResponse<List<RepairRequest>> pendingAssign() {
        return ApiResponse.ok(repairService.listByStatus("PENDING_REPAIR"));
    }

    @GetMapping("/repair/history")
    public ApiResponse<List<RepairRequest>> history() {
        return ApiResponse.ok(repairService.listDormManagerHistory());
    }

    @GetMapping("/stats")
    public ApiResponse<Map<String, Object>> stats() {
        Map<String, Object> data = new HashMap<>();
        data.put("statusStats", repairService.countByStatus());
        data.put("typeStats", repairService.countByType());
        data.put("buildingStats", repairService.countByBuilding());
        return ApiResponse.ok(data);
    }

    @PostMapping("/repair/audit")
    public ApiResponse<Void> audit(@RequestBody AuditRepairRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.auditRepair(user.getId(), request);
        return ApiResponse.ok("审核完成", null);
    }

    @GetMapping("/repairman/list")
    public ApiResponse<List<SysUser>> repairmanList() {
        return ApiResponse.ok(
            sysUserMapper.selectList(
                new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getRole, "REPAIRMAN")
            )
        );
    }

    @PostMapping("/repair/assign")
    public ApiResponse<Void> assign(@RequestBody AssignRepairRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.assignRepair(user.getId(), request);
        return ApiResponse.ok("派工成功", null);
    }
}
