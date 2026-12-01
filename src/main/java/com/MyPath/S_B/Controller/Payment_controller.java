package com.MyPath.S_B.Controller;

import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Payment_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/payment")
public class Payment_controller {
    @Autowired
    private Payment_Service payment_Service;

    @GetMapping
    public ResponseEntity<?> findAll() {
        return new ResponseEntity<>(new FormatResponse<>(payment_Service.findAll()), HttpStatus.OK);
    }

    @GetMapping("/{Id}")
    public ResponseEntity<?> findOne(@PathVariable UUID Id) {
        return new ResponseEntity<>(new FormatResponse<>(payment_Service.findOne(Id)), HttpStatus.OK);
    }

    @GetMapping("/account/{Id}")
    public ResponseEntity<?> findAllByAccount(@PathVariable UUID Id) {
        return new ResponseEntity<>(new FormatResponse<>(payment_Service.findAllByAccount(Id)), HttpStatus.OK);
    }
}



