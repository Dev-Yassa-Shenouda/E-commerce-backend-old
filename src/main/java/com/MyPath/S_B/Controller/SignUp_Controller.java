//package com.MyPath.S_B.Controller;
//
//import com.MyPath.S_B.DTOS.Create_Token;
//import com.MyPath.S_B.DTOS.SignUpNumGmail_1;
//import com.MyPath.S_B.DTOS.SignUpNumGmail_2;
//import com.MyPath.S_B.Exceptions.FormatResponse;
//import com.MyPath.S_B.Service.CreateTokenForLogin;
//import com.MyPath.S_B.Service.SignUp_Service;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
//@RestController
//@RequestMapping("/signup")
//public class SignUp_Controller {
//    @Autowired
//    private SignUp_Service signUp_Service;
//
//    @Autowired
//    private CreateTokenForLogin createTokenForLogin;
//
//    @GetMapping("/{Id}")
//    public ResponseEntity<?> findOne(@PathVariable UUID Id) {
//        return new ResponseEntity<>(new FormatResponse<>(signUp_Service.findOne(Id)), HttpStatus.OK);
//    }
//
//    @GetMapping
//    public ResponseEntity<?> findAll() {
//        return new ResponseEntity<>(new FormatResponse<>(signUp_Service.findAll()), HttpStatus.OK);
//    }
//
//    @PostMapping("/gmail")
//    public ResponseEntity<?> signUpGmail_1(@RequestBody SignUpNumGmail_1 signUP1) {
//        signUp_Service.SignUpGmail_1(signUP1);
//        return new ResponseEntity<>(new FormatResponse<>("Code sent to your Gmail"), HttpStatus.OK);
//    }
//
//    @PostMapping("/verify")
//    public ResponseEntity<?> signUpNumGmail_2(@RequestBody SignUpNumGmail_2 signUP2) {
//        return new ResponseEntity<>(new FormatResponse<>(signUp_Service.SignUp_2(signUP2)), HttpStatus.OK);
//    }
//
//    @PostMapping("/phone")
//    public ResponseEntity<?> signUpNum_1(@RequestBody SignUpNumGmail_1 signUP1) {
//        signUp_Service.SignUpNum_1(signUP1);
//        return new ResponseEntity<>(new FormatResponse<>("Code sent to your Number"), HttpStatus.OK);
//    }
//
//    @DeleteMapping("/{Id}")
//    public ResponseEntity<?> deleteOne(@PathVariable UUID Id) {
//        return new ResponseEntity<>(new FormatResponse<>(signUp_Service.deleteOne(Id)), HttpStatus.OK);
//    }
//
//
//    @GetMapping("/createToken")
//    public ResponseEntity<?> Create_Token(@RequestBody Create_Token create_token) {
//        return new ResponseEntity<>(new FormatResponse<>(createTokenForLogin.createToken(create_token)), HttpStatus.OK);
//    }
//}
