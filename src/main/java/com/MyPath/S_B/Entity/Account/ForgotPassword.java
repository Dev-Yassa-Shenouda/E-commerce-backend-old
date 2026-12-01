package com.MyPath.S_B.Entity.Account;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "forgot_password")
@Data
public class ForgotPassword {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    private UUID id;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(15);

    @Column(nullable = false)
    private int attempts = 0;

//    @Column(nullable = false)
//    private LocalDateTime createdAt;

}
