package com.MyPath.S_B.Controller.Customer;

import com.MyPath.S_B.DTOS.ProductDetailsDto;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Category_Service;
import com.MyPath.S_B.Service.Product_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/customer/product")
public class Product_CustomerController {
    @Autowired
    private Product_Service product_Service;
    @Autowired
    private Category_Service category_Service;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(new FormatResponse<>(
                product_Service.findAll()), HttpStatus.OK);
    }

    @GetMapping("/productsPage/{page}")
    public ResponseEntity<?> getProducts(@PathVariable int page) {
        return new ResponseEntity<>(new FormatResponse<>(product_Service.getProducts(page, 5)), HttpStatus.OK);
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<?> getProductByName(@PathVariable String name) {
        return new ResponseEntity<>(new FormatResponse<>(
                product_Service.getProductByName(name)), HttpStatus.OK);
    }

    @GetMapping("/categories")
    public ResponseEntity<?> findAllCategory() {
        return new ResponseEntity<>(new FormatResponse<>(category_Service.findAll()), HttpStatus.OK);
    }

    @GetMapping("/{productId}")
    public ResponseEntity<?> getProductsDetailsById(@PathVariable UUID productId) {
        ProductDetailsDto pro = product_Service.getProductDetailById(productId);
        if (pro == null) return ResponseEntity.notFound().build();
        return new ResponseEntity<>(pro, HttpStatus.OK);
    }
}
