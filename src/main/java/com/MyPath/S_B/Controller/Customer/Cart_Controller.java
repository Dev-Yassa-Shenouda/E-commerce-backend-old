package com.MyPath.S_B.Controller.Customer;

import com.MyPath.S_B.DTOS.ProductInCartDto;
import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.DTOS.returns.PlaceOrderDto;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Customer.Cart_CustomerService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/customer/cart")
public class Cart_Controller {
    @Autowired
    private Cart_CustomerService cart_Customer_Service;

    @PostMapping
    public ResponseEntity<?> addProductToCart(@RequestBody ProductInCartDto addProductToCart) {
        return cart_Customer_Service.addProductToCart(addProductToCart);
    }


    @GetMapping("/{accountId}")
    public ResponseEntity<?> getCartByAccountId(@PathVariable UUID accountId) {
        return new ResponseEntity<>(new FormatResponse<>(cart_Customer_Service.getCartByAccountId(accountId)), HttpStatus.OK);
    }


    @GetMapping("/coupon/{accountId}/{code}")
    public ResponseEntity<?> applyCoupon(@PathVariable UUID accountId, @PathVariable String code) {
        try {
            OrderDto orderDto = cart_Customer_Service.applyCoupon(accountId, code);
            return new ResponseEntity<>(new FormatResponse<>(orderDto), HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(e.getMessage(), HttpStatus.BAD_REQUEST);
        }
    }


    @PostMapping("/additions")
    public ResponseEntity<?> increaseProductQuantity(@RequestBody ProductInCartDto addProductInCartDto) {
        return new ResponseEntity<>(new FormatResponse<>(cart_Customer_Service.increaseProductQuantity(addProductInCartDto)), HttpStatus.OK);
    }

    @PostMapping("/subtractions")
    public ResponseEntity<?> decreaseProductQuantity(@RequestBody ProductInCartDto addProductInCartDto) {
        return new ResponseEntity<>(new FormatResponse<>(cart_Customer_Service.decreaseProductQuantity(addProductInCartDto)), HttpStatus.OK);
    }

    @PostMapping("/placeOrder")
    public ResponseEntity<?> placeOrder(@RequestBody PlaceOrderDto placeOrderDto) {
        return new ResponseEntity<>(new FormatResponse<>(cart_Customer_Service.placeOrder(placeOrderDto)), HttpStatus.OK);
    }

    @GetMapping("/my-orders/{accountId}")
    public ResponseEntity<?> getMyPlacedOrders(@PathVariable UUID accountId) {
        return new ResponseEntity<>(new FormatResponse<>(cart_Customer_Service.getMyPlacedOrders(accountId)), HttpStatus.OK);
    }


//
//    @GetMapping
//    public ResponseEntity<?> findAll() {
//        return new ResponseEntity<>(new FormatResponse<>(cart_Service.findAll()), HttpStatus.OK);
//    }
//

//    @DeleteMapping
//    public ResponseEntity<?> deleteProductFromCart(@RequestBody ProductInCartDto addProductToCart) {
//        return new ResponseEntity<>(new FormatResponse<>(cart_Service.deleteProductFromCart(addProductToCart)), HttpStatus.OK);
//    }
//
//    @DeleteMapping("/noselect")
//    public ResponseEntity<?> NoSelectProduct(@RequestBody ProductInCartDto addProductToCart) {
//        return new ResponseEntity<>(new FormatResponse<>(cart_Service.NoSelectProduct(addProductToCart)), HttpStatus.OK);
//    }
}
