package com.MyPath.S_B.Controller.Auth;

import com.MyPath.S_B.Config.JwtHelper;
import com.MyPath.S_B.DTOS.VerifyEmailDto;
import com.MyPath.S_B.Service.Auth.Auth_Service;
import com.MyPath.S_B.Service.Auth.SignupRequest;
import com.MyPath.S_B.Service.Auth.UserDto;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("auth/sign-up")
public class SignUp_Controller {
    private final UserDetailsService userDetailsService;
    private final JwtHelper jwtHelper;
    private final Auth_Service auth_service;

    @PostMapping()
    public ResponseEntity<?> sign_up(@RequestBody SignupRequest signupRequest) {
        if (auth_service.hasUserWithEmailAndNotVerify(signupRequest.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        auth_service.createUser(signupRequest);
        return ResponseEntity.ok().body("User registered successfully. Please check your email for verification.");
    }

    @GetMapping("/reset-code")
    public ResponseEntity<?> resetCode(@RequestParam String email) {
        if (auth_service.hasUserWithEmailAndNotVerify(email)) {
            return ResponseEntity.badRequest().body("Email already exists");
        }

        auth_service.sendMail(email);
        return ResponseEntity.ok().body("Verification code sent to email.");
    }

    @PostMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestBody VerifyEmailDto verifyEmailDto) {
        UserDto userDto = auth_service.verifyEmail(verifyEmailDto);
        if (userDto == null) return ResponseEntity.badRequest().body("Email verification failed");

        UserDetails userDetails = userDetailsService.loadUserByUsername(verifyEmailDto.email());
        String token = jwtHelper.CreateToken(userDetails);
        return ResponseEntity.ok().header(HttpHeaders.AUTHORIZATION, "Bearer " + token).body(userDto);
    }


//    @Value("${facebook.app-id}")
//    private String facebookAppId;
//    @Value("${facebook.app-secret}")
//    private String facebookAppSecret;

//    @PostMapping("/facebook")
//    public ResponseEntity<?> facebookLogin(
//            @RequestBody GoogleLoginRequest request) {
//        try {
//            if (request.getCredential() == null || request.getCredential().isBlank()) {
//                return ResponseEntity.badRequest().body(Map.of("message", "Facebook token is required"));
//            }
//            RestClient client = RestClient.create();
//            // Verify that the token belongs to this Facebook application.
//            Map<?, ?> debug = client.get()
//                    .uri("https://graph.facebook.com/debug_token"
//                                    + "?input_token={token}&access_token={appToken}",
//                            request.getCredential(),
//                            facebookAppId + "|" + facebookAppSecret)
//                    .retrieve()
//                    .body(Map.class);
//
//            Map<?, ?> data = (Map<?, ?>) debug.get("data");
//
//            if (data == null ||
//                    !Boolean.TRUE.equals(data.get("is_valid")) ||
//                    !facebookAppId.equals(String.valueOf(data.get("app_id")))) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body(Map.of("message", "Invalid Facebook token"));
//            }
//
//            Map<?, ?> profile = client.get()
//                    .uri("https://graph.facebook.com/me"
//                                    + "?fields=id,name,email&access_token={token}",
//                            request.getCredential())
//                    .retrieve()
//                    .body(Map.class);
//
//            if (profile == null || profile.get("id") == null) {
//                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                        .body(Map.of("message", "Could not verify Facebook user"));
//            }
//
//            String email = profile.get("email") == null
//                    ? null : profile.get("email").toString();
//
//            // This Account model requires a unique email.
//            if (email == null || email.isBlank()) {
//                return ResponseEntity.badRequest()
//                        .body(Map.of("message",
//                                "Facebook did not provide an email. Use regular signup."));
//            }
//
//            Account account = account_repo.findOneByNumGmail(email);
//
//            if (account == null) {
//                String name = profile.get("name") == null
//                        ? email : profile.get("name").toString();
//
//                // Avoid username collisions.
//                if (account_repo.existsByUserName(name)) {
//                    name = email;
//                }
//
//                account = new Account();
//                account.setUserName(name);
//                account.setNumGmail(email);
//                account.setRole(Role.USER);
//
//                byte[] bytes = new byte[32];
//                new SecureRandom().nextBytes(bytes);
//                account.setPassword(passwordEncoder.encode(
//                        Base64.getEncoder().encodeToString(bytes)));
//
//                account = account_repo.save(account);
//            }
//
//            UserDetails userDetails =
//                    userDetailsService.loadUserByUsername(account.getNumGmail());
//
//            String jwt = jwtHelper.CreateToken(userDetails);
//
//            return ResponseEntity.ok(Map.of(
//                    "accountId", account.getId(),
//                    "role", account.getRole().name(),
//                    "token", jwt
//            ));
//
//        } catch (RestClientException ex) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body(Map.of("message", "Facebook verification failed"));
//        } catch (Exception ex) {
//            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
//                    .body(Map.of("message", "Facebook login failed"));
//        }
//    }
//


}
