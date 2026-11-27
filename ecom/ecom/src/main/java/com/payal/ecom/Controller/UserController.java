
package com.payal.ecom.Controller;

import com.payal.ecom.model.User;
import com.payal.ecom.model.dto.RegisterRequest;
import com.payal.ecom.model.dto.LoginRequest;
import com.payal.ecom.service.LoginAttemptService;
import com.payal.ecom.service.UserService;
import com.payal.ecom.service.JwtService;
import com.payal.ecom.service.TokenBlacklistService;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.core.AuthenticationException;
import java.util.Map;

@RestController
public class UserController {

    private final UserService service;
    private final JwtService jwtService;
    private final TokenBlacklistService blacklistService;
    private final AuthenticationManager authenticationManager;
    private final LoginAttemptService loginAttemptService;

    public UserController(
            UserService service,
            JwtService jwtService,
            TokenBlacklistService blacklistService,
            AuthenticationManager authenticationManager,
            LoginAttemptService loginAttemptService) {
        this.service = service;
        this.jwtService = jwtService;
        this.blacklistService = blacklistService;
        this.authenticationManager = authenticationManager;
        this.loginAttemptService = loginAttemptService;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(
            @Valid @RequestBody RegisterRequest request) {

        User savedUser = service.saveUser(request);

        return ResponseEntity.status(201).body(
                Map.of(
                        "id", savedUser.getId(),
                        "username", savedUser.getUsername(),
                        "role", savedUser.getRole(),
                        "message", "Registration successful"
                )
        );
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(
            @Valid @RequestBody LoginRequest request) {

        if (loginAttemptService.isBlocked(request.username())) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Account temporarily locked. Try again after 15 minutes."
            );
        }

        try {
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(
                            request.username(),
                            request.password()
                    )
            );
        } catch (AuthenticationException e) {

            loginAttemptService.loginFailed(request.username());

            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid username or password"
            );
        }

        loginAttemptService.loginSucceeded(request.username());

        String token = jwtService.generateToken(request.username());

        return ResponseEntity.ok(
                Map.of(
                        "token", token,
                        "type", "Bearer",
                        "message", "Login successful"
                )
        );
    }



    @PostMapping("/logout")
    public ResponseEntity<?> logout(
            @RequestHeader(value = "Authorization", required = false)
            String authHeader) {

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid authorization header"));
        }

        String token = authHeader.substring(7).trim();

        try {
            if (!jwtService.validateToken(token)) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Invalid or expired token"));
            }

            if (blacklistService.isBlacklisted(token)) {
                return ResponseEntity.status(401)
                        .body(Map.of("message", "Token already logged out"));
            }

            blacklistService.blacklistToken(
                    token,
                    jwtService.extractExpiration(token)
            );

            return ResponseEntity.ok(
                    Map.of("message", "Logged out successfully")
            );

        } catch (Exception e) {
            return ResponseEntity.status(401)
                    .body(Map.of("message", "Invalid or expired token"));
        }
    }
    @GetMapping("/api/users/me")
    public ResponseEntity<?> getCurrentUser(
            Authentication authentication) {

        String role = authentication.getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .findFirst()
                .orElse("ROLE_USER")
                .replaceFirst("^ROLE_", "");

        return ResponseEntity.ok(
                Map.of(
                        "username", authentication.getName(),
                        "role", role
                )
        );
    }


}
