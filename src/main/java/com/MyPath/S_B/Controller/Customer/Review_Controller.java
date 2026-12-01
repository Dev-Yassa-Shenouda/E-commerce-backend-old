package com.MyPath.S_B.Controller.Customer;


import com.MyPath.S_B.DTOS.ReviewDto;
import com.MyPath.S_B.Entity.Products.Review;
import com.MyPath.S_B.Service.Customer.Review_CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/customer")
public class Review_Controller {
    private final Review_CustomerService review_customerService;

    @GetMapping("/ordered-products/{orderId}")
    public ResponseEntity<?> getOrderEdProductsDetailsByOrderId(@PathVariable UUID orderId) {
        return ResponseEntity.ok(review_customerService.getOrderEdProductsDetailsByOrderId(orderId));
    }

    @PostMapping("/review")
    public ResponseEntity<?> getReview(@ModelAttribute ReviewDto reviewDto) throws IOException {
        ReviewDto reviewDto1 = review_customerService.giveReview(reviewDto);
        if(reviewDto1 == null)
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Something went wrong !");
        return ResponseEntity.status(HttpStatus.CREATED).body(reviewDto1);


    }
}
