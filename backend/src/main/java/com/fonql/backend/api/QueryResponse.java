package com.fonql.backend.api;

import java.util.List;

public record QueryResponse(
        List<String> columns,
        List<List<String>> rows,
        int rowCount,
        boolean truncated
) {
}
