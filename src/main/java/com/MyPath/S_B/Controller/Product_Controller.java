package com.MyPath.S_B.Controller;

import com.MyPath.S_B.DTOS.FaqDto;
import com.MyPath.S_B.DTOS.returns.ProductDto;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Admin.Faq_AdminService;
import com.MyPath.S_B.Service.Product_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/product")
public class Product_Controller {
    @Autowired
    private Product_Service product_Service;
    @Autowired
    private Faq_AdminService faq_AdminService;


    @GetMapping
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(product_Service.findAll(), HttpStatus.OK);
    }

    @GetMapping("/productsPage/{page}")
    public ResponseEntity<?> getProducts(@PathVariable int page) {
        return new ResponseEntity<>(new FormatResponse<>(product_Service.getProducts(page, 5)), HttpStatus.OK);
    }

    @GetMapping("/{product_Id}")
    public ResponseEntity<?> getProductById(@PathVariable UUID product_Id) {
        ProductDto productDto = product_Service.getProductById(product_Id);
        if (productDto != null) {
            return ResponseEntity.ok(productDto);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/search/{name}")
    public ResponseEntity<?> getProductByName(@PathVariable String name) {
        return new ResponseEntity<>(new FormatResponse<>(
                product_Service.getProductByName(name)), HttpStatus.OK);
    }


    @GetMapping("/name/{product_name}")
    public ResponseEntity<?> findOne(@PathVariable String product_name) {
        return new ResponseEntity<>(new FormatResponse<>(
                product_Service.findOneByName(product_name)), HttpStatus.OK);
    }


    @PostMapping
    public ResponseEntity<?> add(@RequestBody ProductDto product) {
        System.out.println(product.getPrice());
        return new ResponseEntity<>(new FormatResponse<>(product_Service.add(product)), HttpStatus.OK);
    }

//    @PostMapping("/review")
//    public ResponseEntity<?> addReview(@RequestBody Review_Create review_create) {
//        return new ResponseEntity<>(new FormatResponse<>(product_Service.AddReview(review_create)), HttpStatus.OK);
//    }

    @DeleteMapping("/{Id}")
    public ResponseEntity<?> delete(@PathVariable UUID Id) {
        if (product_Service.delete(Id)) {
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/faq/{product_Id}")
    public ResponseEntity<?> postFaq(@PathVariable UUID product_Id, @RequestBody FaqDto faqDto) {
        return new ResponseEntity<>(new FormatResponse<>(faq_AdminService.postFaq(product_Id, faqDto)), HttpStatus.CREATED);
    }

    @PutMapping("/{product_Id}")
    public ResponseEntity<?> updateProduct(@PathVariable UUID product_Id, @RequestBody ProductDto productDto) {
        ProductDto updatedProduct = product_Service.updateProduct(product_Id, productDto);
        if (updatedProduct != null) {
            return ResponseEntity.ok(updatedProduct);
        }
        return ResponseEntity.notFound().build();
    }

}
