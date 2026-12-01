package com.MyPath.S_B.OAuth2;


import lombok.RequiredArgsConstructor;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.security.oauth2.client.userinfo.DefaultOAuth2UserService;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserRequest;
import org.springframework.security.oauth2.client.userinfo.OAuth2UserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.user.DefaultOAuth2User;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class GithubOAuth2UserService implements OAuth2UserService<OAuth2UserRequest, OAuth2User> {

    private final DefaultOAuth2UserService delegate = new DefaultOAuth2UserService();
    private final RestClient restClient = RestClient.builder().baseUrl("https://api.github.com").build();

    @Override
    public OAuth2User loadUser(OAuth2UserRequest request) throws OAuth2AuthenticationException {
        OAuth2User githubUser = delegate.loadUser(request);
        if (!"github".equalsIgnoreCase(request.getClientRegistration().getRegistrationId())) {
            return githubUser;
        }
        Object id = githubUser.getAttribute("id");
        if (id == null) {
            throw oauthError("GitHub did not return a user ID");
        }
        String email = githubUser.getAttribute("email");

        if (email == null || email.isBlank()) {
            try {
                var emails = restClient.get()
                        .uri("/user/emails")
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + request.getAccessToken().getTokenValue())
                        .header(HttpHeaders.ACCEPT, "application/vnd.github+json")
                        .retrieve()
                        .body(new ParameterizedTypeReference<List<Map<String, Object>>>() {
                        });

                if (emails != null) {
                    email = emails.stream()
                            .filter(e -> Boolean.TRUE.equals(e.get("primary")))
                            .filter(e -> Boolean.TRUE.equals(e.get("verified")))
                            .map(e -> (String) e.get("email"))
                            .filter(Objects::nonNull)
                            .findFirst()
                            .orElse(null);
                }
            } catch (Exception e) {
                System.err.println("Failed to retrieve GitHub emails: " + e.getMessage());
            }
        }
        // التحقق من وجود البريد الإلكتروني بعد محاولة استرجاعه من GitHub API
        if (email == null || email.isBlank()) {
            throw oauthError("A verified email address is required for this account");
        }
        Map<String, Object> attributes = new HashMap<>(githubUser.getAttributes());
        attributes.put("email", email);
        return new DefaultOAuth2User(githubUser.getAuthorities(), attributes, "id");
    }

    private OAuth2AuthenticationException oauthError(String message) {
        return new OAuth2AuthenticationException(
                new OAuth2Error("github_login_failed"),
                message
        );
    }
}
