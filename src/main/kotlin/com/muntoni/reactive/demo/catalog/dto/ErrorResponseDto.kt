package com.muntoni.reactive.demo.catalog.dto

import arrow.core.NonEmptyList
import com.muntoni.reactive.demo.catalog.error.CatalogError
import com.muntoni.reactive.demo.catalog.error.toHttpStatus
import org.springframework.http.HttpStatus
import org.springframework.web.reactive.function.server.ServerResponse
import org.springframework.web.reactive.function.server.bodyValueAndAwait
import java.time.LocalDateTime

data class ErrorResponseDto(
    val timestamp: LocalDateTime = LocalDateTime.now(),
    val status: Int,
    val error: String,
    val messages: List<String>
)

suspend fun buildErrorResponse(errors: NonEmptyList<CatalogError>): ServerResponse {
    val httpStatuses = errors.map { it.toHttpStatus() }
    val errorMessages = errors.map { it.message }.toList()

    val httpStatus =
        if (httpStatuses.contains(HttpStatus.INTERNAL_SERVER_ERROR))
            HttpStatus.INTERNAL_SERVER_ERROR
        else httpStatuses.first()

    val errorResponse = ErrorResponseDto(
        status = httpStatus.value(),
        error = httpStatus.reasonPhrase,
        messages = errorMessages
    )

    return ServerResponse.status(httpStatus).bodyValueAndAwait(errorResponse)
}