package com.sxgc.dormrepair.security;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class LoginUserPrincipal {
    private Long id;
    private String username;
    private String role;
}
