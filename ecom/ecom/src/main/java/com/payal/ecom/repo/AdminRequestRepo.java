package com.payal.ecom.repo;

import com.payal.ecom.model.AdminRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AdminRequestRepo
        extends JpaRepository<AdminRequest, Long> {

    List<AdminRequest> findByStatusOrderByRequestedAtAsc(String status);

    boolean existsByUser_IdAndStatus(int userId, String status);
}