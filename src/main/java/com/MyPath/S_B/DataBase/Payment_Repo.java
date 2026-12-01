package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Order.PAYMENT;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface Payment_Repo extends JpaRepository<PAYMENT, UUID> {
    Optional<PAYMENT> findByOrder_Id(UUID orderId);

    Optional<PAYMENT> findAllByAccount_Id(UUID accountId);

//    PAYMENT findByAccount_Id(UUID id);
}
