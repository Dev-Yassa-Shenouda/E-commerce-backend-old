package com.MyPath.S_B.OAuth2;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface OAuthAccount_Repo extends JpaRepository<OAuthAccount, UUID> {

    Optional<OAuthAccount> findByProviderAndProviderUserId(String provider, String providerUserId);
    boolean existsByAccount_IdAndProvider(UUID accountId, String provider);
}
