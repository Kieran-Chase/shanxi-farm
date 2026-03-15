package com.farm.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
@Data
public class ProductDTO {
    private Long id;
    @NotBlank(message = "产品名称不能为空") private String name;
    @NotNull(message = "分类不能为空") private Long categoryId;
    private String description;
    private String origin;
    @NotNull(message = "价格不能为空") private BigDecimal price;
    private String unit;
    @NotNull(message = "库存不能为空") private Integer stock;
    private String coverImg;
    private String images;
}
