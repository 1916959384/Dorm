package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CreateRepairRequest {
    @NotNull
    private Long dormId;
    @NotBlank
    private String repairType;
    @NotBlank
    private String description;
    private String imageUrl;
    @NotBlank
    private String phone;
}
