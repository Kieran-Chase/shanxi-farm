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

    @Select("SELECT DATE_FORMAT(create_time, '%Y-%m') as month, COUNT(*) as order_count, SUM(total_amount) as total_amount " +
            "FROM `order` WHERE status IN (1,2,3) GROUP BY month ORDER BY month DESC LIMIT 12")
    List<Map<String, Object>> getMonthlySalesStats();

    @Select("SELECT DATE_FORMAT(o.create_time, '%Y-%m') as month, COUNT(*) as order_count, SUM(o.total_amount) as total_amount " +
            "FROM `order` o WHERE o.farmer_id = #{farmerId} AND o.status IN (1,2,3) " +
            "GROUP BY month ORDER BY month DESC LIMIT 12")
    List<Map<String, Object>> getFarmerMonthlySales(@Param("farmerId") Long farmerId);

    @Select("SELECT DATE_FORMAT(o.create_time, '%Y-%m') as month, SUM(oi.quantity) as totalQuantity " +
            "FROM `order` o JOIN order_item oi ON o.id = oi.order_id " +
            "WHERE o.farmer_id = #{farmerId} AND o.status IN (1,2,3) " +
            "GROUP BY month ORDER BY month DESC LIMIT 6")
    List<Map<String, Object>> getFarmerMonthlySalesQuantity(@Param("farmerId") Long farmerId);

    @Select("SELECT u.district, COUNT(DISTINCT o.id) as orderCount, SUM(o.total_amount) as totalAmount " +
            "FROM `order` o JOIN sys_user u ON o.buyer_id = u.id " +
            "WHERE o.status IN (1,2,3) AND u.district IS NOT NULL " +
            "GROUP BY u.district ORDER BY totalAmount DESC")
    List<Map<String, Object>> getDistrictSalesData();

    /**
     * 管理端：全平台订单状态分布
     * 返回字段：status（0待付款 1已付款 2已发货 3已完成 4已取消 5退款中）, count
     */
    @Select("SELECT status, COUNT(*) as count FROM `order` GROUP BY status ORDER BY status")
    List<Map<String, Object>> getOrderStatusDistribution();

    /**
     * 管理端：销售额 TOP10 农户排行
     * 返回字段：farmer_name, total_amount, order_count
     */
    @Select("SELECT u.real_name as farmer_name, COUNT(o.id) as order_count, SUM(o.total_amount) as total_amount " +
            "FROM `order` o JOIN sys_user u ON o.farmer_id = u.id " +
            "WHERE o.status IN (1,2,3) " +
            "GROUP BY o.farmer_id, u.real_name ORDER BY total_amount DESC LIMIT 10")
    List<Map<String, Object>> getTopFarmers();

    /**
     * 农户端：自己名下订单状态分布
     */
    @Select("SELECT status, COUNT(*) as count FROM `order` WHERE farmer_id = #{farmerId} GROUP BY status ORDER BY status")
    List<Map<String, Object>> getFarmerOrderStatusDistribution(@Param("farmerId") Long farmerId);
}
