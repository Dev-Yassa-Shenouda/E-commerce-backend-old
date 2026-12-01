package com.MyPath.S_B.Controller.Customer;

import com.MyPath.S_B.DTOS.WishlistDto;
import com.MyPath.S_B.Service.Customer.Wishlist_customerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/customer/wishlist")
@RequiredArgsConstructor
public class Wishlist_Controller {
    private final Wishlist_customerService wishlist_customerService;

    @GetMapping("/{accountId}")
    public ResponseEntity<?> getWishListByAccountId(@PathVariable UUID accountId){
        return ResponseEntity.ok(wishlist_customerService.getWishlistByAccountId(accountId));
    }



    @PostMapping
    public ResponseEntity<?> addProductToWishlist(@RequestBody WishlistDto wishlistDto) {
        WishlistDto posted = wishlist_customerService.addProductToWishlist(wishlistDto);
        return posted == null ?
                ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Something went wrong")
                : ResponseEntity.status(HttpStatus.CREATED).body(posted);
    }

}
