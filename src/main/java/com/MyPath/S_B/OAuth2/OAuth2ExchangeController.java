package com.MyPath.S_B.OAuth2;

import com.MyPath.S_B.Config.JwtHelper;
import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import com.MyPath.S_B.Entity.Enum.Role;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.util.Utils;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.security.SecureRandom;
import java.util.Base64;
import java.util.Collections;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/oauth")
@RequiredArgsConstructor
public class OAuth2ExchangeController {
    private final UserDetailsService userDetailsService;
    private final Account_Repo account_repo;
    private final JwtHelper jwtHelper;
    private final PasswordEncoder passwordEncoder;
    private final OAuthLoginTicketService ticketService;
    private final Account_Repo accountRepo;
    @Value("${google.client-id}")
    private String googleClientId;

    @PostMapping("/google")
    public ResponseEntity<?> googleLogin(@RequestBody GoogleLoginRequest request) {
        try {
            if (request.getCredential() == null || request.getCredential().isBlank()) {
                return ResponseEntity.badRequest().body(Map.of("message", "Google credential is required"));
            }
            GoogleIdTokenVerifier verifier = new GoogleIdTokenVerifier.Builder(Utils.getDefaultTransport(), Utils.getDefaultJsonFactory())
                    .setAudience(Collections.singletonList(googleClientId))
                    .build();
            GoogleIdToken idToken = verifier.verify(request.getCredential());
            if (idToken == null) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Invalid Google ID token"));
            }

            GoogleIdToken.Payload payload = idToken.getPayload();
            String email = payload.getEmail();
            Boolean emailVerified = payload.getEmailVerified();
            if (email == null || !Boolean.TRUE.equals(emailVerified)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("message", "Google email is not verified"));
            }
            Account account = account_repo.findOneByNumGmail(email);
            if (account == null) {
                account = new Account();
                account.setUserName(email);
                account.setNumGmail(email);
                account.setRole(Role.USER);
                byte[] randomBytes = new byte[32];
                new SecureRandom().nextBytes(randomBytes);
                String randomPassword = Base64.getEncoder().encodeToString(randomBytes);
                account.setPassword(passwordEncoder.encode(randomPassword));
                account = account_repo.save(account);
            }

            var userDetails = userDetailsService.loadUserByUsername(email);
            String jwt = jwtHelper.CreateToken(userDetails);
            return ResponseEntity.ok(Map.of(
                    "accountId", account.getId(),
                    "role", account.getRole().name(),
                    "token", jwt
            ));


        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("message", "Google authentication failed"));
        }
    }



    @GetMapping("/github/{ticket}")
    public ResponseEntity<?> exchange(@PathVariable String ticket) {
        try {
            UUID accountId = ticketService.consume(ticket);
            Account account = accountRepo.findById(accountId).orElseThrow(() -> new IllegalStateException("Account not found: " + accountId));
            UserDetails userDetails = userDetailsService.loadUserByUsername(account.getNumGmail());
            String token = jwtHelper.CreateToken(userDetails);
            return ResponseEntity.ok(Map.of(
                    "accountId", account.getId(),
                    "role", account.getRole(),
                    "token", token
            ));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of(
                            "message", "Invalid or expired login ticket",
                            "error", e.getClass().getSimpleName(),
                            "details", e.getMessage() == null
                                    ? "No details available"
                                    : e.getMessage()
                    ));
        }
    }

}

