package com.muntoni.reactive.demo.catalog.handler

import com.muntoni.reactive.demo.catalog.TestcontainersConfiguration
import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.dto.InputCreateProductDto
import com.muntoni.reactive.demo.catalog.dto.OutputProductDto
import org.junit.jupiter.api.Assertions
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient
import org.springframework.context.annotation.Import
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.reactive.server.WebTestClient
import org.springframework.test.web.reactive.server.expectBody
import org.springframework.test.web.reactive.server.returnResult
import org.testcontainers.junit.jupiter.Testcontainers
import java.math.BigDecimal

/**
 * Integration tests for product CRUD operations and currency conversion.
 *
 * Uses Testcontainers for PostgresSQL and WebTestClient for HTTP testing.
 */
@Import(TestcontainersConfiguration::class)
@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@AutoConfigureWebTestClient
@ActiveProfiles("integration-test")
class ProductHandlerIntegrationTest {

    @Autowired
    private lateinit var webTestClient: WebTestClient

    @Test
    fun `should create a product`() {
        val input = InputCreateProductDto(
            name = "Test Laptop",
            description = "A test laptop",
            price = BigDecimal("999.99"),
            currency = Currency.EUR
        )

        webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectStatus().isCreated
            .expectBody<OutputProductDto>()
            .consumeWith { response ->
                val product = response.responseBody!!
                Assertions.assertEquals("Test Laptop", product.name)
                Assertions.assertEquals(BigDecimal("999.99"), product.price)
                Assertions.assertEquals(Currency.EUR, product.currency)
                Assertions.assertNotNull(product.id)
            }
    }

    @Test
    fun `should get product by id`() {
        // Create a product first
        val input = InputCreateProductDto(
            name = "Test Product",
            description = "Test description",
            price = BigDecimal("50.00"),
            currency = Currency.USD
        )

        val createdProduct = webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectStatus().isCreated
            .expectBody<OutputProductDto>()
            .returnResult()
            .responseBody!!

        // Get by ID
        webTestClient.get()
            .uri("/api/v1/catalog/products/${createdProduct.id}")
            .exchange()
            .expectStatus().isOk
            .expectBody<OutputProductDto>()
            .consumeWith { response ->
                val product = response.responseBody!!
                Assertions.assertEquals(createdProduct.id, product.id)
                Assertions.assertEquals("Test Product", product.name)
            }
    }

    @Test
    fun `should get all products`() {
        // Create two products
        val input1 = InputCreateProductDto(
            name = "Product 1",
            description = null,
            price = BigDecimal("100.00"),
            currency = Currency.EUR
        )

        val input2 = InputCreateProductDto(
            name = "Product 2",
            description = "Description 2",
            price = BigDecimal("200.00"),
            currency = Currency.USD
        )

        webTestClient.post().uri("/api/v1/catalog/products").bodyValue(input1).exchange()
        webTestClient.post().uri("/api/v1/catalog/products").bodyValue(input2).exchange()

        // Get all products
        webTestClient.get()
            .uri("/api/v1/catalog/products")
            .exchange()
            .expectStatus().isOk
            .returnResult<OutputProductDto>()
            .responseBody
            .collectList()
            .block()!!
            .also { products ->
                Assertions.assertTrue(products.size >= 2)
            }
    }

    @Test
    fun `should return 404 for non-existent product`() {
        webTestClient.get()
            .uri("/api/v1/catalog/products/00000000-0000-0000-0000-000000000000")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `should soft delete a product`() {
        // Create product
        val input = InputCreateProductDto(
            name = "Product to delete",
            description = null,
            price = BigDecimal("75.00"),
            currency = Currency.EUR
        )

        val createdProduct = webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectBody<OutputProductDto>()
            .returnResult()
            .responseBody!!

        // Delete
        webTestClient.delete()
            .uri("/api/v1/catalog/products/${createdProduct.id}")
            .exchange()
            .expectStatus().isNoContent

        // Verify it's not returned anymore
        webTestClient.get()
            .uri("/api/v1/catalog/products/${createdProduct.id}")
            .exchange()
            .expectStatus().isNotFound
    }

    @Test
    fun `should validate product name is not blank`() {
        val input = InputCreateProductDto(
            name = "",
            description = null,
            price = BigDecimal("100.00"),
            currency = Currency.EUR
        )

        webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectStatus().isBadRequest
    }

    @Test
    fun `should validate product price is positive`() {
        val input = InputCreateProductDto(
            name = "Invalid Product",
            description = null,
            price = BigDecimal("-10.00"),
            currency = Currency.EUR
        )

        webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectStatus().isBadRequest
    }

    @Test
    fun `should return 400 for invalid currency code`() {
        // Create a product first
        val input = InputCreateProductDto(
            name = "Test Product",
            description = null,
            price = BigDecimal("100.00"),
            currency = Currency.EUR
        )

        val createdProduct = webTestClient.post()
            .uri("/api/v1/catalog/products")
            .bodyValue(input)
            .exchange()
            .expectBody<OutputProductDto>()
            .returnResult()
            .responseBody!!

        // Try to get with invalid currency
        webTestClient.get()
            .uri("/api/v1/catalog/products/${createdProduct.id}?currency=INVALID")
            .exchange()
            .expectStatus().isBadRequest
    }
}