//package com.MyPath.S_B.Entity.Cart;
//
//import com.MyPath.S_B.Entity.Account.Account;
//import com.fasterxml.jackson.annotation.JsonBackReference;
//import com.fasterxml.jackson.annotation.JsonIgnore;
//import com.fasterxml.jackson.annotation.JsonManagedReference;
//import jakarta.persistence.*;
//import lombok.Data;
//import org.hibernate.annotations.OnDelete;
//import org.hibernate.annotations.OnDeleteAction;
//import org.hibernate.annotations.UuidGenerator;
//
//import java.util.ArrayList;
//import java.util.List;
//import java.util.UUID;
//
//@Entity
//@Table(name = "cart")
//@Data
//public class Cart {
//    @Id
//    @GeneratedValue(generator = "UUID")
//    @UuidGenerator
//    private UUID id;
//
//    @OneToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "account_id", nullable = false,unique = true)
//    @OnDelete(action = OnDeleteAction.CASCADE)
//    private Account account;
//}
