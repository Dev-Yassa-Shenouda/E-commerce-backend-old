package com.MyPath.S_B.Controller.Admin;

import com.MyPath.S_B.DTOS.returns.OrderDto;
import com.MyPath.S_B.DTOS.returns.PlaceOrderDto;
import com.MyPath.S_B.Entity.Enum.OrderStatus;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Admin.Order_AdminService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;


@RestController
@RequestMapping("/api/admin/order")
public class Order_Controller {
    @Autowired
    private Order_AdminService order_service;

//    @GetMapping("/{Id}")
//    public ResponseEntity<?> findOne(@PathVariable UUID Id) {
//        return new ResponseEntity<>(new FormatResponse<>(order_service.findOne(Id)), HttpStatus.OK);
//    }

    @GetMapping("/placed-orders")
    public ResponseEntity<?> getAllPlacedOrders() {
        return new ResponseEntity<>(new FormatResponse<>(order_service.getAllPlacedOrders()), HttpStatus.OK);
    }

    @PostMapping("/{orderId}/{status}")
    public ResponseEntity<?> changeOrderStatus(@PathVariable UUID orderId, @PathVariable OrderStatus status) {
        OrderDto orderDto = order_service.changeOrderStatus(orderId, status);
        if (orderDto == null){
            return new ResponseEntity<>(new FormatResponse<>("Something want wrong"), HttpStatus.BAD_REQUEST);
        }

        return new ResponseEntity<>(new FormatResponse<>(order_service.changeOrderStatus(orderId, status)), HttpStatus.OK);
    }

    @GetMapping("/analytics")
    public ResponseEntity<?> getAnalytics() {
        return ResponseEntity.ok(order_service.calculateAnalytics());
    }


//    @GetMapping("/account/{accountId}")
//    public ResponseEntity<?> findOrderForCustomer(@PathVariable UUID accountId) {
//        return new ResponseEntity<>(new FormatResponse<>(order_service.findOrderForAccount(accountId)), HttpStatus.OK);
//    }


//    @PostMapping
//    public ResponseEntity<?> Add(@RequestBody Order_Create order_create) {
//        return new ResponseEntity<>(new FormatResponse<>(order_service.addOrder(order_create)), HttpStatus.OK);
//    }
//
//    @PutMapping
//    public ResponseEntity<?> Update(@RequestBody Order_Update order_update) {
//        return new ResponseEntity<>(new FormatResponse<>(order_service.UpdateOrder(order_update)), HttpStatus.OK);
//    }
//
//    @DeleteMapping
//    public ResponseEntity<?> DeleteProductFromOrder(@RequestBody Order_DeleteProduct order_DeleteProduct){
//        return new ResponseEntity<>(new FormatResponse<>(order_service.DeleteProductFromOrder(order_DeleteProduct)), HttpStatus.OK);
//    }

//    @DeleteMapping("/all")
//    public ResponseEntity<?> deleteAllCancelled() {
//        return new ResponseEntity<>(new FormatResponse<>(order_service.DeleteOrderCancelled()), HttpStatus.OK);
//    }
}
