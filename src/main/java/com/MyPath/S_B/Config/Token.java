//package com.MyPath.S_B.Config;
//
//import com.MyPath.S_B.Exceptions.throwException;
//import io.jsonwebtoken.Claims;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.stereotype.Component;
//import tools.jackson.databind.ObjectMapper;
//
//import javax.crypto.Mac;
//import javax.crypto.spec.SecretKeySpec;
//import java.security.InvalidKeyException;
//import java.security.NoSuchAlgorithmException;
//import java.util.Base64;
//
//@Component
//public class Token {
//    @Autowired
//    private JwtHelper jwtHelper;
//    @Autowired
//    private ObjectMapper objectMapper;
//    //header.payload.signature(header.payload + secret key)
//    public String header() {
//        String headerJson = "{\"alg\":\"HS256\",\"typ\":\"JWT\"}";
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(headerJson.getBytes());
//    }
//
//    public String payload(UserDetails userDetails) {
//        Claims claims = jwtHelper.createPayload(userDetails);
//        String payloadJson = objectMapper.writeValueAsString(claims);
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(payloadJson.getBytes());
//    }
//
//    public String signature(String content) throws NoSuchAlgorithmException, InvalidKeyException {
//        Mac mac = Mac.getInstance("HmacSHA256");
//        SecretKeySpec key = new SecretKeySpec(SECRET.getBytes(), "HmacSHA256");
//        mac.init(key);
//        byte[] RealSignature = mac.doFinal(content.getBytes());
//        return Base64.getUrlEncoder().withoutPadding().encodeToString(RealSignature);
//    }
//
//
//    public String createToken(UserDetails userDetails) throws NoSuchAlgorithmException, InvalidKeyException {
//        String content = header() + "." + payload(userDetails);
//        return content + "." + signature(content);
//    }
//
//
//    public String parserToken(String token) throws InvalidKeyException, NoSuchAlgorithmException {
//        String[] parts = token.split("\\.");
//        String header = parts[0];
//        String payload = parts[1];
//        String signature = parts[2];
//
//        String content = header + "." + payload;
//        String expectedSig = signature(content);
//        if (!expectedSig.equals(signature)) {
//            throw throwException.Global("Invalid token signature", 401);
//        }
//        if (jwtHelper.isTokenExpire(token)) {
//            throw throwException.Global("Token has expired", 401);
//        }
//        return payload;
//    }
//}
