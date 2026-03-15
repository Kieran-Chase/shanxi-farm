package com.farm.controller;

import com.farm.common.Result;
import com.farm.service.DashboardService;
import com.farm.service.OrderService;
import com.farm.service.ProductService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {
    @Autowired private DashboardService dashboardService;
    @Autowired private OrderService orderService;
    @Autowired private ProductService productService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    @GetMapping("/stats")
    public Result<Map<String, Object>> stats() {
        return Result.ok(dashboardService.getAdminDashboard());
    }

    @GetMapping("/farmer")
    public Result<Map<String, Object>> farmerStats() {
        return Result.ok(dashboardService.getFarmerDashboard(currentUserId()));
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
        return Result.ok(productService.getSalesByCategory());
    }
}
