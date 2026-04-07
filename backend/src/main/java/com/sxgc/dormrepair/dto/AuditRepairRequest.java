package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AuditRepairRequest {
    @NotNull
    private Long requestId;
    @NotNull
    private Boolean approved;
    private String rejectReason;
}
