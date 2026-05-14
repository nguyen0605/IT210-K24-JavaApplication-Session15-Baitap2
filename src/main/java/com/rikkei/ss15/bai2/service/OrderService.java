package com.rikkei.ss15.bai2.service;

import com.rikkei.ss15.bai2.entity.Order;
import com.rikkei.ss15.bai2.entity.OrderStatus;
import com.rikkei.ss15.bai2.repository.OrderRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    @Transactional
    public String cancelFraudulentOrder(Long orderId) {
        if (orderId == null || orderId <= 0) {
            return "Mã đơn hàng không hợp lệ";
        }

        Order order = orderRepository.findById(orderId).orElse(null);
        if (order == null) {
            return "Không tìm thấy đơn hàng";
        }

        if (order.getStatus() == OrderStatus.DELIVERED) {
            return "Đơn hàng đã giao thành công, không thể hủy";
        }

        int updatedRows = orderRepository.cancelFraudulentOrder(orderId, OrderStatus.CANCELLED);
        if (updatedRows == 0) {
            return "Không có đơn hàng nào được cập nhật";
        }

        return "Hủy đơn hàng thành công";
    }
}
