package com.muntoni.reactive.demo.catalog.handler

import arrow.core.Either
import arrow.core.left
import arrow.core.right
import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.dto.ErrorResponseDto
import com.muntoni.reactive.demo.catalog.dto.InputCreateProductDto
import com.muntoni.reactive.demo.catalog.dto.buildErrorResponse
import com.muntoni.reactive.demo.catalog.service.ProductService
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.server.*
import java.util.*

/**
 * HTTP handler for product-related endpoints.
 *
 * Handles HTTP requests for CRUD operations on products, including validation
 * of query parameters (currency code) and mapping between the HTTP layer and service layer.
 */
@Component
class ProductHandler(
    private val productService: ProductService
) {

    suspend fun createProduct(request: ServerRequest): ServerResponse {
        val inputCreateProductDto = request.awaitBody<InputCreateProductDto>()
        return productService.createProduct(inputCreateProductDto)
            .fold(
                ifLeft = { errors -> buildErrorResponse(errors) },
                ifRight = { product -> ServerResponse.status(HttpStatus.CREATED).bodyValueAndAwait(product) }
            )
    }

    suspend fun findAllProducts(request: ServerRequest): ServerResponse {
        val targetCurrency = validateCurrency(request)
            .onLeft { return it }
            .getOrNull()

        return productService.findAllProducts(targetCurrency)
            .fold(
                ifLeft = { errors -> buildErrorResponse(errors) },
                ifRight = { productFlow ->
                    ServerResponse.ok()
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyAndAwait(productFlow)
                }
            )
    }

    suspend fun findProductById(request: ServerRequest): ServerResponse {
        val id = UUID.fromString(request.pathVariable("id"))
        val targetCurrency = validateCurrency(request)
            .onLeft { return it }
            .getOrNull()

        return productService.findProductById(id, targetCurrency)
            .fold(
                ifLeft = { errors -> buildErrorResponse(errors) },
                ifRight = { product -> ServerResponse.ok().bodyValueAndAwait(product) }
            )
    }

    suspend fun deleteProduct(request: ServerRequest): ServerResponse {
        val id = UUID.fromString(request.pathVariable("id"))
        return productService.deleteProduct(id)
            .fold(
                ifLeft = { errors -> buildErrorResponse(errors) },
                ifRight = { _ -> ServerResponse.noContent().buildAndAwait() }
            )
    }

    private suspend fun validateCurrency(request: ServerRequest): Either<ServerResponse, Currency?> {
        val currencyCode = request.queryParamOrNull("currency") ?: return null.right()

        return runCatching { Currency.valueOf(currencyCode.uppercase()) }
            .fold(
                onSuccess = { it.right() },
                onFailure = {
                    ServerResponse.badRequest()
                        .bodyValueAndAwait(
                            ErrorResponseDto(
                                status = HttpStatus.BAD_REQUEST.value(),
                                error = HttpStatus.BAD_REQUEST.reasonPhrase,
                                messages = listOf("Invalid currency code: $currencyCode. Allowed values: ${Currency.entries.joinToString()}")
                            )
                        ).left()
                }
            )
    }
}