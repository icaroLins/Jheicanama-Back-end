package com.jheicanama.freelancer.dto.error;

import java.time.LocalDateTime;

public record ErrorResponse(
        LocalDateTime timestamp,
        String message,
        int status,
        String error,
        String path
) {}
