
package com.payal.ecom.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import com.payal.ecom.repo.UserRepo;
import com.payal.ecom.model.User;
import com.payal.ecom.model.UserPrincipal;

@Service
public class MyUserDetailsService implements UserDetailsService {

    @Autowired
    private UserRepo repo;

    // Spring Security calls this method during authentication
    @Override
    public UserDetails loadUserByUsername(String username)
            throws UsernameNotFoundException {

        User user = repo.findByUsername(username);

        // If username does not exist, reject authentication
        if (user == null) {
            throw new UsernameNotFoundException("User not found");
        }

        // Convert database user into UserDetails
        return new UserPrincipal(user);
    }

}
