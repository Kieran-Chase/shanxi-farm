package com.farm.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("product")
public class Product {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long farmerId;
    private Long categoryId;
    private String name;
    private String description;
    private String origin;
    private BigDecimal price;
    private String unit;
    private Integer stock;
    private Integer sales;
    private String coverImg;
    private String images;
    private Integer status;
    private Integer isFeatured;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
