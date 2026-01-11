package com.muntoni.reactive.demo.catalog.dto

import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.domain.Product
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.UUID

@Schema(description = "Product response with full details")
data class OutputProductDto(
    @Schema(
        description = "Product unique identifier",
        example = "123e4567-e89b-12d3-a456-426614174000"
    )
    val id: UUID,

    @Schema(
        description = "Product name",
        example = "Laptop Dell XPS 15"
    )
    val name: String,

    @Schema(
        description = "Product description",
        example = "High-performance laptop with Intel i7 processor"
    )
    val description: String?,

    @Schema(
        description = "Product price",
        example = "1299.99"
    )
    val price: BigDecimal,

    @Schema(
        description = "Product currency code",
        example = "EUR"
    )
    val currency: Currency,

    @Schema(
        description = "Original currency if the price was converted, null otherwise",
        example = "USD"
    )
    val convertedFrom: Currency? = null,

    @Schema(
        description = "Product creation timestamp",
        example = "2025-01-10T10:30:00"
    )
    val createdAt: LocalDateTime,

    @Schema(
        description = "Product last update timestamp",
        example = "2025-01-10T15:45:00"
    )
    val updatedAt: LocalDateTime
)

/**
 * Converts a Product domain entity to an OutputProductDto.
 */
fun Product.toOutputDto(): OutputProductDto = OutputProductDto(
    id = this.id!!,
    name = this.name.value,
    description = this.description?.value,
    price = this.price.value,
    currency = this.currency,
    createdAt = this.createdAt!!,
    updatedAt = this.updatedAt!!
)

/**
 * Extension function to convert the product price to a target currency.
 *
 * Uses the provided conversion service to perform the currency conversion.
 * If conversion fails or the target currency matches the current currency,
 * returns the DTO unchanged. Otherwise, returns a new DTO with the converted
 * price and sets the convertedFrom field to indicate the original currency.
 *
 * @param targetCurrency The currency to convert the price to
 * @param conversionService Function to perform the actual currency conversion
 * @return A new OutputProductDto with converted price or the original DTO if conversion fails
 */
suspend fun OutputProductDto.convertTo(
    targetCurrency: Currency,
    conversionService: suspend (BigDecimal, Currency, Currency) -> BigDecimal?
): OutputProductDto =
    targetCurrency.takeIf { it != this.currency }?.let {target -> 
        conversionService(this.price, this.currency, target)?.let { convertedPrice ->
            this.copy(
                price = convertedPrice,
                currency = targetCurrency,
                convertedFrom = this.currency
            )
        }?: this
    }?:this