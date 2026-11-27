
package com.payal.ecom.model.dto;

import java.time.Instant;

public record AdminRequestDto(
        Long id,
        String username,
        String reason,
        String status,
        Instant requestedAt,
        String reviewedBy,
        Instant reviewedAt
) {
}
