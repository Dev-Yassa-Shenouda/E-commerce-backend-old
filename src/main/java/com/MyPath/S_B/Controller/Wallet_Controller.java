package com.MyPath.S_B.Controller;

import com.MyPath.S_B.DTOS.PAID.Wallet_Create;
import com.MyPath.S_B.Exceptions.FormatResponse;
import com.MyPath.S_B.Service.Wallet_Service;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/wallet")
public class Wallet_Controller {
    @Autowired
    private Wallet_Service wallet_service;

    @GetMapping("/{Id}")
    public ResponseEntity<?> FindOne(@PathVariable UUID Id) {
        return new ResponseEntity<>(new FormatResponse<>(wallet_service.findOne(Id)), HttpStatus.OK);
    }

    @GetMapping("/account/{accountId}")
    public ResponseEntity<?> FindOneByAccountId(@PathVariable UUID accountId) {
        return new ResponseEntity<>(new FormatResponse<>(wallet_service.findOneByAccountId(accountId)), HttpStatus.OK);
    }

    @GetMapping
    public ResponseEntity<?> findAllWallets() {
        return new ResponseEntity<>(new FormatResponse<>(wallet_service.findAllWallets()), HttpStatus.OK);
    }

    @PostMapping
    public ResponseEntity<?> transactionWallet(@RequestBody Wallet_Create wallet_create) {
        return new ResponseEntity<>(new FormatResponse<>(wallet_service.transactionWallet(wallet_create)), HttpStatus.OK);
    }

}
