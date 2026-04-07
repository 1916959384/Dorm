package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CompleteRepairRequest {
    @NotNull
    private Long requestId;
    @NotBlank
    private String resultNote;
    private String imageUrl;
}
