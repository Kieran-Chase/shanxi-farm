CREATE TABLE IF NOT EXISTS system_log (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  module VARCHAR(50) COMMENT '模块名称',
  operation VARCHAR(100) COMMENT '操作描述',
  method VARCHAR(200) COMMENT '方法名',
  params TEXT COMMENT '请求参数',
  ip VARCHAR(50) COMMENT 'IP地址',
  username VARCHAR(50) COMMENT '操作用户',
  status INT DEFAULT 1 COMMENT '状态：1成功 0失败',
  error_msg TEXT COMMENT '错误信息',
  execution_time BIGINT COMMENT '执行时间(ms)',
  create_time DATETIME DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  INDEX idx_module (module),
  INDEX idx_username (username),
  INDEX idx_create_time (create_time)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='系统日志表';
