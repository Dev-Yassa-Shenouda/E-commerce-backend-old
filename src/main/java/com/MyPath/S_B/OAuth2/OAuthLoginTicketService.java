package com.MyPath.S_B.OAuth2;

import com.MyPath.S_B.Entity.Account.Account;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OAuthLoginTicketService {

    private final OAuthLoginTicket_Repo oauthLoginTicket_repo;
    private final SecureRandom random = new SecureRandom();

    @Transactional
    public String create(Account account) {
        byte[] bytes = new byte[32];
        random.nextBytes(bytes);

        String rawTicket = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);

        OAuthLoginTicket ticket = new OAuthLoginTicket();
        ticket.setTokenHash(hash(rawTicket));
        ticket.setAccount(account);
        ticket.setExpiresAt(Instant.now().plusSeconds(120));

        oauthLoginTicket_repo.save(ticket);
        return rawTicket;
    }

    @Transactional
    public UUID consume(String rawTicket) {
        if (rawTicket == null || rawTicket.isBlank()) {throw new IllegalArgumentException("Invalid login ticket");}
        var ticket = oauthLoginTicket_repo.findValidForUpdate(hash(rawTicket), Instant.now()).orElseThrow(() -> new IllegalArgumentException("Login ticket is invalid or expired"));
        UUID accountId = ticket.getAccount().getId();
        oauthLoginTicket_repo.delete(ticket);
        return accountId;
    }

    private String hash(String value) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));

            return HexFormat.of().formatHex(digest);
        } catch (Exception e) {
            throw new IllegalStateException("Unable to hash ticket", e);
        }
    }
}
