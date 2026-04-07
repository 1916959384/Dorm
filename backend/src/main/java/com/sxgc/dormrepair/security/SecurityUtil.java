package com.sxgc.dormrepair.security;

import com.sxgc.dormrepair.common.BizException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class SecurityUtil {
    public static LoginUserPrincipal currentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof LoginUserPrincipal)) {
            throw new BizException("未登录或登录已失效");
        }
        return (LoginUserPrincipal) authentication.getPrincipal();
    }
}
