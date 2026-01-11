package com.muntoni.reactive.demo.catalog.service

import com.muntoni.reactive.demo.catalog.config.Resilience4JConfig
import com.muntoni.reactive.demo.catalog.domain.Currency
import io.github.resilience4j.circuitbreaker.CircuitBreaker
import io.github.resilience4j.kotlin.circuitbreaker.executeSuspendFunction
import io.github.resilience4j.kotlin.retry.executeSuspendFunction
import io.github.resilience4j.kotlin.timelimiter.executeSuspendFunction
import io.github.resilience4j.retry.Retry
import io.github.resilience4j.timelimiter.TimeLimiter
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Qualifier
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.awaitBody
import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Response from the exchange rate API containing converted amount and rates.
 */
data class ExchangeRateResponse(
    val amount: BigDecimal,
    val base: String,
    val date: String,
    val rates: Map<String, BigDecimal>
)

/**
 * Service for converting product prices between currencies using an external API.
 *
 * Integrates with frankfurter.app for real-time exchange rates. The external API call
 * is protected by Resilience4J patterns (time limiter, circuit breaker, retry) to handle
 * failures gracefully.
 *
 * If conversion fails, returns null to allow the caller to handle the failure.
 */
@Service
class CurrencyConversionService(
    @Value($$"${currency.api.base-url:https://api.frankfurter.app}")
    private val baseUrl: String,
    webClientBuilder: WebClient.Builder,
    @Qualifier(Resilience4JConfig.CURRENCY_CONVERSION_CIRCUIT_BREAKER_NAME) private val currencyConversionCircuitBreaker: CircuitBreaker,
    @Qualifier(Resilience4JConfig.CURRENCY_CONVERSION_RETRY_NAME) private val currencyConversionRetry: Retry,
    @Qualifier(Resilience4JConfig.CURRENCY_CONVERSION_TIME_LIMITER_NAME) private val currencyConversionTimeLimiter: TimeLimiter
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val webClient: WebClient = webClientBuilder.baseUrl(baseUrl).build()

    suspend fun convertPrice(amount: BigDecimal, fromCurrency: Currency, toCurrency: Currency): BigDecimal? =
        try {
            currencyConversionTimeLimiter.executeSuspendFunction {
                currencyConversionCircuitBreaker.executeSuspendFunction {
                    currencyConversionRetry.executeSuspendFunction {
                        performConversion(amount, fromCurrency, toCurrency)
                    }
                }
            }
        } catch (e: Exception) {
            logger.warn("Failed to convert currency from {} to {} after resilience patterns: {}", fromCurrency, toCurrency, e.message)
            null
        }

    private suspend fun performConversion(
        amount: BigDecimal,
        fromCurrency: Currency,
        toCurrency: Currency
    ): BigDecimal = withContext(Dispatchers.IO) {
        logger.debug("Converting {} {} to {}", amount, fromCurrency, toCurrency)

        val response = webClient.get()
            .uri("/latest?amount={amount}&from={from}&to={to}",
                amount.toPlainString(),
                fromCurrency.code,
                toCurrency.code)
            .retrieve()
            .awaitBody<ExchangeRateResponse>()

        response.rates[toCurrency.code]?.setScale(2, RoundingMode.HALF_UP)
            ?: throw IllegalStateException("Currency ${toCurrency.code} not found in response")
    }
}