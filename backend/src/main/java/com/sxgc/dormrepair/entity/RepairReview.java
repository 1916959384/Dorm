package com.sxgc.dormrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("repair_review")
public class RepairReview {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long orderId;
    private Integer score;
    private String comment;
    private LocalDateTime createTime;
}
