
package com.payal.ecom.repo;

import com.payal.ecom.model.LoginAttempt;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoginAttemptRepo
        extends JpaRepository<LoginAttempt, String> {
}
