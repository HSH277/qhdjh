package com.example.order.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.order.common.Result;
import com.example.order.entity.Order;
import com.example.order.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

/**
 * 订单模块 CRUD 接口
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * 创建订单
     * POST /api/orders
     * Body: { "userId": 1, "address": "...", "phone": "...", "items": [...] }
     */
    @PostMapping
    public Result<Order> create(@RequestBody Order order) {
        Order created = orderService.createOrder(order);
        return Result.success("下单成功", created);
    }

    /**
     * 查询订单详情 (根据订单号)
     * GET /api/orders/detail?orderNo=xxx
     */
    @GetMapping("/detail")
    public Result<Order> detail(@RequestParam String orderNo) {
        Order order = orderService.getOrderByNo(orderNo);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 查询订单详情 (根据ID)
     * GET /api/orders/{id}
     */
    @GetMapping("/{id}")
    public Result<Order> getById(@PathVariable Long id) {
        Order order = orderService.getById(id);
        if (order == null) {
            return Result.error(404, "订单不存在");
        }
        return Result.success(order);
    }

    /**
     * 分页查询订单列表
     * GET /api/orders?page=1&size=10&userId=1&status=PENDING
     */
    @GetMapping
    public Result<Page<Order>> list(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status) {
        Page<Order> result = orderService.queryOrders(userId, status, page, size);
        return Result.success(result);
    }

    /**
     * 更新订单状态
     * PUT /api/orders/{id}/status?status=PAID
     */
    @PutMapping("/{id}/status")
    public Result<Void> updateStatus(@PathVariable Long id, @RequestParam String status) {
        boolean ok = orderService.updateStatus(id, status);
        return ok ? Result.success("状态更新成功", null) : Result.error(400, "更新失败");
    }

    /**
     * 取消订单
     * PUT /api/orders/{id}/cancel
     */
    @PutMapping("/{id}/cancel")
    public Result<Void> cancel(@PathVariable Long id) {
        try {
            boolean ok = orderService.cancelOrder(id);
            return ok ? Result.success("订单已取消", null) : Result.error(400, "取消失败");
        } catch (RuntimeException e) {
            return Result.error(400, e.getMessage());
        }
    }

    /**
     * 删除订单 (逻辑删除)
     * DELETE /api/orders/{id}
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        boolean ok = orderService.removeById(id);
        return ok ? Result.success("删除成功", null) : Result.error(400, "删除失败");
    }
}
