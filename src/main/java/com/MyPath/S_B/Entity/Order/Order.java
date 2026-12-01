package com.MyPath.S_B.Entity.Order;

import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Cart.CartItems;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Entity.Enum.PaidOrNo;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "my_order")
@Data
public class Order {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    private UUID id;

    @Column(nullable = true)
    private String description;

    //    @Column(nullable = false)
    private LocalDateTime date = LocalDateTime.now();

    //    @Column(nullable = false)
    private Long amount;

    //    @Column(nullable = false)
    private String address;

    //    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private OrderStatus orderStatus; // Delevered, Pending, Canceled

    //    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private PaidOrNo payment;

    //    @Column(nullable = false)
    private Long totalAmount;

    //    @Column(nullable = false)
    private Long discount;

    //    @Column(nullable = false)
    private UUID trackingId;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "accountId", nullable = false)
    private Account account;

    @OneToMany(fetch = FetchType.EAGER, mappedBy = "order")
    private List<CartItems> CartItems = new ArrayList<>();

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "coupon_id")
    private Coupon coupon;

    public OrderDto toDto() {
        OrderDto orderDto = new OrderDto();
        orderDto.setId(id);
        orderDto.setDescription(description);
        orderDto.setAddress(address);
        orderDto.setTrackingId(trackingId);
        orderDto.setAmount(amount);
        orderDto.setDate(date);
        orderDto.setOrderStatus(orderStatus);
        orderDto.setUserName(account.getUsername());
        if (coupon != null) {
            orderDto.setCouponName(coupon.getName());
        }
        return orderDto;
    }


//    //    @Column(nullable = false)
//    @Pattern(regexp = "^(010|011|012|015)\\d{8}$", message = "Invalid Egyptian phone number")
//    private String phoneNumber;

//    @Column(nullable = false, columnDefinition = "INT default 0")
//    private int deleteItem;

////    @Column(nullable = false)
//    private String totalPriceBeforeDiscount;

////    @Column(nullable = false)
//    private String totalPriceAfterDiscount;

//    2451943

//    @OneToOne(mappedBy = "Order", cascade = CascadeType.ALL)
//    private PAYMENT payment;
//


}
/*
     id
     description
     amount
     date
     address
     payment
     orderStatus
     totalAmount
     discount
     tackingId
     account
     list CartItemss
 */