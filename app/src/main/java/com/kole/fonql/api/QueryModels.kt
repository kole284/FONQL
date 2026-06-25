package com.kole.fonql.api

data class QueryRequest(
    val sql: String
)

data class QueryResponse(
    val columns: List<String>,
    val rows: List<List<String?>>,
    val rowCount: Int,
    val truncated: Boolean
)

data class ApiError(
    val message: String,
    val details: String?
)
