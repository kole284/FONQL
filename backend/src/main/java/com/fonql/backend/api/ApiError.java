package com.fonql.backend.api;

public record ApiError(
        String message,
        String details
) {
}
