CREATE TABLE IF NOT EXISTS hadoop_job (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id VARCHAR(100) NOT NULL UNIQUE COMMENT '任务ID',
    job_name VARCHAR(200) NOT NULL COMMENT '任务名称',
    job_type VARCHAR(50) NOT NULL COMMENT '任务类型',
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING' COMMENT '状态',
    input_path VARCHAR(500) COMMENT '输入路径',
    output_path VARCHAR(500) COMMENT '输出路径',
    progress INT DEFAULT 0 COMMENT '进度',
    error_msg TEXT COMMENT '错误信息',
    start_time DATETIME COMMENT '开始时间',
    end_time DATETIME COMMENT '结束时间',
    create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    INDEX idx_status (status),
    INDEX idx_job_type (job_type),
    INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Hadoop任务表';
