package com.MyPath.S_B.Entity.Order;

import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.DiscountType;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "coupon")
@Data
public class Coupon {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    private UUID id;

    @Column(unique = true, nullable = false, length = 50)
    private String code;

//    @Enumerated(EnumType.STRING)
//    private DiscountType discountType;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Long discountValue;

//    @Column(nullable = false)
//    private LocalDateTime startDate = LocalDateTime.now();

    @Column(nullable = false)
    private LocalDateTime expiryDate;
//
//    @Column(nullable = false)
//    private int usageLimit;
//
//    @Column(nullable = false)
//    private double minOrderValue;
//
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "account_id", nullable = false)
//    private Account account;

//    @OneToMany(mappedBy = "coupon")
//    private List<Order> orders = new ArrayList<>();

}
