package com.gabrxgomes.employeesapi.exception

import java.time.Instant

/** Uniform error body returned by every non-2xx response from this API. */
data class ErrorResponse(
    val timestamp: Instant = Instant.now(),
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    /** Populated only for validation failures (400s from a bad request body); field name -> message. */
    val fieldErrors: Map<String, String> = emptyMap(),
)
