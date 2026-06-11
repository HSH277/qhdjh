package com.example.order.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.entity.Order;

public interface OrderService extends IService<Order> {

    /** 创建订单 */
    Order createOrder(Order order);

    /** 根据订单号查询 (含明细) */
    Order getOrderByNo(String orderNo);

    /** 分页查询 (支持按状态和用户ID筛选) */
    Page<Order> queryOrders(Long userId, String status, int page, int size);

    /** 更新订单状态 */
    boolean updateStatus(Long orderId, String newStatus);

    /** 取消订单 */
    boolean cancelOrder(Long orderId);
}
