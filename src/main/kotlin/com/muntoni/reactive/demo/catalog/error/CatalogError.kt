package com.muntoni.reactive.demo.catalog.error

import org.springframework.http.HttpStatus
import java.util.UUID

sealed interface CatalogError {
    val message: String
}

sealed interface ValidationError: CatalogError {
    val fieldName: String
    override val message: String
}

data class BlankValueError(
    override val fieldName: String,
    override val message: String = "$fieldName cannot be blank"
) : ValidationError

data class TooLongError(
    override val fieldName: String,
    val maxLength: Int,
    override val message: String = "$fieldName too long (max $maxLength)"
) : ValidationError

data class NegativeValueError(
    override val fieldName: String,
    override val message: String = "$fieldName must be positive"
) : ValidationError

data class ProductNotFoundError(
    val id: UUID,
    override val message: String = "Product $id not found"
) : CatalogError

data class DatabaseError(
    val cause: Throwable,
    override val message: String = "${cause.message}"
) : CatalogError

data class CurrencyConversionError(
    val fromCurrency: String,
    val toCurrency: String,
    val cause: Throwable? = null,
    override val message: String = "Failed to convert from $fromCurrency to $toCurrency${cause?.let { ": ${it.message}" } ?: ""}"
) : CatalogError

fun CatalogError.toHttpStatus(): HttpStatus = when (this) {
    is ValidationError -> HttpStatus.BAD_REQUEST
    is ProductNotFoundError -> HttpStatus.NOT_FOUND
    is DatabaseError -> HttpStatus.INTERNAL_SERVER_ERROR
    is CurrencyConversionError -> HttpStatus.SERVICE_UNAVAILABLE
}