package com.sxgc.dormrepair.dto;

import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class TakeOrderRequest {
    @NotNull
    private Long requestId;
}
