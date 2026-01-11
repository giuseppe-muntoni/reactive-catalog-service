package com.muntoni.reactive.demo.catalog.dto

import arrow.core.Either
import arrow.core.Either.Companion.zipOrAccumulate
import arrow.core.NonEmptyList
import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.domain.Product
import com.muntoni.reactive.demo.catalog.domain.ProductDescription
import com.muntoni.reactive.demo.catalog.domain.ProductName
import com.muntoni.reactive.demo.catalog.domain.ProductPrice
import com.muntoni.reactive.demo.catalog.error.ValidationError
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

@Schema(description = "Request payload for creating a new product")
data class InputCreateProductDto(
    @Schema(
        description = "Product name",
        example = "Laptop Dell XPS 15",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minLength = 1,
        maxLength = 255
    )
    val name: String,

    @Schema(
        description = "Product description",
        example = "High-performance laptop with Intel i7 processor",
    )
    val description: String?,

    @Schema(
        description = "Product price",
        example = "1299.99",
        requiredMode = Schema.RequiredMode.REQUIRED,
        minimum = "0.01"
    )
    val price: BigDecimal,

    @Schema(
        description = "Product currency",
        example = "EUR",
        defaultValue = "EUR"
    )
    val currency: Currency = Currency.EUR
)

/**
 * Converts InputCreateProductDto to a Product domain entity with validation.
 *
 * Validates all fields (name, description, price) and accumulates any validation errors.
 * Returns Either with validation errors on the left or a valid Product on the right.
 */
fun InputCreateProductDto.toDomain(): Either<NonEmptyList<ValidationError>, Product> =
    zipOrAccumulate(
        ProductName.create(name),
        ProductDescription.create(description),
        ProductPrice.create(price)
    ) { name, description, price ->
        Product(
            name = name,
            description = description,
            price = price,
            currency = currency
        )
    }
