package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("sales_statistics")
public class SalesStatistics {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long productId;
    private Long categoryId;
    private String period;
    private Integer totalSales;
    private BigDecimal totalAmount;
    private BigDecimal avgPrice;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}
