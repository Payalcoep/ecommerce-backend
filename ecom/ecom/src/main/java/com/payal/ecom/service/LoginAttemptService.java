
package com.payal.ecom.service;

import com.payal.ecom.model.LoginAttempt;
import com.payal.ecom.repo.LoginAttemptRepo;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
public class LoginAttemptService {

    private static final int MAX_ATTEMPTS = 5;
    private static final long LOCK_TIME = 15;

    private final LoginAttemptRepo repo;

    public LoginAttemptService(LoginAttemptRepo repo) {
        this.repo = repo;
    }

    public boolean isBlocked(String username) {

        return repo.findById(username)
                .map(attempt ->
                        attempt.getLockedUntil() != null &&
                                attempt.getLockedUntil().isAfter(Instant.now())
                )
                .orElse(false);
    }

    @Transactional
    public void loginFailed(String username) {

        LoginAttempt attempt = repo.findById(username)
                .orElseGet(() -> {
                    LoginAttempt a = new LoginAttempt();
                    a.setUsername(username);
                    return a;
                });

        if (attempt.getLockedUntil() != null &&
                !attempt.getLockedUntil().isAfter(Instant.now())) {

            attempt.setFailedAttempts(0);
            attempt.setLockedUntil(null);
        }

        attempt.setFailedAttempts(attempt.getFailedAttempts() + 1);

        if (attempt.getFailedAttempts() >= MAX_ATTEMPTS) {
            attempt.setFailedAttempts(0);
            attempt.setLockedUntil(
                    Instant.now().plusSeconds(LOCK_TIME * 60)
            );
        }

        repo.save(attempt);
    }

    @Transactional
    public void loginSucceeded(String username) {
        repo.deleteById(username);
    }
}
