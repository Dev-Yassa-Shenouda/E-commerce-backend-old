package com.MyPath.S_B.Entity.Account;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.UuidGenerator;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "confirm_account")
@Data
public class ConfirmAccount {
    @Id
    @GeneratedValue(generator = "UUID")
    @UuidGenerator
    private UUID Id;

    @Column(nullable = false)
    private String email;

    @Column(nullable = false)
    private String code;

    @Column(nullable = false)
    private LocalDateTime expiryDate = LocalDateTime.now().plusMinutes(15);

}
