package com.sxgc.dormrepair.controller;

import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.dto.CompleteRepairRequest;
import com.sxgc.dormrepair.dto.TakeOrderRequest;
import com.sxgc.dormrepair.entity.RepairFlowLog;
import com.sxgc.dormrepair.entity.RepairRequest;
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
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/repairman")
@PreAuthorize("hasRole('REPAIRMAN')")
public class RepairmanController {
    private final RepairService repairService;

    public RepairmanController(RepairService repairService) {
        this.repairService = repairService;
    }

    @GetMapping("/order/list")
    public ApiResponse<List<RepairRequest>> list() {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        return ApiResponse.ok(repairService.listRepairmanOrders(user.getId()));
    }

    @GetMapping("/order/pending")
    public ApiResponse<List<RepairRequest>> pending() {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        return ApiResponse.ok(repairService.listRepairmanByStatus(user.getId(), "PENDING_REPAIR"));
    }

    @GetMapping("/order/processing")
    public ApiResponse<List<RepairRequest>> processing() {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        return ApiResponse.ok(repairService.listRepairmanByStatus(user.getId(), "IN_PROGRESS"));
    }

    @GetMapping("/order/completed")
    public ApiResponse<List<RepairRequest>> completed() {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        return ApiResponse.ok(repairService.listRepairmanByStatus(user.getId(), "COMPLETED"));
    }

    @GetMapping("/order/flow")
    public ApiResponse<List<RepairFlowLog>> flow(@RequestParam(value = "requestId", required = false) Long requestId) {
        return ApiResponse.ok(repairService.listFlowLogs(requestId));
    }

    @PostMapping("/order/take")
    public ApiResponse<Void> take(@Valid @RequestBody TakeOrderRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.takeOrder(user.getId(), request.getRequestId());
        return ApiResponse.ok("接单成功", null);
    }

    @PostMapping("/order/complete")
    public ApiResponse<Void> complete(@Valid @RequestBody CompleteRepairRequest request) {
        LoginUserPrincipal user = SecurityUtil.currentUser();
        repairService.completeRepair(user.getId(), request);
        return ApiResponse.ok("完工成功", null);
    }
}
