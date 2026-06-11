package com.example.order.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.order.entity.Order;
import com.example.order.entity.OrderItem;
import com.example.order.mapper.OrderItemMapper;
import com.example.order.mapper.OrderMapper;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl extends ServiceImpl<OrderMapper, Order> implements OrderService {

    private final OrderItemMapper orderItemMapper;

    @Override
    @Transactional
    public Order createOrder(Order order) {
        // 1. 生成订单编号: yyyyMMddHHmmss + 随机后缀
        String orderNo = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + UUID.randomUUID().toString().substring(0, 6).toUpperCase();
        order.setOrderNo(orderNo);

        // 2. 设置初始状态
        order.setStatus("PENDING");

        // 3. 计算总金额 (从明细汇总)
        if (order.getItems() != null && !order.getItems().isEmpty()) {
            BigDecimal total = order.getItems().stream()
                    .map(item -> item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            order.setTotalAmount(total);
        }

        // 4. 保存订单主表
        save(order);

        // 5. 保存订单明细
        if (order.getItems() != null) {
            for (OrderItem item : order.getItems()) {
                item.setOrderId(order.getId());
                item.setSubtotal(item.getProductPrice().multiply(BigDecimal.valueOf(item.getQuantity())));
                orderItemMapper.insert(item);
            }
        }

        return order;
    }

    @Override
    public Order getOrderByNo(String orderNo) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getOrderNo, orderNo);
        Order order = getOne(wrapper);
        if (order != null) {
            // 查询明细
            LambdaQueryWrapper<OrderItem> itemWrapper = new LambdaQueryWrapper<>();
            itemWrapper.eq(OrderItem::getOrderId, order.getId());
            order.setItems(orderItemMapper.selectList(itemWrapper));
        }
        return order;
    }

    @Override
    public Page<Order> queryOrders(Long userId, String status, int page, int size) {
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(Order::getUserId, userId);
        }
        if (status != null && !status.isEmpty()) {
            wrapper.eq(Order::getStatus, status);
        }
        wrapper.orderByDesc(Order::getCreateTime);
        return page(new Page<>(page, size), wrapper);
    }

    @Override
    @Transactional
    public boolean updateStatus(Long orderId, String newStatus) {
        Order order = getById(orderId);
        if (order == null) return false;

        order.setStatus(newStatus);

        // 记录对应状态的时间戳 (Java 17 switch 表达式)
        switch (newStatus) {
            case "PAID" -> order.setPayTime(LocalDateTime.now());
            case "SHIPPED" -> order.setShipTime(LocalDateTime.now());
            case "COMPLETED" -> order.setCompleteTime(LocalDateTime.now());
        }

        return updateById(order);
    }

    @Override
    public boolean cancelOrder(Long orderId) {
        Order order = getById(orderId);
        if (order == null) return false;

        // 只有待付款状态可以取消
        if (!"PENDING".equals(order.getStatus())) {
            throw new RuntimeException("只有待付款订单可以取消");
        }

        order.setStatus("CANCELLED");
        return updateById(order);
    }
}
