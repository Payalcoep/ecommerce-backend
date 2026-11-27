package com.payal.ecom.repo;

import com.payal.ecom.model.TokenBlacklist;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.Instant;

@Repository
public interface TokenBlacklistRepo
        extends JpaRepository<TokenBlacklist, Long> {

    boolean existsByTokenHashAndExpiresAtAfter(
            String tokenHash, Instant now
    );

    void deleteAllByExpiresAtBefore(Instant now);
}