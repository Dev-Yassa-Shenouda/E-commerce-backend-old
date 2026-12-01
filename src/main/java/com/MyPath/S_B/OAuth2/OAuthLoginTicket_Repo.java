package com.MyPath.S_B.OAuth2;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

public interface OAuthLoginTicket_Repo
        extends JpaRepository<OAuthLoginTicket, UUID> {
//
//    @Modifying
//    @Query("""
//                delete from OAuthLoginTicket t
//                where t.tokenHash = :hash
//                  and t.expiresAt > :now
//            """)
//    int consume(@Param("hash") String hash, @Param("now") Instant now);
//
//    @Query("""
//                select t.account.Id
//                from OAuthLoginTicket t
//                where t.tokenHash = :hash
//                  and t.expiresAt > :now
//            """)
//    UUID findAccountId(@Param("hash") String hash, @Param("now") Instant now);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
                select t from OAuthLoginTicket t
                where t.tokenHash = :hash
                  and t.expiresAt > :now
            """)
    Optional<OAuthLoginTicket> findValidForUpdate(@Param("hash") String hash, @Param("now") Instant now);

    @Modifying
    @Query("delete from OAuthLoginTicket t where t.expiresAt <= :now")
    int deleteExpired(@Param("now") Instant now);
}
