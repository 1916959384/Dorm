package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignRepairRequest {
    @NotNull
    private Long requestId;
    @NotNull
    private Long repairmanId;
}
