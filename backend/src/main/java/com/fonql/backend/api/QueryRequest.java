package com.fonql.backend.api;

import jakarta.validation.constraints.NotBlank;

public record QueryRequest(
        @NotBlank(message = "SQL upit ne sme biti prazan.")
        String sql
) {
}
