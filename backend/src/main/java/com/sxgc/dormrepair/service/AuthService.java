package com.sxgc.dormrepair.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sxgc.dormrepair.common.BizException;
import com.sxgc.dormrepair.domain.RoleType;
import com.sxgc.dormrepair.dto.LoginRequest;
import com.sxgc.dormrepair.dto.LoginResponse;
import com.sxgc.dormrepair.entity.SysUser;
import com.sxgc.dormrepair.mapper.SysUserMapper;
import com.sxgc.dormrepair.security.JwtTokenUtil;
import java.time.LocalDateTime;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {
    private final SysUserMapper sysUserMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtTokenUtil jwtTokenUtil;

    public AuthService(SysUserMapper sysUserMapper, PasswordEncoder passwordEncoder, JwtTokenUtil jwtTokenUtil) {
        this.sysUserMapper = sysUserMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtTokenUtil = jwtTokenUtil;
    }

    public LoginResponse login(LoginRequest request) {
        SysUser user = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, request.getUsername())
        );
        if (user == null) {
            throw new BizException("用户名或密码错误");
        }
        boolean ok;
        if (user.getPassword() != null && user.getPassword().startsWith("$2a$")) {
            ok = passwordEncoder.matches(request.getPassword(), user.getPassword());
        } else {
            ok = request.getPassword().equals(user.getPassword());
        }
        if (!ok) {
            throw new BizException("用户名或密码错误");
        }
        if ("DISABLED".equals(user.getAccountStatus())) {
            throw new BizException("账号已禁用");
        }
        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
        String token = jwtTokenUtil.generate(user.getUsername(), user.getRole(), user.getId());
        return new LoginResponse(token, user.getId(), user.getUsername(), user.getRole());
    }

    public void registerStudent(String username, String password, String phone) {
        SysUser existed = sysUserMapper.selectOne(
            new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, username)
        );
        if (existed != null) {
            throw new BizException("用户名已存在");
        }
        SysUser user = new SysUser();
        user.setUsername(username);
        user.setPassword(passwordEncoder.encode(password));
        user.setRole(RoleType.STUDENT.name());
        user.setPhone(phone);
        user.setAccountStatus("ACTIVE");
        sysUserMapper.insert(user);
    }
}
