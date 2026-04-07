package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SaveUserRequest {
    @NotBlank
    private String username;
    private String password;
    @NotBlank
    private String role;
    private String phone;
    private String accountStatus;
}
