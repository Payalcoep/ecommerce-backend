
package com.payal.ecom.service;

import com.payal.ecom.model.User;
import com.payal.ecom.model.dto.RegisterRequest;
import com.payal.ecom.repo.UserRepo;

import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class UserService {

    private final UserRepo repo;
    private final PasswordEncoder encoder;

    public UserService(UserRepo repo, PasswordEncoder encoder) {
        this.repo = repo;
        this.encoder = encoder;
    }

    public User saveUser(RegisterRequest request) {

        String username = request.username().trim();

        if (repo.existsByUsername(username)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Username already exists"
            );
        }

        User user = new User();
        user.setUsername(username);
        user.setPassword(encoder.encode(request.password()));
        user.setRole("USER");

        return repo.save(user);
    }
}
