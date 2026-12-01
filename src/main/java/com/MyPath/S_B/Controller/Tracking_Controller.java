package com.MyPath.S_B.Controller;

import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.Service.Customer.Cart_CustomerService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class Tracking_Controller {
    private final Cart_CustomerService cart_customerService;

    @GetMapping("/{trackingId}")
    public ResponseEntity<?> searchOrderByTrackingId(@PathVariable UUID trackingId) {
        OrderDto orderDto = cart_customerService.searchOrderByTrackingId(trackingId);
        if (orderDto == null) return ResponseEntity.notFound().build();
        return ResponseEntity.ok(orderDto);
    }
}
