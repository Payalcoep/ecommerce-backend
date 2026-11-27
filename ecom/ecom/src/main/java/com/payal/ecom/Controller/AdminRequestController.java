
package com.payal.ecom.Controller;

import com.payal.ecom.model.dto.AdminRequestDto;
import com.payal.ecom.service.AdminRequestService;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/admin")
public class AdminRequestController {

    private final AdminRequestService service;

    public AdminRequestController(AdminRequestService service) {
        this.service = service;
    }

    // USER submits admin access request
    @PostMapping("/request")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<?> requestAdmin(
            @RequestBody Map<String, String> body,
            Authentication authentication) {

        AdminRequestDto request = service.createRequest(
                authentication.getName(),
                body.get("reason")
        );

        return ResponseEntity.status(201).body(request);
    }

    // ADMIN views pending requests
    @GetMapping("/requests")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<AdminRequestDto>> getRequests() {

        return ResponseEntity.ok(
                service.getPendingRequests()
        );
    }

    // ADMIN approves request
    @PutMapping("/approve/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> approveRequest(
            @PathVariable Long id,
            Authentication authentication) {

        AdminRequestDto request = service.approveRequest(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(request);
    }

    // ADMIN rejects request
    @PutMapping("/reject/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> rejectRequest(
            @PathVariable Long id,
            Authentication authentication) {

        AdminRequestDto request = service.rejectRequest(
                id,
                authentication.getName()
        );

        return ResponseEntity.ok(request);
    }
}
