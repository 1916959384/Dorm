package com.sxgc.dormrepair.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;
import lombok.Data;

@Data
@TableName("repair_request")
public class RepairRequest {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long studentId;
    private Long dormId;
    private String repairType;
    private String description;
    private String imageUrl;
    private String status;
    private String phone;
    private String priority;
    private String rejectReason;
    private String resultNote;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
