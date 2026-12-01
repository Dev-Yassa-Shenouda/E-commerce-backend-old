package com.MyPath.S_B.OAuth2;

import com.MyPath.S_B.DataBase.Account_Repo;
import com.MyPath.S_B.Entity.Account.Account;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.util.UriComponentsBuilder;

import java.io.IOException;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.Objects;

@Component
@RequiredArgsConstructor
public class GithubOAuth2SuccessHandler implements AuthenticationSuccessHandler {

    private final Account_Repo account_repo;
    private final OAuthAccount_Repo oauthAccount_repo;
    private final OAuthLoginTicketService ticketService;
    private final PasswordEncoder passwordEncoder;
    private final SecureRandom random = new SecureRandom();
    @Value("${app.client.url}")
    private String frontendUrl;

    @Override
    @Transactional
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication
    ) throws IOException, ServletException, IOException {
        try {
            OAuth2User user = (OAuth2User) authentication.getPrincipal();
            String githubId = Objects.requireNonNull(Objects.requireNonNull(user).getAttribute("id")).toString();
            String email = Objects.requireNonNull(user.getAttribute("email")).toString();
            if (githubId.isBlank() || email == null || email.isBlank()) {
                throw new IllegalStateException("GitHub did not return the required account details");
            }

            Account account = oauthAccount_repo
                    .findByProviderAndProviderUserId("GITHUB", githubId)
                    .map(OAuthAccount::getAccount)
                    .orElseGet(() -> createGithubAccount(githubId, email));

            String ticket = ticketService.create(account);

            String redirectUrl = UriComponentsBuilder
                    .fromUriString(frontendUrl)
                    .path("/oauth2/redirect")
                    .queryParam("ticket", ticket)
                    .build()
                    .encode()
                    .toUriString();

            response.sendRedirect(redirectUrl);

        } catch (Exception e) {
            e.printStackTrace();

            response.sendRedirect(
                    UriComponentsBuilder
                            .fromUriString(frontendUrl)
                            .path("/oauth2/redirect")
                            .queryParam("error", "github_login_failed")
                            .build()
                            .encode()
                            .toUriString()
            );
        }
    }

    private Account createGithubAccount(String githubId, String email) {
        if (account_repo.findOneByNumGmail(email) != null) {
            throw new IllegalStateException(
                    "An account with this email already exists. Sign in using that account first."
            );
        }

        Account account = new Account();
        account.setUserName("github_" + githubId); // Set a unique username based on GitHub ID = "github_" + githubId= github_123456789

        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        account.setPassword(passwordEncoder.encode(Base64.getEncoder().encodeToString(bytes)));
        account.setNumGmail(email);
        account = account_repo.save(account);

        OAuthAccount link = new OAuthAccount();
        link.setProvider("GITHUB");
        link.setProviderUserId(githubId);
        link.setAccount(account);

        oauthAccount_repo.save(link);

        return account;
    }
}
