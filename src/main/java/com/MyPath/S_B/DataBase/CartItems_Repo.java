package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.DTOS.DashboardResponse;
import com.MyPath.S_B.DTOS.TopProductDTO;
import com.MyPath.S_B.Entity.Cart.CartItems;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public interface CartItems_Repo extends JpaRepository<CartItems, UUID> {
    Optional<CartItems> findByProductIdAndOrderIdAndAccountId(UUID uuid, UUID activeOrder, UUID uuid1);

    @Query("""
    SELECT new com.MyPath.S_B.DTOS.TopProductDTO(
        p.id,
        p.name,
        SUM(ci.quantity),
        SUM(ci.price * ci.quantity)
    )
    FROM CartItems ci
    JOIN ci.product p
    JOIN ci.order o
    WHERE o.payment = :payment
      AND o.orderStatus <> :cancelled
    GROUP BY p.id, p.name
    ORDER BY SUM(ci.quantity) DESC
""")
    List<TopProductDTO> findTopSellingProducts(
            @Param("payment") PaidOrNo payment,
            @Param("cancelled") OrderStatus cancelled
    );
}
