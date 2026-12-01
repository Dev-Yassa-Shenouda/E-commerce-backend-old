package com.MyPath.S_B.Service.Admin;

import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.DataBase.Coupon_Repo;
import com.MyPath.S_B.Entity.Order.Coupon;
import com.MyPath.S_B.Exceptions.ValidationException;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class Coupon_AdminService {
    @Autowired
    private Coupon_Repo coupon_repo;
    @Autowired
    private Account_Repo account_repo;


    @PreAuthorize("@securityAuth.isAdmin()")
    public List<Coupon> findAll() {
        return coupon_repo.findAll();
    }
//
//    @PreAuthorize("@securityAuth.isAdmin()")
//    public Coupon_R findOne(UUID couponId) {
//        return coupon_repo.findById(couponId).map(this::toCoupon_R).orElseThrow(() -> throwException.Global("Coupon not found", 404));
//    }
//
//    @PreAuthorize("@securityAuth.isAdmin()")
//    public Coupon_R findOneByCode(String coupon) {
//        return coupon_repo.findOneByCode(coupon).map(this::toCoupon_R).orElseThrow(() -> throwException.Global("Coupon not found", 404));
//    }
//
//    @PreAuthorize("@securityAuth.isAdmin()")
//    public Coupon_R findOneByAccountId(UUID accountId) {
//        return coupon_repo.findOneByAccount(accountId).map(this::toCoupon_R).orElseThrow(() -> throwException.Global("Coupon not found", 404));
//    }


    @Transactional
    @PreAuthorize("@securityAuth.isAdmin()")
    public Coupon create(Coupon coupon) {
        if (coupon_repo.existsByCode(coupon.getCode())) {
            throw new ValidationException("Coupon code already exists.");
        }
        return coupon_repo.save(coupon);

//        coupon_repo.findOneByCode(coupon_Create.code()).ifPresent(c -> {
//            throw throwException.Global("Coupon code already exists", 400);
//        });
//        Account account = account_repo.findById(coupon_Create.account()).orElseThrow(() -> throwException.Global("Account not found", 404));
//        Coupon coupon = new Coupon();
//        if (Objects.equals(coupon_Create.code(), "empty")) {
//            coupon.setCode(createRandomCoupon());
//        } else {
//            coupon.setCode(coupon_Create.code());
//        }
//        coupon.setAccount(account);
//        coupon.setDiscountType(coupon_Create.discountType());
//        coupon.setStartDate(LocalDateTime.now());
//        coupon.setExpiryDate(coupon_Create.expiryDate());
//        coupon.setUsageLimit(coupon_Create.usageLimit());
//        coupon.setMinOrderValue(coupon_Create.minOrderValue());
//        coupon.setDiscountValue(coupon_Create.discountValue());
//        coupon_repo.save(coupon);
//        return toCoupon_R(coupon);
    }

//    @Transactional
//    @PreAuthorize("@securityAuth.isAdmin()")
//    public Coupon_R delete(UUID couponId) {
//        Coupon coupon = coupon_repo.findById(couponId).orElseThrow(() -> throwException.Global("Coupon not found", 404));
//        coupon_repo.delete(coupon);
//        return toCoupon_R(coupon);
//    }
//
//
//    private Coupon_R toCoupon_R(Coupon coupon) {
//        return new Coupon_R(
//                coupon.getId(),
//                coupon.getCode(),
//                coupon.getDiscountType(),
//                coupon.getDiscountValue(),
//                coupon.getStartDate(),
//                coupon.getExpiryDate(),
//                coupon.getUsageLimit(),
//                coupon.getMinOrderValue(),
//                coupon.getAccount().getId(),
//                coupon.getAccount().getUsername()
//        );
//    }
//
//    private String createRandomCoupon() {
//        Random random = new Random();
//        String sb = "";
//        for (int i = 0; i < 15; i++) {
//            String CHARACTERS = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
//            int index = random.nextInt(CHARACTERS.length());
//            sb = sb + CHARACTERS.charAt(index);
//        }
//        return sb;
//    }

}
