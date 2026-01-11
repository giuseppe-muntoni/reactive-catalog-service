package com.muntoni.reactive.demo.catalog.service

import arrow.core.*
import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.domain.Product
import com.muntoni.reactive.demo.catalog.dto.InputCreateProductDto
import com.muntoni.reactive.demo.catalog.dto.OutputProductDto
import com.muntoni.reactive.demo.catalog.dto.convertTo
import com.muntoni.reactive.demo.catalog.dto.toDomain
import com.muntoni.reactive.demo.catalog.dto.toOutputDto
import com.muntoni.reactive.demo.catalog.error.CatalogError
import com.muntoni.reactive.demo.catalog.error.DatabaseError
import com.muntoni.reactive.demo.catalog.error.ProductNotFoundError
import com.muntoni.reactive.demo.catalog.repository.ProductRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.*

/**
 * Service for managing products with CRUD operations and currency conversion support.
 *
 * Provides methods to create, read, and softly delete products.
 */
@Service
class ProductService(
    private val productRepository: ProductRepository,
    private val currencyConversionService: CurrencyConversionService
) {
    private val logger = LoggerFactory.getLogger(javaClass)

    suspend fun createProduct(input: InputCreateProductDto): Either<NonEmptyList<CatalogError>, OutputProductDto> =
        input.toDomain()
            .flatMap { product -> saveProduct(product) }
            .onRight { logger.debug("Product created successfully: {}", it) }

    suspend fun findAllProducts(targetCurrency: Currency? = null): Either<NonEmptyList<CatalogError>, Flow<OutputProductDto>> =
        try {
            productRepository.findAll()
                .onStart { logger.debug("Starting to find all active products") }
                .onCompletion { logger.debug("Completed finding all active products") }
                .map { product -> product.toOutputDto() }
                .map { dto -> targetCurrency?.let { dto.convertTo(it, currencyConversionService::convertPrice) } ?: dto }
                .right()
        } catch (e: Exception) {
            logger.error("Failed to create product stream", e)
            nonEmptyListOf(DatabaseError(e) as CatalogError).left()
        }

    suspend fun findProductById(id: UUID, targetCurrency: Currency? = null): Either<NonEmptyList<CatalogError>, OutputProductDto> =
        findById(id)
            .map { product -> product.toOutputDto() }
            .flatMap { dto -> (targetCurrency?.let { dto.convertTo(it, currencyConversionService::convertPrice) } ?: dto).right() }

    suspend fun deleteProduct(id: UUID): Either<NonEmptyList<CatalogError>, OutputProductDto> =
        findById(id)
            .flatMap { product -> saveProduct(product.markAsDeleted()) }
            .onRight { logger.info("Product soft deleted with id: {}", id) }

    private suspend fun saveProduct(product: Product): Either<NonEmptyList<CatalogError>, OutputProductDto> =
        try {
            val savedProduct = productRepository.save(product)
            savedProduct.toOutputDto().right()
        } catch (e: Exception) {
            logger.error("Failed to save product", e)
            nonEmptyListOf(DatabaseError(e) as CatalogError).left()
        }

    private suspend fun findById(id: UUID): Either<NonEmptyList<CatalogError>, Product> =
        try {
            productRepository.findById(id)
                ?.let { product ->
                    logger.debug("Found product with id: {}", id)
                    product.right()
                } ?: run {
                    logger.debug("Product not found with id: {}", id)
                    nonEmptyListOf(ProductNotFoundError(id = id) as CatalogError).left()
                }
        } catch (e: Exception) {
            logger.error("Failed to find product with id: {}", id, e)
            nonEmptyListOf(DatabaseError(e) as CatalogError).left()
        }
}