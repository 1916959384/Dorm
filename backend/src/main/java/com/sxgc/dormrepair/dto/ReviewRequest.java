package com.sxgc.dormrepair.dto;

import javax.validation.constraints.Max;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ReviewRequest {
    @NotNull
    private Long requestId;
    @NotNull
    @Min(1)
    @Max(5)
    private Integer score;
    private String comment;
}
