package com.farm.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("hadoop_job")
public class HadoopJob {
    @TableId(type = IdType.AUTO)
    private Long id;

    private String jobId;
    private String jobName;
    private String jobType; // PREDICTION, ANALYSIS, EXPORT
    private String status; // PENDING, RUNNING, SUCCESS, FAILED
    private String inputPath;
    private String outputPath;
    private Integer progress;
    private String errorMsg;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private LocalDateTime createTime;
}
