//package com.MyPath.S_B.Controller;
//
//import com.MyPath.S_B.DTOS.ResetPass_Create;
//import com.MyPath.S_B.Exceptions.FormatResponse;
//import com.MyPath.S_B.Service.ResetPass_Service;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//@RequestMapping("/resetPass")
//public class ResetPass_Controller {
//    @Autowired
//    private ResetPass_Service resetPass_Service;
//
//    @GetMapping("/gmail/{Gmail}")
//    public ResponseEntity<?> forgetPassGmail(@PathVariable String Gmail) {
//        resetPass_Service.forgetpassGmail(Gmail);
//        return new ResponseEntity<>(new FormatResponse<>("Ok , please check your gmail to reset your password"), HttpStatus.OK);
//    }
//
//    @GetMapping("/phone/{phone}")
//    public ResponseEntity<?> forgetPassPhone(@PathVariable String phone) {
//        resetPass_Service.forgetpassPhone(phone);
//        return new ResponseEntity<>(new FormatResponse<>("Ok , please check your phone to reset your password"), HttpStatus.OK);
//    }
//
//    @GetMapping
//    public ResponseEntity<?> ResetPass(@RequestBody ResetPass_Create resetPass_Create) {
//        return new ResponseEntity<>(new FormatResponse<>(resetPass_Service.ResetPassNumGmail(resetPass_Create)), HttpStatus.OK);
//    }
//}
