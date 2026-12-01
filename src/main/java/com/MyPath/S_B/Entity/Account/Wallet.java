package com.MyPath.S_B.Entity.Account;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.OnDelete;
import org.hibernate.annotations.OnDeleteAction;
import org.hibernate.annotations.UuidGenerator;

import java.util.UUID;

@Entity
@Table(name = "wallet")
@Data
public class Wallet {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    private UUID id;

    @Column(nullable = false)
    private double balance;

    @Column(nullable = false)
    private String currency;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false,unique = true)
    @OnDelete(action = OnDeleteAction.CASCADE)
    private Account account;

    @PrePersist
    protected void updateBalance() {
         balance = 0.0;
         currency = "EGP";
    }
}
