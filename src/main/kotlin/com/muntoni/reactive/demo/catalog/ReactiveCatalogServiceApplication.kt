package com.muntoni.reactive.demo.catalog

import io.swagger.v3.oas.annotations.OpenAPIDefinition
import io.swagger.v3.oas.annotations.info.Info
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication
@OpenAPIDefinition(info = Info(
    title = "Reactive Catalog Service",
    description = "API Definition for Reactive Catalog Service",
    version = "1.0.0"
))
class ReactiveCatalogServiceApplication

fun main(args: Array<String>) {
    runApplication<ReactiveCatalogServiceApplication>(*args)
}
