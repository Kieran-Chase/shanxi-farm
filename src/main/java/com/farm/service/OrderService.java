package com.farm.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.farm.dto.OrderDTO;
import com.farm.entity.*;
import com.farm.mapper.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class OrderService {
    @Autowired private OrderMapper orderMapper;
    @Autowired private OrderItemMapper orderItemMapper;
    @Autowired private ProductMapper productMapper;
    @Autowired private CartMapper cartMapper;

    @Transactional
    public Map<String, Object> createOrder(Long buyerId, OrderDTO dto) {
        // 按农户分组创建订单
        Map<Long, List<OrderDTO.OrderItemDTO>> farmerItems = new HashMap<>();
        for (OrderDTO.OrderItemDTO item : dto.getItems()) {
            Product p = productMapper.selectById(item.getProductId());
            if (p == null) throw new RuntimeException("产品不存在: " + item.getProductId());
            if (p.getStock() < item.getQuantity()) throw new RuntimeException("库存不足: " + p.getName());
            farmerItems.computeIfAbsent(p.getFarmerId(), k -> new ArrayList<>()).add(item);
        }

        List<Long> orderIds = new ArrayList<>();
        List<String> orderNos = new ArrayList<>();
        List<Map<String, Object>> orders = new ArrayList<>();

        for (Map.Entry<Long, List<OrderDTO.OrderItemDTO>> entry : farmerItems.entrySet()) {
            Order order = new Order();
            order.setOrderNo("ORD" + System.currentTimeMillis() + new Random().nextInt(9000) + 1000);
            order.setBuyerId(buyerId);
            order.setFarmerId(entry.getKey());
            order.setStatus(0); // 待付款
            order.setReceiverName(dto.getReceiverName());
            order.setReceiverPhone(dto.getReceiverPhone());
            order.setReceiverAddress(dto.getReceiverAddress());
            order.setRemark(dto.getRemark());

            BigDecimal total = BigDecimal.ZERO;
            List<OrderItem> items = new ArrayList<>();
            for (OrderDTO.OrderItemDTO itemDTO : entry.getValue()) {
                Product p = productMapper.selectById(itemDTO.getProductId());
                OrderItem oi = new OrderItem();
                oi.setProductId(p.getId());
                oi.setProductName(p.getName());
                oi.setProductImg(p.getCoverImg());
                oi.setPrice(p.getPrice());
                oi.setQuantity(itemDTO.getQuantity());
                oi.setSubtotal(p.getPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
                total = total.add(oi.getSubtotal());
                items.add(oi);
                // 扣减库存
                p.setStock(p.getStock() - itemDTO.getQuantity());
                p.setSales((p.getSales() == null ? 0 : p.getSales()) + itemDTO.getQuantity());
                productMapper.updateById(p);
            }
            order.setTotalAmount(total);
            orderMapper.insert(order);
            for (OrderItem oi : items) { oi.setOrderId(order.getId()); orderItemMapper.insert(oi); }

            orderIds.add(order.getId());
            orderNos.add(order.getOrderNo());
            Map<String, Object> orderSummary = new HashMap<>();
            orderSummary.put("id", order.getId());
            orderSummary.put("orderNo", order.getOrderNo());
            orderSummary.put("farmerId", order.getFarmerId());
            orderSummary.put("totalAmount", order.getTotalAmount());
            orderSummary.put("status", order.getStatus());
            orders.add(orderSummary);
        }
        // 清除购物车中已下单的商品
        for (OrderDTO.OrderItemDTO item : dto.getItems()) {
            cartMapper.delete(new LambdaQueryWrapper<Cart>()
                .eq(Cart::getUserId, buyerId).eq(Cart::getProductId, item.getProductId()));
        }

        Map<String, Object> result = new HashMap<>();
        result.put("orderIds", orderIds);
        result.put("primaryOrderId", orderIds.get(0));
        result.put("orderNos", orderNos);
        result.put("orders", orders);
        return result;
    }

    public IPage<Order> getOrderList(Long userId, Integer role, Integer status, int page, int size) {
        LambdaQueryWrapper<Order> qw = new LambdaQueryWrapper<>();
        if (role == 0) qw.eq(Order::getBuyerId, userId);       // 买家
        else if (role == 1) qw.eq(Order::getFarmerId, userId);  // 农户
        // role==2 管理员看全部
        if (status != null) qw.eq(Order::getStatus, status);
        qw.orderByDesc(Order::getCreateTime);
        return orderMapper.selectPage(new Page<>(page, size), qw);
    }

    public Map<String, Object> getOrderDetail(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        Map<String, Object> result = new HashMap<>();
        result.put("order", order);
        result.put("items", items);
        return result;
    }

    public void updateOrderStatus(Long orderId, Integer status) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        order.setStatus(status);
        if (status == 1) order.setPayTime(LocalDateTime.now());
        else if (status == 2) order.setShipTime(LocalDateTime.now());
        else if (status == 3) order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    public List<Map<String, Object>> getMonthlySales() {
        return orderMapper.getMonthlySalesStats();
    }

    public List<Map<String, Object>> getFarmerMonthlySales(Long farmerId) {
        return orderMapper.getFarmerMonthlySales(farmerId);
    }

    // 模拟支付
    @Transactional
    public void payOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 0) throw new RuntimeException("订单状态不正确");

        try {
            Thread.sleep(1500);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("模拟支付被中断");
        }

        order.setStatus(1); // 已付款
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    // 确认收货
    @Transactional
    public void confirmReceive(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 2) throw new RuntimeException("订单未发货");
        order.setStatus(3); // 已收货
        order.setFinishTime(LocalDateTime.now());
        orderMapper.updateById(order);
    }

    // 申请退款
    @Transactional
    public void refundOrder(Long orderId, String reason) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() == 4 || order.getStatus() == 5) throw new RuntimeException("订单已取消或已退款");
        order.setStatus(5); // 已退款
        order.setRemark((order.getRemark() == null ? "" : order.getRemark()) + " [退款原因: " + reason + "]");
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                p.setStock(p.getStock() + item.getQuantity());
                p.setSales(p.getSales() - item.getQuantity());
                productMapper.updateById(p);
            }
        }
    }

    // 取消订单
    @Transactional
    public void cancelOrder(Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (order.getStatus() != 0) throw new RuntimeException("只能取消待付款订单");
        order.setStatus(4); // 已取消
        orderMapper.updateById(order);

        // 恢复库存
        List<OrderItem> items = orderItemMapper.selectList(
            new LambdaQueryWrapper<OrderItem>().eq(OrderItem::getOrderId, orderId));
        for (OrderItem item : items) {
            Product p = productMapper.selectById(item.getProductId());
            if (p != null) {
                p.setStock(p.getStock() + item.getQuantity());
                p.setSales(p.getSales() - item.getQuantity());
                productMapper.updateById(p);
            }
        }
    }

    // 农户发货
    @Transactional
    public void shipOrder(Long farmerId, Long orderId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) throw new RuntimeException("订单不存在");
        if (!order.getFarmerId().equals(farmerId)) throw new RuntimeException("无权操作他人的订单");
        if (order.getStatus() != 1) throw new RuntimeException("订单未付款");
        order.setStatus(2); // 已发货
        order.setShipTime(LocalDateTime.now());
        // 模拟物流信息
        order.setLogisticsCompany("顺丰速运");
        order.setLogisticsNo("SF" + System.currentTimeMillis());
        order.setLogisticsStatus("运输中");
        orderMapper.updateById(order);
    }
}