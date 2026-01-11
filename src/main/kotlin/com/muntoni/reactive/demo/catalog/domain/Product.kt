package com.muntoni.reactive.demo.catalog.domain

import arrow.core.Either
import arrow.core.NonEmptyList
import arrow.core.nonEmptyListOf
import arrow.core.raise.either
import arrow.core.raise.ensure
import arrow.core.raise.zipOrAccumulate
import com.muntoni.reactive.demo.catalog.error.BlankValueError
import com.muntoni.reactive.demo.catalog.error.NegativeValueError
import com.muntoni.reactive.demo.catalog.error.TooLongError
import com.muntoni.reactive.demo.catalog.error.ValidationError
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.relational.core.mapping.Column
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime
import java.util.*

/**
 * Value class for product names with validation.
 * Ensures the name is not blank and does not exceed 255 characters.
 */
@JvmInline value class ProductName private constructor(val value: String) {
    companion object {
        fun create(value: String): Either<NonEmptyList<ValidationError>, ProductName> = either {
            zipOrAccumulate(
                { ensure(value.isNotEmpty()) { BlankValueError(fieldName = "name") } },
                { ensure (value.length <= 255) { TooLongError(fieldName = "name", maxLength = 255) } }
            ) { _, _ -> }
            ProductName(value)
        }
    }
}

/**
 * Value class for product prices with validation.
 * Ensures the price is a positive number.
 */
@JvmInline value class ProductPrice private constructor(val value: BigDecimal) {
    companion object {
        fun create(value: BigDecimal): Either<NonEmptyList<ValidationError>, ProductPrice> = either {
            ensure(value > BigDecimal.ZERO) { nonEmptyListOf(NegativeValueError(fieldName = "price")) }
            ProductPrice(value)
        }
    }
}

/**
 * Value class for product descriptions with validation.
 * Ensures the description does not exceed 2048 characters.
 */
@JvmInline value class ProductDescription(val value: String?) {
    companion object {
        fun create(value: String?): Either<NonEmptyList<ValidationError>, ProductDescription> = either {
            ensure((value?.length ?: 0) <= 2048) { nonEmptyListOf(TooLongError(fieldName = "description", maxLength = 2048)) }
            ProductDescription(value)
        }
    }
}

/**
 * Supported currencies for product prices.
 */
enum class Currency(val code: String) {
    EUR("EUR"),
    USD("USD"),
    GBP("GBP"),
    CHF("CHF"),
}

/**
 * Product entity representing a catalog item with price and currency.
 * Supports soft deletion through the deletedAt timestamp.
 */
@Table(name = "product")
data class Product(
    @Id
    val id: UUID? = null,

    @Column("name")
    val name: ProductName,

    @Column("description")
    val description: ProductDescription?,

    @Column("price")
    val price: ProductPrice,

    @Column("currency")
    val currency: Currency = Currency.EUR,

    @CreatedDate
    @Column("created_at")
    val createdAt: LocalDateTime? = null,

    @LastModifiedDate
    @Column("updated_at")
    val updatedAt: LocalDateTime? = null,

    @Column("deleted_at")
    val deletedAt: LocalDateTime? = null
) {
    fun markAsDeleted(): Product = copy(deletedAt = LocalDateTime.now())
}