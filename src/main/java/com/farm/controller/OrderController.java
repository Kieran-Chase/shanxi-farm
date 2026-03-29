package com.farm.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.farm.annotation.Log;
import com.farm.common.Result;
import com.farm.dto.OrderDTO;
import com.farm.entity.Order;
import com.farm.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.Map;

@RestController
@RequestMapping("/api/order")
public class OrderController {
    @Autowired private OrderService orderService;

    private Long currentUserId() {
        return (Long) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
    }

    private int currentRole() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_ADMIN"))) return 2;
        if (auth.getAuthorities().contains(new SimpleGrantedAuthority("ROLE_FARMER"))) return 1;
        return 0;
    }

    @PostMapping("/create")
    @Log(module = "订单管理", operation = "创建订单")
    public Result<Map<String, Object>> create(@Valid @RequestBody OrderDTO dto) {
        return Result.ok(orderService.createOrder(currentUserId(), dto));
    }

    @GetMapping("/list")
    public Result<IPage<Order>> list(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size,
                                      @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.getOrderList(currentUserId(), currentRole(), status, page, size));
    }

    @GetMapping("/detail/{id}")
    public Result<Map<String, Object>> detail(@PathVariable Long id) {
        return Result.ok(orderService.getOrderDetail(id));
    }

    @PutMapping("/status/{id}")
    @Log(module = "订单管理", operation = "更新订单状态")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestBody Map<String, Integer> body) {
        orderService.updateOrderStatus(id, body.get("status"));
        return Result.ok();
    }

    @GetMapping("/farmer")
    public Result<IPage<Order>> farmerOrders(@RequestParam(defaultValue = "1") int page,
                                              @RequestParam(defaultValue = "10") int size,
                                              @RequestParam(required = false) Integer status) {
        return Result.ok(orderService.getOrderList(currentUserId(), 1, status, page, size));
    }

    // 模拟支付
    @PostMapping("/pay/{id}")
    @Log(module = "订单管理", operation = "支付订单")
    public Result<Void> pay(@PathVariable Long id) {
        orderService.payOrder(id);
        return Result.ok();
    }

    // 确认收货
    @PostMapping("/confirm/{id}")
    @Log(module = "订单管理", operation = "确认收货")
    public Result<Void> confirmReceive(@PathVariable Long id) {
        orderService.confirmReceive(id);
        return Result.ok();
    }

    // 申请退款
    @PostMapping("/refund/{id}")
    @Log(module = "订单管理", operation = "申请退款")
    public Result<Void> refund(@PathVariable Long id, @RequestBody Map<String, String> body) {
        orderService.refundOrder(id, body.get("reason"));
        return Result.ok();
    }

    // 取消订单
    @PostMapping("/cancel/{id}")
    @Log(module = "订单管理", operation = "取消订单")
    public Result<Void> cancel(@PathVariable Long id) {
        orderService.cancelOrder(id);
        return Result.ok();
    }

    // 农户发货
    @PostMapping("/ship/{id}")
    @Log(module = "订单管理", operation = "发货")
    public Result<Void> ship(@PathVariable Long id) {
        orderService.shipOrder(currentUserId(), id);
        return Result.ok();
    }
}
