package com.farm.controller;

import com.farm.common.Result;
import com.farm.service.DashboardService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Autowired private DashboardService dashboardService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    // ===== 管理端（ROLE_ADMIN，已在 SecurityConfig 限制）=====

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(dashboardService.getAdminDashboard());
    }

    @GetMapping("/monthly-sales")
    public Result<List<Map<String, Object>>> monthlySales() {
        return Result.ok(dashboardService.getMonthlySales());
    }

    @GetMapping("/sales-by-category")
    public Result<List<Map<String, Object>>> salesByCategory() {
        return Result.ok(dashboardService.getSalesByCategory());
    }

    @GetMapping("/word-cloud")
    public Result<List<Map<String, Object>>> wordCloud() {
        return Result.ok(dashboardService.getSalesByCategory());
    }

    /** 管理端：全平台订单状态分布（饼图） */
    @GetMapping("/order-status")
    public Result<List<Map<String, Object>>> orderStatus() {
        return Result.ok(dashboardService.getOrderStatusDistribution());
    }

    /** 管理端：销售额 TOP10 农户排行 */
    @GetMapping("/top-farmers")
    public Result<List<Map<String, Object>>> topFarmers() {
        return Result.ok(dashboardService.getTopFarmers());
    }

    /** 管理端：销量 TOP10 产品排行 */
    @GetMapping("/top-products")
    public Result<List<Map<String, Object>>> topProducts() {
        return Result.ok(dashboardService.getTopProducts());
    }

    // ===== 农户端（ROLE_FARMER，已在 SecurityConfig 限制）=====

    @GetMapping("/farmer")
    public Result<Map<String, Object>> farmerStats() {
        return Result.ok(dashboardService.getFarmerDashboard(currentUserId()));
    }

    /** 农户端：自己名下月度销售趋势 */
    @GetMapping("/farmer/monthly-sales")
    public Result<List<Map<String, Object>>> farmerMonthlySales() {
        return Result.ok(dashboardService.getFarmerMonthlySales(currentUserId()));
    }

    /** 农户端：自己名下订单状态分布 */
    @GetMapping("/farmer/order-status")
    public Result<List<Map<String, Object>>> farmerOrderStatus() {
        return Result.ok(dashboardService.getFarmerOrderStatusDistribution(currentUserId()));
    }

    /** 农户端：自己名下销量 TOP5 产品 */
    @GetMapping("/farmer/top-products")
    public Result<List<Map<String, Object>>> farmerTopProducts() {
        return Result.ok(dashboardService.getFarmerTopProducts(currentUserId()));
    }
}
