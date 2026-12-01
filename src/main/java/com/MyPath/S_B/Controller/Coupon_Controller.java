package com.MyPath.S_B.Controller;


import com.MyPath.S_B.Entity.Order.Coupon;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Exceptions.ValidationException;
import com.MyPath.S_B.Service.Admin.Coupon_AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/coupon")
public class Coupon_Controller {
    @Autowired
    private Coupon_AdminService coupon_Admin_Service;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(new FormatResponse<>(
                coupon_Admin_Service.findAll()), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> add(@RequestBody Coupon coupon) {
        System.out.println(coupon);
        try {
            Coupon createCoupon = coupon_Admin_Service.create(coupon);
            return ResponseEntity.ok(createCoupon);
        } catch (ValidationException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(e.getMessage());
        }
    }


//    @GetMapping("/{Id}")
//    public ResponseEntity<?> findOne(@PathVariable UUID Id) {
//        return new ResponseEntity<>(new FormatResponse<>(coupon_Admin_Service.findOne(Id)), HttpStatus.OK);
//    }
//
//    @GetMapping("code/{coupon}")
//    public ResponseEntity<?> findOneByCode(@PathVariable String coupon) {
//        return new ResponseEntity<>(new FormatResponse<>(coupon_Admin_Service.findOneByCode(coupon)), HttpStatus.OK);
//    }
//
//    @GetMapping("/account/{account_Id}")
//    public ResponseEntity<?> findAccountCreateAccount(@PathVariable UUID account_Id) {
//        return new ResponseEntity<>(new FormatResponse<>(coupon_Admin_Service.findOneByAccountId(account_Id)), HttpStatus.OK);
//    }
//

//
//    @DeleteMapping("/{Id}")
//    public ResponseEntity<?> deleteProductFromCart(@PathVariable UUID Id) {
//        return new ResponseEntity<>(new FormatResponse<>(coupon_Admin_Service.delete(Id)), HttpStatus.OK);
//    }
}
