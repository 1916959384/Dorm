package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AssignDormManagerRequest {
    @NotNull
    private Long dormitoryId;
    @NotNull
    private Long managerId;
}
