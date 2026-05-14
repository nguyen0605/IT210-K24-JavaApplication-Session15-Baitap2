package com.rikkei.ss15.bai2.repository;

import com.rikkei.ss15.bai2.entity.Order;
import com.rikkei.ss15.bai2.entity.OrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("UPDATE OrderEntity o SET o.status = :cancelledStatus WHERE o.id = :orderId")
    int cancelFraudulentOrder(
            @Param("orderId") Long orderId,
            @Param("cancelledStatus") OrderStatus cancelledStatus
    );
}
