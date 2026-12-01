package com.MyPath.S_B.Controller.Auth;


import com.MyPath.S_B.Config.JwtHelper;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Service.Auth.Auth_Service;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.json.JSONException;
import org.json.JSONObject;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;

@RestController
@RequiredArgsConstructor
@RequestMapping("auth/login")
public class LogIn_Controller {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;
    private final Account_Repo account_repo;
    private final JwtHelper jwtHelper;
    private final Auth_Service auth_service;

    @PostMapping()
    public ResponseEntity<?> createAuthenticationToken(@RequestBody AuthenticationRequest authRequest,
                                                       HttpServletResponse response) throws IOException, JSONException {
        try {
            // الاثونتيكشن مانجير بربطها باليوزر ديتاليز سيرفيس في الكونفيجراشين// كانك عامل ريبو وسيرفيس وبتتاكد من اليوزر موجود في الداتا بيز
            authenticationManager.authenticate(new UsernamePasswordAuthenticationToken(
                    authRequest.getEmail(),
                    authRequest.getPassword()
            ));

            final var userDetails = userDetailsService.loadUserByUsername(authRequest.getEmail());
            Account acc = account_repo.findOneByNumGmail(authRequest.getEmail());
            final var jwt = jwtHelper.CreateToken(userDetails);
            if (acc != null) {
                response.getWriter().write(new JSONObject()
                        .put("accountId", acc.getId())
                        .put("role", acc.getRole())
                        .toString()
                );
            }
            response.addHeader("Access-Control-Expose-Headers", "Authorization");
            response.addHeader("Access-Control-Allow-Headers", "Authorization , X-PING OTHER, Origin"
                    + ", X-Requested-With, Content-Type, Accept , X-Custom-header");
            response.addHeader("Authorization", "Bearer " + jwt);
            return ResponseEntity.ok().build();
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid password");
        }
    }


    @GetMapping("/check-email")
    public ResponseEntity<?> checkEmail(@RequestParam String email) {
        try {
            return ResponseEntity.ok(auth_service.hasUserWithEmail(email));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid email or password");
        }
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
