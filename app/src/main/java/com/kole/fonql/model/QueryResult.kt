package com.kole.fonql.model

data class QueryResult(
    val columnNames: List<String>,
    val rows: List<List<String?>>,
    val rowCount: Int = rows.size,
    val truncated: Boolean = false
)
