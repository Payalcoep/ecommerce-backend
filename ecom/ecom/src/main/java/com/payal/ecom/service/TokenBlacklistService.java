package com.payal.ecom.service;

import com.payal.ecom.model.TokenBlacklist;
import com.payal.ecom.repo.TokenBlacklistRepo;
import org.springframework.stereotype.Service;
import org.springframework.scheduling.annotation.Scheduled;

import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Date;
import java.util.HexFormat;

@Service
public class TokenBlacklistService {

    private final TokenBlacklistRepo repo;

    @Scheduled(cron = "0 0 * * * *")
    public void cleanupExpiredTokens() {
        removeExpiredTokens();
    }

    public TokenBlacklistService(TokenBlacklistRepo repo) {
        this.repo = repo;
    }

    // Convert JWT into SHA-256 hash
    private String hashToken(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(token.getBytes());
            return HexFormat.of().formatHex(hash);
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }

    // Store blacklisted token in database
    public void blacklistToken(String token, Date expiration) {

        TokenBlacklist entry = new TokenBlacklist();
        entry.setTokenHash(hashToken(token));
        entry.setExpiresAt(expiration.toInstant());

        repo.save(entry);
    }

    // Check whether token is blacklisted
    public boolean isBlacklisted(String token) {

        return repo.existsByTokenHashAndExpiresAtAfter(
                hashToken(token),
                Instant.now()
        );
    }

    // Remove expired tokens
    public void removeExpiredTokens() {
        repo.deleteAllByExpiresAtBefore(Instant.now());
    }
}