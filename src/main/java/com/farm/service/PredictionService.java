package com.farm.service;

import com.farm.entity.Product;
import com.farm.mapper.OrderMapper;
import com.farm.mapper.ProductMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PredictionService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;

    // 获取农户的销量预测和生产建议
    public Map<String, Object> getFarmerPrediction(Long farmerId) {
        Map<String, Object> result = new HashMap<>();

        // 获取农户的所有产品
        List<Product> products = productMapper.selectList(
            new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<Product>()
                .eq(Product::getFarmerId, farmerId)
        );

        // 获取近6个月的销量数据
        List<Map<String, Object>> monthlySales = orderMapper.getFarmerMonthlySalesQuantity(farmerId);

        // 计算总销量和趋势
        int totalSales = monthlySales.stream()
            .mapToInt(m -> ((Number) m.get("totalQuantity")).intValue())
            .sum();

        double avgMonthlySales = monthlySales.isEmpty() ? 0 : totalSales / (double) monthlySales.size();

        // 简单的线性预测：基于最近3个月的平均值预测下个月
        double predictedNextMonth = 0;
        if (monthlySales.size() >= 3) {
            predictedNextMonth = monthlySales.stream()
                .limit(3)
                .mapToInt(m -> ((Number) m.get("totalQuantity")).intValue())
                .average()
                .orElse(0);
        } else {
            predictedNextMonth = avgMonthlySales;
        }

        // 生成生产建议
        List<Map<String, Object>> suggestions = new ArrayList<>();
        for (Product product : products) {
            Map<String, Object> suggestion = new HashMap<>();
            suggestion.put("productName", product.getName());
            suggestion.put("currentStock", product.getStock());
            suggestion.put("recentSales", product.getSales());

            // 计算建议生产量：预测销量 * 1.2（安全库存）
            int suggestedProduction = (int) Math.ceil(predictedNextMonth * 0.3 * 1.2);
            suggestion.put("suggestedProduction", suggestedProduction);

            // 库存预警
            if (product.getStock() < product.getSales() * 0.5) {
                suggestion.put("alert", "库存不足，建议尽快补货");
                suggestion.put("alertLevel", "danger");
            } else if (product.getStock() < product.getSales()) {
                suggestion.put("alert", "库存偏低，注意补货");
                suggestion.put("alertLevel", "warning");
            } else {
                suggestion.put("alert", "库存充足");
                suggestion.put("alertLevel", "success");
            }

            suggestions.add(suggestion);
        }

        result.put("monthlySales", monthlySales);
        result.put("totalSales", totalSales);
        result.put("avgMonthlySales", Math.round(avgMonthlySales * 100) / 100.0);
        result.put("predictedNextMonth", Math.round(predictedNextMonth * 100) / 100.0);
        result.put("suggestions", suggestions);
        result.put("generatedAt", LocalDateTime.now());

        return result;
    }
}
