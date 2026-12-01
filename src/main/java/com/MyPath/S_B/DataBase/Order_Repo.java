package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import com.MyPath.S_B.Entity.Order.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface Order_Repo extends JpaRepository<Order, UUID> {
    Order findByAccount_IdAndOrderStatus(UUID id, OrderStatus orderStatus);

    List<Order> findAllByOrderStatusIn(List<OrderStatus> processing);

    List<Order> findByAccountIdAndOrderStatusIn(UUID accountId, List<OrderStatus> orderStatuses);

    Optional<Order> findByTrackingId(UUID trackingId);

 
    Long countByOrderStatus(OrderStatus orderStatus);

    Long countByDateGreaterThanEqualAndDateLessThanAndOrderStatus(LocalDateTime startDate, LocalDateTime endDate, OrderStatus orderStatus);

    List<Order> findByDateGreaterThanEqualAndDateLessThanAndOrderStatus(LocalDateTime startDate, LocalDateTime endDate, OrderStatus orderStatus);



    long count();

    @Query("""
        SELECT COALESCE(SUM(o.totalAmount), 0)
        FROM Order o
        WHERE o.payment = :payment
        AND o.orderStatus <> :cancelled
    """)
    Long calculateRevenue(@Param("payment") PaidOrNo payment, @Param("cancelled") OrderStatus cancelled);

    List<Order> findTop5ByOrderByDateDesc();

    List<Order> findByDateBetweenAndPaymentAndOrderStatusNot(
            LocalDateTime start,
            LocalDateTime end,
            PaidOrNo payment,
            OrderStatus excludedStatus
    );
}
