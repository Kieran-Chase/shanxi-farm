package com.farm.dto;
import lombok.Data;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotEmpty;
import java.util.List;
@Data
public class OrderDTO {
    @NotBlank(message = "收货人不能为空") private String receiverName;
    @NotBlank(message = "收货电话不能为空") private String receiverPhone;
    @NotBlank(message = "收货地址不能为空") private String receiverAddress;
    private String remark;
    @NotEmpty(message = "订单商品不能为空") private List<OrderItemDTO> items;
    @Data
    public static class OrderItemDTO {
        private Long productId;
        private Integer quantity;
    }
}
