package com.sxgc.dormrepair.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sxgc.dormrepair.common.ApiResponse;
import com.sxgc.dormrepair.common.BizException;
import com.sxgc.dormrepair.dto.AssignDormManagerRequest;
import com.sxgc.dormrepair.dto.SaveDormitoryRequest;
import com.sxgc.dormrepair.dto.SaveUserRequest;
import com.sxgc.dormrepair.entity.Dormitory;
import com.sxgc.dormrepair.entity.RepairFlowLog;
import com.sxgc.dormrepair.entity.RepairRequest;
import com.sxgc.dormrepair.entity.SysUser;
import com.sxgc.dormrepair.mapper.DormitoryMapper;
import com.sxgc.dormrepair.mapper.SysUserMapper;
import com.sxgc.dormrepair.service.RepairService;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {
    private final RepairService repairService;
    private final SysUserMapper sysUserMapper;
    private final DormitoryMapper dormitoryMapper;
    private final PasswordEncoder passwordEncoder;

    public AdminController(
        RepairService repairService,
        SysUserMapper sysUserMapper,
        DormitoryMapper dormitoryMapper,
        PasswordEncoder passwordEncoder
    ) {
        this.repairService = repairService;
        this.sysUserMapper = sysUserMapper;
        this.dormitoryMapper = dormitoryMapper;
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping("/stats/overview")
    public ApiResponse<Map<String, Object>> overview() {
        Map<String, Object> data = new HashMap<>();
        data.put("statusStats", repairService.countByStatus());
        data.put("typeStats", repairService.countByType());
        data.put("buildingStats", repairService.countByBuilding());
        data.put("userCount", sysUserMapper.selectCount(new LambdaQueryWrapper<>()));
        return ApiResponse.ok(data);
    }

    @GetMapping("/users")
    public ApiResponse<List<SysUser>> users() {
        return ApiResponse.ok(
            sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>().orderByDesc(SysUser::getId)
            )
        );
    }

    @PostMapping("/users")
    public ApiResponse<Void> createUser(@Valid @RequestBody SaveUserRequest request) {
        SysUser existed = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        if (existed != null) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword() == null ? "123456" : request.getPassword()));
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        user.setAccountStatus(request.getAccountStatus() == null ? "ACTIVE" : request.getAccountStatus());
        user.setCreateTime(LocalDateTime.now());
        sysUserMapper.insert(user);
        return ApiResponse.ok("新增成功", null);
    }

    @PutMapping("/users/{id}")
    public ApiResponse<Void> updateUser(@PathVariable("id") Long id, @Valid @RequestBody SaveUserRequest request) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            throw new BizException("用户不存在");
        }
        user.setUsername(request.getUsername());
        user.setRole(request.getRole());
        user.setPhone(request.getPhone());
        user.setAccountStatus(request.getAccountStatus() == null ? user.getAccountStatus() : request.getAccountStatus());
        if (request.getPassword() != null && !request.getPassword().trim().isEmpty()) {
            user.setPassword(passwordEncoder.encode(request.getPassword()));
        }
        sysUserMapper.updateById(user);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/users/{id}")
    public ApiResponse<Void> deleteUser(@PathVariable("id") Long id) {
        SysUser user = sysUserMapper.selectById(id);
        if (user == null) {
            return ApiResponse.ok("删除成功", null);
        }
        if ("ADMIN".equals(user.getRole())) {
            throw new BizException("管理员账号不可删除");
        }
        sysUserMapper.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    @GetMapping("/dormitory/list")
    public ApiResponse<List<Dormitory>> dormitoryList() {
        return ApiResponse.ok(dormitoryMapper.selectList(new LambdaQueryWrapper<Dormitory>().orderByAsc(Dormitory::getId)));
    }

    @PostMapping("/dormitory")
    public ApiResponse<Void> createDormitory(@Valid @RequestBody SaveDormitoryRequest request) {
        Dormitory dormitory = new Dormitory();
        dormitory.setBuilding(request.getBuilding());
        dormitory.setRoom(request.getRoom());
        dormitory.setCapacity(request.getCapacity());
        dormitory.setManagerId(request.getManagerId());
        dormitoryMapper.insert(dormitory);
        return ApiResponse.ok("新增成功", null);
    }

    @PutMapping("/dormitory/{id}")
    public ApiResponse<Void> updateDormitory(@PathVariable("id") Long id, @Valid @RequestBody SaveDormitoryRequest request) {
        Dormitory dormitory = dormitoryMapper.selectById(id);
        if (dormitory == null) {
            throw new BizException("宿舍不存在");
        }
        dormitory.setBuilding(request.getBuilding());
        dormitory.setRoom(request.getRoom());
        dormitory.setCapacity(request.getCapacity());
        dormitory.setManagerId(request.getManagerId());
        dormitoryMapper.updateById(dormitory);
        return ApiResponse.ok("更新成功", null);
    }

    @DeleteMapping("/dormitory/{id}")
    public ApiResponse<Void> deleteDormitory(@PathVariable("id") Long id) {
        dormitoryMapper.deleteById(id);
        return ApiResponse.ok("删除成功", null);
    }

    @PostMapping("/dormitory/assign-manager")
    public ApiResponse<Void> assignManager(@Valid @RequestBody AssignDormManagerRequest request) {
        Dormitory dormitory = dormitoryMapper.selectById(request.getDormitoryId());
        if (dormitory == null) {
            throw new BizException("宿舍不存在");
        }
        SysUser manager = sysUserMapper.selectById(request.getManagerId());
        if (manager == null || !"DORM_MANAGER".equals(manager.getRole())) {
            throw new BizException("宿管不存在");
        }
        dormitory.setManagerId(request.getManagerId());
        dormitoryMapper.updateById(dormitory);
        return ApiResponse.ok("分配成功", null);
    }

    @GetMapping("/repair/list")
    public ApiResponse<List<RepairRequest>> repairList() {
        return ApiResponse.ok(repairService.listAllRepairs());
    }

    @GetMapping("/repair/flow")
    public ApiResponse<List<RepairFlowLog>> flow() {
        return ApiResponse.ok(repairService.listFlowLogs(null));
    }

    @GetMapping("/repairman/list")
    public ApiResponse<List<SysUser>> repairmanList() {
        return ApiResponse.ok(
            sysUserMapper.selectList(
                new LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getRole, "REPAIRMAN")
                    .orderByDesc(SysUser::getId)
            )
        );
    }
}
