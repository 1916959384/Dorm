package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SaveDormitoryRequest {
    @NotBlank
    private String building;
    @NotBlank
    private String room;
    @NotNull
    private Integer capacity;
    private Long managerId;
}
