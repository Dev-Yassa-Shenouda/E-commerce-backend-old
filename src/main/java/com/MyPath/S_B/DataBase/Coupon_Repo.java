package com.MyPath.S_B.DataBase;

import com.MyPath.S_B.Entity.Order.Coupon;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
public interface Coupon_Repo extends JpaRepository<Coupon, UUID> {
    Optional<Coupon> findByCode(String code);
    boolean existsByCode(String code);

//    Optional<Coupon> findOneByAccount(UUID accountId);
}
