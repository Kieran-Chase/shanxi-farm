package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("analysis_result")
public class AnalysisResult {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;
    private String title;
    private String resultData;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
