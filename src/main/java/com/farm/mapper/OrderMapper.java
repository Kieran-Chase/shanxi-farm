package com.farm.mapper;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.farm.entity.Order;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import java.util.List;
import java.util.Map;
@Mapper
public interface OrderMapper extends BaseMapper<Order> {
    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as order_count, SUM(total_amount) as total_amount FROM `order` WHERE status IN (1,2,3) GROUP BY month ORDER BY month DESC LIMIT 12")
    List<Map<String, Object>> getMonthlySalesStats();
    @Select("SELECT DATE_FORMAT(o.create_time, '%Y-%m') as month, COUNT(*) as order_count, SUM(o.total_amount) as total_amount FROM `order` o WHERE o.farmer_id = #{farmerId} AND o.status IN (1,2,3) GROUP BY month ORDER BY month DESC LIMIT 12")
    List<Map<String, Object>> getFarmerMonthlySales(@Param("farmerId") Long farmerId);

    @Select("SELECT DATE_FORMAT(o.create_time, '%Y-%m') as month, SUM(oi.quantity) as totalQuantity FROM `order` o JOIN order_item oi ON o.id = oi.order_id WHERE o.farmer_id = #{farmerId} AND o.status IN (1,2,3) GROUP BY month ORDER BY month DESC LIMIT 6")
    List<Map<String, Object>> getFarmerMonthlySalesQuantity(@Param("farmerId") Long farmerId);

    @Select("SELECT u.district, COUNT(DISTINCT o.id) as orderCount, SUM(o.total_amount) as totalAmount FROM `order` o JOIN user u ON o.buyer_id = u.id WHERE o.status IN (1,2,3) AND u.district IS NOT NULL GROUP BY u.district ORDER BY totalAmount DESC")
    List<Map<String, Object>> getDistrictSalesData();
}
