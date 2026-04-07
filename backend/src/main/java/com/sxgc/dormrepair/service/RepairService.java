package com.sxgc.dormrepair.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sxgc.dormrepair.common.BizException;
import com.sxgc.dormrepair.domain.RepairStatus;
import com.sxgc.dormrepair.dto.AssignRepairRequest;
import com.sxgc.dormrepair.dto.AuditRepairRequest;
import com.sxgc.dormrepair.dto.CompleteRepairRequest;
import com.sxgc.dormrepair.dto.CreateRepairRequest;
import com.sxgc.dormrepair.dto.ReviewRequest;
import com.sxgc.dormrepair.entity.Dormitory;
import com.sxgc.dormrepair.entity.RepairFlowLog;
import com.sxgc.dormrepair.entity.RepairOrder;
import com.sxgc.dormrepair.entity.RepairRequest;
import com.sxgc.dormrepair.entity.RepairReview;
import com.sxgc.dormrepair.entity.SysUser;
import com.sxgc.dormrepair.mapper.DormitoryMapper;
import com.sxgc.dormrepair.mapper.RepairFlowLogMapper;
import com.sxgc.dormrepair.mapper.RepairOrderMapper;
import com.sxgc.dormrepair.mapper.RepairRequestMapper;
import com.sxgc.dormrepair.mapper.RepairReviewMapper;
import com.sxgc.dormrepair.mapper.SysUserMapper;
import java.util.Collections;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class RepairService {
    private final RepairRequestMapper repairRequestMapper;
    private final RepairOrderMapper repairOrderMapper;
    private final RepairReviewMapper repairReviewMapper;
    private final RepairFlowLogMapper repairFlowLogMapper;
    private final DormitoryMapper dormitoryMapper;
    private final SysUserMapper sysUserMapper;

    public RepairService(
        RepairRequestMapper repairRequestMapper,
        RepairOrderMapper repairOrderMapper,
        RepairReviewMapper repairReviewMapper,
        RepairFlowLogMapper repairFlowLogMapper,
        DormitoryMapper dormitoryMapper,
        SysUserMapper sysUserMapper
    ) {
        this.repairRequestMapper = repairRequestMapper;
        this.repairOrderMapper = repairOrderMapper;
        this.repairReviewMapper = repairReviewMapper;
        this.repairFlowLogMapper = repairFlowLogMapper;
        this.dormitoryMapper = dormitoryMapper;
        this.sysUserMapper = sysUserMapper;
    }

    @Transactional
    public void createRepair(Long studentId, CreateRepairRequest request) {
        Dormitory dormitory = dormitoryMapper.selectById(request.getDormId());
        if (dormitory == null) {
            throw new BizException("宿舍不存在");
        }
        RepairRequest repairRequest = new RepairRequest();
        repairRequest.setStudentId(studentId);
        repairRequest.setDormId(request.getDormId());
        repairRequest.setRepairType(request.getRepairType());
        repairRequest.setDescription(request.getDescription());
        repairRequest.setImageUrl(request.getImageUrl());
        repairRequest.setPhone(request.getPhone());
        repairRequest.setPriority("NORMAL");
        repairRequest.setStatus(RepairStatus.PENDING_REVIEW.name());
        repairRequest.setCreateTime(LocalDateTime.now());
        repairRequest.setUpdateTime(LocalDateTime.now());
        repairRequestMapper.insert(repairRequest);
        addFlow(repairRequest.getId(), "CREATE", studentId, "STUDENT", "学生提交报修");
    }

    public List<RepairRequest> listStudentRepairs(Long studentId) {
        return repairRequestMapper.selectList(
            new LambdaQueryWrapper<RepairRequest>()
                .eq(RepairRequest::getStudentId, studentId)
                .orderByDesc(RepairRequest::getCreateTime)
        );
    }

    public List<RepairRequest> listAllRepairs() {
        return repairRequestMapper.selectList(
            new LambdaQueryWrapper<RepairRequest>().orderByDesc(RepairRequest::getCreateTime)
        );
    }

    public List<RepairRequest> listByStatus(String status) {
        return repairRequestMapper.selectList(
            new LambdaQueryWrapper<RepairRequest>()
                .eq(RepairRequest::getStatus, status)
                .orderByDesc(RepairRequest::getCreateTime)
        );
    }

    public List<RepairRequest> listDormManagerHistory() {
        return repairRequestMapper.selectList(
            new LambdaQueryWrapper<RepairRequest>()
                .in(RepairRequest::getStatus, RepairStatus.COMPLETED.name(), RepairStatus.REVIEWED.name(), RepairStatus.REJECTED.name())
                .orderByDesc(RepairRequest::getUpdateTime)
        );
    }

    @Transactional
    public void auditRepair(Long managerId, AuditRepairRequest request) {
        RepairRequest repairRequest = requireRequest(request.getRequestId());
        if (!RepairStatus.PENDING_REVIEW.name().equals(repairRequest.getStatus())) {
            throw new BizException("当前状态不可审核");
        }
        if (Boolean.TRUE.equals(request.getApproved())) {
            repairRequest.setStatus(RepairStatus.PENDING_REPAIR.name());
            repairRequest.setRejectReason(null);
            addFlow(repairRequest.getId(), "AUDIT_PASS", managerId, "DORM_MANAGER", "审核通过");
        } else {
            repairRequest.setStatus(RepairStatus.REJECTED.name());
            repairRequest.setRejectReason(request.getRejectReason());
            addFlow(repairRequest.getId(), "AUDIT_REJECT", managerId, "DORM_MANAGER", request.getRejectReason());
        }
        repairRequest.setUpdateTime(LocalDateTime.now());
        repairRequestMapper.updateById(repairRequest);
    }

    @Transactional
    public void assignRepair(Long managerId, AssignRepairRequest request) {
        RepairRequest repairRequest = requireRequest(request.getRequestId());
        if (!RepairStatus.PENDING_REPAIR.name().equals(repairRequest.getStatus())) {
            throw new BizException("当前状态不可派工");
        }
        SysUser repairman = sysUserMapper.selectById(request.getRepairmanId());
        if (repairman == null || !"REPAIRMAN".equals(repairman.getRole())) {
            throw new BizException("维修人员不存在");
        }
        List<RepairOrder> existOrders = repairOrderMapper.selectList(
            new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getRequestId, request.getRequestId())
        );
        RepairOrder order;
        if (existOrders.isEmpty()) {
            order = new RepairOrder();
            order.setRequestId(request.getRequestId());
            order.setRepairmanId(request.getRepairmanId());
            order.setStatus(RepairStatus.PENDING_REPAIR.name());
            order.setAssignerId(managerId);
            order.setAssignTime(LocalDateTime.now());
            repairOrderMapper.insert(order);
        } else {
            order = existOrders.get(0);
            order.setRepairmanId(request.getRepairmanId());
            order.setStatus(RepairStatus.PENDING_REPAIR.name());
            order.setAssignerId(managerId);
            order.setAssignTime(LocalDateTime.now());
            order.setStartTime(null);
            order.setFinishTime(null);
            repairOrderMapper.updateById(order);
            if (existOrders.size() > 1) {
                List<Long> duplicatedIds = existOrders.stream().skip(1).map(RepairOrder::getId).collect(Collectors.toList());
                if (!duplicatedIds.isEmpty()) {
                    repairOrderMapper.deleteBatchIds(duplicatedIds);
                }
            }
        }
        addFlow(repairRequest.getId(), "ASSIGN", managerId, "DORM_MANAGER", "派工给维修员#" + request.getRepairmanId());
    }

    @Transactional
    public void takeOrder(Long repairmanId, Long requestId) {
        List<RepairOrder> orderList = repairOrderMapper.selectList(
            new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getRequestId, requestId)
                .eq(RepairOrder::getRepairmanId, repairmanId)
                .orderByDesc(RepairOrder::getId)
        );
        RepairOrder order = orderList.isEmpty() ? null : orderList.get(0);
        if (order == null) {
            throw new BizException("未找到你的派工单");
        }
        RepairRequest request = requireRequest(requestId);
        if (RepairStatus.IN_PROGRESS.name().equals(request.getStatus())) {
            return;
        }
        request.setStatus(RepairStatus.IN_PROGRESS.name());
        request.setUpdateTime(LocalDateTime.now());
        repairRequestMapper.updateById(request);
        order.setStatus(RepairStatus.IN_PROGRESS.name());
        order.setStartTime(LocalDateTime.now());
        repairOrderMapper.updateById(order);
        addFlow(requestId, "TAKE_ORDER", repairmanId, "REPAIRMAN", "维修员接单");
    }

    @Transactional
    public void completeRepair(Long repairmanId, CompleteRepairRequest request) {
        List<RepairOrder> orderList = repairOrderMapper.selectList(
            new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getRequestId, request.getRequestId())
                .eq(RepairOrder::getRepairmanId, repairmanId)
                .orderByDesc(RepairOrder::getId)
        );
        RepairOrder order = orderList.isEmpty() ? null : orderList.get(0);
        if (order == null) {
            throw new BizException("未找到你的工单");
        }
        RepairRequest repairRequest = requireRequest(request.getRequestId());
        repairRequest.setStatus(RepairStatus.COMPLETED.name());
        repairRequest.setResultNote(request.getResultNote());
        repairRequest.setUpdateTime(LocalDateTime.now());
        repairRequestMapper.updateById(repairRequest);
        order.setStatus(RepairStatus.COMPLETED.name());
        order.setFinishTime(LocalDateTime.now());
        order.setImageUrl(request.getImageUrl());
        repairOrderMapper.updateById(order);
        addFlow(repairRequest.getId(), "COMPLETE", repairmanId, "REPAIRMAN", request.getResultNote());
    }

    @Transactional
    public void review(Long studentId, ReviewRequest request) {
        RepairRequest repairRequest = requireRequest(request.getRequestId());
        if (!studentId.equals(repairRequest.getStudentId())) {
            throw new BizException("无权限评价");
        }
        if (!RepairStatus.COMPLETED.name().equals(repairRequest.getStatus())) {
            throw new BizException("仅已完成工单可评价");
        }
        RepairOrder order = repairOrderMapper.selectOne(
            new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getRequestId, request.getRequestId())
        );
        if (order == null) {
            throw new BizException("工单不存在");
        }
        RepairReview review = new RepairReview();
        review.setOrderId(order.getId());
        review.setScore(request.getScore());
        review.setComment(request.getComment());
        review.setCreateTime(LocalDateTime.now());
        repairReviewMapper.insert(review);
        repairRequest.setStatus(RepairStatus.REVIEWED.name());
        repairRequest.setUpdateTime(LocalDateTime.now());
        repairRequestMapper.updateById(repairRequest);
        addFlow(repairRequest.getId(), "REVIEW", studentId, "STUDENT", request.getComment());
    }

    public List<RepairRequest> listRepairmanOrders(Long repairmanId) {
        List<RepairOrder> orders = repairOrderMapper.selectList(
            new LambdaQueryWrapper<RepairOrder>().eq(RepairOrder::getRepairmanId, repairmanId)
        );
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> requestIds = orders.stream().map(RepairOrder::getRequestId).collect(Collectors.toList());
        return repairRequestMapper.selectBatchIds(requestIds);
    }

    public List<RepairRequest> listRepairmanByStatus(Long repairmanId, String status) {
        List<RepairOrder> orders = repairOrderMapper.selectList(
            new LambdaQueryWrapper<RepairOrder>()
                .eq(RepairOrder::getRepairmanId, repairmanId)
                .eq(RepairOrder::getStatus, status)
                .orderByDesc(RepairOrder::getAssignTime)
        );
        if (orders.isEmpty()) {
            return Collections.emptyList();
        }
        List<Long> requestIds = orders.stream().map(RepairOrder::getRequestId).collect(Collectors.toList());
        return repairRequestMapper.selectBatchIds(requestIds);
    }

    public List<RepairFlowLog> listFlowLogs(Long requestId) {
        return repairFlowLogMapper.selectList(
            new LambdaQueryWrapper<RepairFlowLog>()
                .eq(requestId != null, RepairFlowLog::getRequestId, requestId)
                .orderByDesc(RepairFlowLog::getCreateTime)
        );
    }

    public Map<String, Long> countByStatus() {
        List<RepairRequest> list = repairRequestMapper.selectList(null);
        return list.stream().collect(Collectors.groupingBy(RepairRequest::getStatus, Collectors.counting()));
    }

    public Map<String, Long> countByType() {
        List<RepairRequest> list = repairRequestMapper.selectList(null);
        return list.stream().collect(Collectors.groupingBy(RepairRequest::getRepairType, Collectors.counting()));
    }

    public Map<String, Long> countByBuilding() {
        List<RepairRequest> list = repairRequestMapper.selectList(null);
        Map<Long, Dormitory> dormitoryMap = dormitoryMapper.selectList(null)
            .stream()
            .collect(Collectors.toMap(Dormitory::getId, d -> d));
        return list.stream().collect(Collectors.groupingBy(r -> {
            Dormitory dormitory = dormitoryMap.get(r.getDormId());
            return dormitory == null ? "未知宿舍" : dormitory.getBuilding();
        }, Collectors.counting()));
    }

    private RepairRequest requireRequest(Long requestId) {
        RepairRequest request = repairRequestMapper.selectById(requestId);
        if (request == null) {
            throw new BizException("报修单不存在");
        }
        return request;
    }

    private void addFlow(Long requestId, String action, Long operatorId, String role, String remark) {
        RepairFlowLog log = new RepairFlowLog();
        log.setRequestId(requestId);
        log.setAction(action);
        log.setOperatorId(operatorId);
        log.setOperatorRole(role);
        log.setRemark(remark);
        log.setCreateTime(LocalDateTime.now());
        repairFlowLogMapper.insert(log);
    }
}
