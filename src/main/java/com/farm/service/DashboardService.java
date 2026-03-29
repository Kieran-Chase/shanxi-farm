package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.farm.entity.Order;
import com.farm.entity.Product;
import com.farm.entity.User;
import com.farm.mapper.OrderMapper;
import com.farm.mapper.ProductMapper;
import com.farm.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DashboardService {

    @Autowired private ProductMapper productMapper;
    @Autowired private OrderMapper orderMapper;
    @Autowired private UserMapper userMapper;

    public Map<String, Object> getAdminDashboard() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productMapper.selectCount(null));
        stats.put("totalOrders", orderMapper.selectCount(null));
        stats.put("totalUsers", userMapper.selectCount(null));
        stats.put("totalFarmers", userMapper.selectCount(
            new LambdaQueryWrapper<User>().eq(User::getRole, 1)));
        return stats;
    }

    public Map<String, Object> getFarmerDashboard(Long farmerId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProducts", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getFarmerId, farmerId)));
        stats.put("totalOrders", orderMapper.selectCount(
            new LambdaQueryWrapper<Order>().eq(Order::getFarmerId, farmerId)));
        stats.put("onSale", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getFarmerId, farmerId).eq(Product::getStatus, 1)));
        stats.put("pending", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getFarmerId, farmerId).eq(Product::getStatus, 0)));
        stats.put("offSale", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getFarmerId, farmerId).eq(Product::getStatus, 2)));
        stats.put("rejected", productMapper.selectCount(
            new LambdaQueryWrapper<Product>().eq(Product::getFarmerId, farmerId).eq(Product::getStatus, 3)));
        return stats;
    }

    // ===== 管理端图表 =====

    public List<Map<String, Object>> getMonthlySales() {
        return orderMapper.getMonthlySalesStats();
    }

    public List<Map<String, Object>> getSalesByCategory() {
        return productMapper.getSalesByCategory();
    }

    /** 管理端：全平台订单状态分布 */
    public List<Map<String, Object>> getOrderStatusDistribution() {
        return orderMapper.getOrderStatusDistribution();
    }

    /** 管理端：销售额 TOP10 农户排行 */
    public List<Map<String, Object>> getTopFarmers() {
        return orderMapper.getTopFarmers();
    }

    /** 管理端：销量 TOP10 产品排行 */
    public List<Map<String, Object>> getTopProducts() {
        return productMapper.getTopProducts();
    }

    // ===== 农户端图表 =====

    /** 农户端：自己名下月度销售趋势 */
    public List<Map<String, Object>> getFarmerMonthlySales(Long farmerId) {
        return orderMapper.getFarmerMonthlySales(farmerId);
    }

    /** 农户端：自己名下订单状态分布 */
    public List<Map<String, Object>> getFarmerOrderStatusDistribution(Long farmerId) {
        return orderMapper.getFarmerOrderStatusDistribution(farmerId);
    }

    /** 农户端：自己名下销量 TOP5 产品 */
    public List<Map<String, Object>> getFarmerTopProducts(Long farmerId) {
        return productMapper.getFarmerTopProducts(farmerId);
    }
}
