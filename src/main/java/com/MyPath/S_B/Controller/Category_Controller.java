package com.MyPath.S_B.Controller;

import com.MyPath.S_B.DTOS.Category_Create;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Category_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/admin/category")
public class Category_Controller {
    @Autowired
    private Category_Service category_service;

    @GetMapping
    public ResponseEntity<?> findAll() {
         return new ResponseEntity<>(new FormatResponse<>(category_service.findAll()), HttpStatus.OK);
    }

    @GetMapping("/{Id}")
    public ResponseEntity<?> findOne(@PathVariable UUID Id) {
        return new ResponseEntity<>(new FormatResponse<>(category_service.findOne(Id)), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> Add(@RequestBody Category_Create category_create) {
        return new ResponseEntity<>(new FormatResponse<>(category_service.add(category_create)), HttpStatus.OK);
    }

    @DeleteMapping("/{Id}")
    public ResponseEntity<?> delete(@PathVariable UUID Id) {
        return new ResponseEntity<>(new FormatResponse<>(category_service.delete(Id)), HttpStatus.OK);
    }
}
