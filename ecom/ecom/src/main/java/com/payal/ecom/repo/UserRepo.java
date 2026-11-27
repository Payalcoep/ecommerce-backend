
package com.payal.ecom.repo;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.payal.ecom.model.User;

@Repository
public interface UserRepo extends JpaRepository<User, Integer> {

    // Find user using username during login
    User findByUsername(String username);

    // Check whether username already exists during registration
    boolean existsByUsername(String username);

}
