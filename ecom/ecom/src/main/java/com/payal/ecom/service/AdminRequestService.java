
package com.payal.ecom.service;

import com.payal.ecom.model.AdminRequest;
import com.payal.ecom.model.User;
import com.payal.ecom.model.dto.AdminRequestDto;
import com.payal.ecom.repo.AdminRequestRepo;
import com.payal.ecom.repo.UserRepo;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.Instant;
import java.util.List;

@Service
public class AdminRequestService {

    private final AdminRequestRepo requestRepo;
    private final UserRepo userRepo;

    public AdminRequestService(
            AdminRequestRepo requestRepo,
            UserRepo userRepo) {
        this.requestRepo = requestRepo;
        this.userRepo = userRepo;
    }

    // USER submits admin access request
    @Transactional
    public AdminRequestDto createRequest(
            String username,
            String reason) {

        if (reason == null || reason.isBlank()
                || reason.length() > 500) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Invalid reason"
            );
        }

        User user = userRepo.findByUsername(username);

        if (user == null) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "User not found"
            );
        }

        if ("ADMIN".equals(user.getRole())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "User is already an admin"
            );
        }

        if (requestRepo.existsByUser_IdAndStatus(
                user.getId(), "PENDING")) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already pending"
            );
        }

        AdminRequest request = new AdminRequest();
        request.setUser(user);
        request.setReason(reason);
        request.setStatus("PENDING");

        return convert(requestRepo.save(request));
    }

    // ADMIN views pending requests
    @Transactional(readOnly = true)
    public List<AdminRequestDto> getPendingRequests() {

        return requestRepo
                .findByStatusOrderByRequestedAtAsc("PENDING")
                .stream()
                .map(this::convert)
                .toList();
    }

    // ADMIN approves request
    @Transactional
    public AdminRequestDto approveRequest(
            Long requestId,
            String adminUsername) {

        AdminRequest request = getRequest(requestId);

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already processed"
            );
        }

        User user = userRepo.findById(
                request.getUser().getId()
        ).orElseThrow(() ->
                new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "User not found"
                )
        );

        user.setRole("ADMIN");
        userRepo.save(user);

        request.setStatus("APPROVED");
        request.setReviewedBy(adminUsername);
        request.setReviewedAt(Instant.now());

        return convert(requestRepo.save(request));
    }

    // ADMIN rejects request
    @Transactional
    public AdminRequestDto rejectRequest(
            Long requestId,
            String adminUsername) {

        AdminRequest request = getRequest(requestId);

        if (!"PENDING".equals(request.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Request already processed"
            );
        }

        request.setStatus("REJECTED");
        request.setReviewedBy(adminUsername);
        request.setReviewedAt(Instant.now());

        return convert(requestRepo.save(request));
    }

    // Get request by ID
    private AdminRequest getRequest(Long id) {

        return requestRepo.findById(id)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.NOT_FOUND,
                                "Request not found"
                        )
                );
    }

    // Convert entity into DTO
    private AdminRequestDto convert(AdminRequest request) {

        return new AdminRequestDto(
                request.getId(),
                request.getUser().getUsername(),
                request.getReason(),
                request.getStatus(),
                request.getRequestedAt(),
                request.getReviewedBy(),
                request.getReviewedAt()
        );
    }
}
