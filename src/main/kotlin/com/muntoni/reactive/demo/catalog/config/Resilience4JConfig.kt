package com.muntoni.reactive.demo.catalog.config

import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry
import io.github.resilience4j.retry.Retry
import io.github.resilience4j.retry.RetryRegistry
import io.github.resilience4j.timelimiter.TimeLimiter
import io.github.resilience4j.timelimiter.TimeLimiterRegistry
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Configuration for Resilience4J patterns used in external API calls.
 */
@Configuration
class Resilience4JConfig {
    companion object Constants{
        const val CURRENCY_CONVERSION_INSTANCE = "currencyConversion"
        const val CURRENCY_CONVERSION_CIRCUIT_BREAKER_NAME = "currencyConversionCircuitBreaker"
        const val CURRENCY_CONVERSION_RETRY_NAME = "currencyConversionRetry"
        const val CURRENCY_CONVERSION_TIME_LIMITER_NAME = "currencyConversionTimeLimiter"
    }

    @Bean(name = [CURRENCY_CONVERSION_CIRCUIT_BREAKER_NAME])
    fun currencyConversionCircuitBreaker(registry: CircuitBreakerRegistry): CircuitBreaker =
        registry.circuitBreaker(CURRENCY_CONVERSION_INSTANCE)

    @Bean(name = [CURRENCY_CONVERSION_RETRY_NAME])
    fun currencyConversionRetry(registry: RetryRegistry): Retry =
        registry.retry(CURRENCY_CONVERSION_INSTANCE)

    @Bean(name = [CURRENCY_CONVERSION_TIME_LIMITER_NAME])
    fun currencyConversionTimeLimiter(registry: TimeLimiterRegistry): TimeLimiter =
        registry.timeLimiter(CURRENCY_CONVERSION_INSTANCE)
}