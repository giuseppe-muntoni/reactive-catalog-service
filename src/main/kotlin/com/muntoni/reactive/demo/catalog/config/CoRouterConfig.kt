package com.muntoni.reactive.demo.catalog.config

import com.muntoni.reactive.demo.catalog.dto.ErrorResponseDto
import com.muntoni.reactive.demo.catalog.dto.InputCreateProductDto
import com.muntoni.reactive.demo.catalog.dto.OutputProductDto
import com.muntoni.reactive.demo.catalog.handler.ProductHandler
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.enums.ParameterIn
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.parameters.RequestBody
import io.swagger.v3.oas.annotations.responses.ApiResponse
import org.springdoc.core.annotations.RouterOperation
import org.springdoc.core.annotations.RouterOperations
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.RequestMethod
import org.springframework.web.reactive.function.server.coRouter

@Configuration
class CoRouterConfig {

    @Bean
    @RouterOperations(
        RouterOperation(
            path = "/api/v1/catalog/products",
            method = [RequestMethod.POST],
            beanClass = ProductHandler::class,
            beanMethod = "createProduct",
            operation = Operation(
                summary = "Create a new product",
                description = "Creates a new product in the catalog with the provided information",
                operationId = "createProduct",
                tags = ["Product"],
                requestBody = RequestBody(
                    description = "Product data to create",
                    required = true,
                    content = [Content(
                        mediaType = MediaType.APPLICATION_JSON_VALUE,
                        schema = Schema(implementation = InputCreateProductDto::class)
                    )]
                ),
                responses = [
                    ApiResponse(
                        responseCode = "201",
                        description = "Product created successfully",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = OutputProductDto::class)
                        )]
                    ),
                    ApiResponse(
                        responseCode = "400",
                        description = "Invalid input data",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = ErrorResponseDto::class)
                        )]
                    )
                ]
            )
        ),
        RouterOperation(
            path = "/api/v1/catalog/products",
            method = [RequestMethod.GET],
            beanClass = ProductHandler::class,
            beanMethod = "findAllProducts",
            operation = Operation(
                summary = "Get all products",
                description = "Retrieves all active products from the catalog with optional currency conversion",
                operationId = "getAllProducts",
                tags = ["Product"],
                parameters = [
                    Parameter(
                        name = "currency",
                        `in` = ParameterIn.QUERY,
                        description = "Target currency code for price conversion (e.g., EUR, USD, GBP, CHF). If not specified, products are returned in their original currency.",
                        required = false,
                        example = "USD",
                        schema = Schema(type = "string", allowableValues = ["EUR", "USD", "GBP", "CHF"])
                    )
                ],
                responses = [
                    ApiResponse(
                        responseCode = "200",
                        description = "List of products retrieved successfully",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = OutputProductDto::class)
                        )]
                    )
                ]
            )
        ),
        RouterOperation(
            path = "/api/v1/catalog/products/{id}",
            method = [RequestMethod.GET],
            beanClass = ProductHandler::class,
            beanMethod = "findProductById",
            operation = Operation(
                summary = "Get product by ID",
                description = "Retrieves a specific product by its unique identifier with optional currency conversion",
                operationId = "getProductById",
                tags = ["Product"],
                parameters = [
                    Parameter(
                        name = "id",
                        `in` = ParameterIn.PATH,
                        description = "Product unique identifier",
                        required = true,
                        example = "123e4567-e89b-12d3-a456-426614174000",
                        schema = Schema(type = "string", format = "uuid")
                    ),
                    Parameter(
                        name = "currency",
                        `in` = ParameterIn.QUERY,
                        description = "Target currency code for price conversion (e.g., EUR, USD, GBP, CHF). If not specified, product is returned in its original currency.",
                        required = false,
                        example = "EUR",
                        schema = Schema(type = "string", allowableValues = ["EUR", "USD", "GBP", "CHF"])
                    )
                ],
                responses = [
                    ApiResponse(
                        responseCode = "200",
                        description = "Product found",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = OutputProductDto::class)
                        )]
                    ),
                    ApiResponse(
                        responseCode = "404",
                        description = "Product not found",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = ErrorResponseDto::class)
                        )]
                    )
                ]
            )
        ),
        RouterOperation(
            path = "/api/v1/catalog/products/{id}",
            method = [RequestMethod.DELETE],
            beanClass = ProductHandler::class,
            beanMethod = "deleteProduct",
            operation = Operation(
                summary = "Delete product",
                description = "Performs a soft delete on the product",
                operationId = "deleteProduct",
                tags = ["Product"],
                parameters = [
                    Parameter(
                        name = "id",
                        `in` = ParameterIn.PATH,
                        description = "Product unique identifier",
                        required = true,
                        example = "123e4567-e89b-12d3-a456-426614174000",
                        schema = Schema(type = "string", format = "uuid")
                    )
                ],
                responses = [
                    ApiResponse(
                        responseCode = "204",
                        description = "Product deleted successfully"
                    ),
                    ApiResponse(
                        responseCode = "404",
                        description = "Product not found",
                        content = [Content(
                            mediaType = MediaType.APPLICATION_JSON_VALUE,
                            schema = Schema(implementation = ErrorResponseDto::class)
                        )]
                    )
                ]
            )
        )
    )
    fun router(productHandler: ProductHandler) = coRouter {
        accept(MediaType.APPLICATION_JSON).nest {
            "/api/v1/catalog".nest {
                POST("/products", productHandler::createProduct)
                GET("/products", productHandler::findAllProducts)
                GET("/products/{id}", productHandler::findProductById)
                DELETE("/products/{id}", productHandler::deleteProduct)
            }
        }
    }
}