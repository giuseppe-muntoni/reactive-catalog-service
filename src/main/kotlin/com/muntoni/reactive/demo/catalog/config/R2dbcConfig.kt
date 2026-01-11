package com.muntoni.reactive.demo.catalog.config

import com.muntoni.reactive.demo.catalog.domain.Currency
import com.muntoni.reactive.demo.catalog.domain.ProductDescription
import com.muntoni.reactive.demo.catalog.domain.ProductName
import com.muntoni.reactive.demo.catalog.domain.ProductPrice
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.core.convert.converter.Converter
import org.springframework.data.convert.ReadingConverter
import org.springframework.data.convert.WritingConverter
import org.springframework.data.r2dbc.config.EnableR2dbcAuditing
import org.springframework.data.r2dbc.convert.R2dbcCustomConversions
import org.springframework.data.r2dbc.dialect.PostgresDialect
import java.math.BigDecimal

@Configuration
@EnableR2dbcAuditing
class R2dbcConfig {

    @Bean
    fun r2dbcCustomConversions(): R2dbcCustomConversions {
        val converters = listOf(
            // ProductName converters
            ProductNameReadingConverter(),
            ProductNameWritingConverter(),
            // ProductDescription converters
            ProductDescriptionReadingConverter(),
            ProductDescriptionWritingConverter(),
            // ProductPrice converters
            ProductPriceReadingConverter(),
            ProductPriceWritingConverter(),
            // Currency converters
            CurrencyReadingConverter(),
            CurrencyWritingConverter(),
        )
        return R2dbcCustomConversions.of(
            PostgresDialect.INSTANCE,
            converters
        )
    }

    // ProductName converters
    @ReadingConverter
    class ProductNameReadingConverter : Converter<String, ProductName> {
        override fun convert(source: String): ProductName =
            ProductName.create(source).getOrNull()
                ?: throw IllegalStateException("Invalid ProductName in database: $source")
    }

    @WritingConverter
    class ProductNameWritingConverter : Converter<ProductName, String> {
        override fun convert(source: ProductName): String = source.value
    }

    // ProductDescription converters
    @ReadingConverter
    class ProductDescriptionReadingConverter : Converter<String, ProductDescription> {
        override fun convert(source: String): ProductDescription =
            ProductDescription.create(source).getOrNull()
                ?: throw IllegalStateException("Invalid ProductDescription in database: $source")
    }

    @WritingConverter
    class ProductDescriptionWritingConverter : Converter<ProductDescription, String?> {
        override fun convert(source: ProductDescription): String? = source.value
    }

    // ProductPrice converters
    @ReadingConverter
    class ProductPriceReadingConverter : Converter<BigDecimal, ProductPrice> {
        override fun convert(source: BigDecimal): ProductPrice =
            ProductPrice.create(source).getOrNull()
                ?: throw IllegalStateException("Invalid ProductPrice in database: $source")
    }

    @WritingConverter
    class ProductPriceWritingConverter : Converter<ProductPrice, BigDecimal> {
        override fun convert(source: ProductPrice): BigDecimal = source.value
    }

    // Currency converters
    @ReadingConverter
    class CurrencyReadingConverter : Converter<String, Currency> {
        override fun convert(source: String): Currency =
            Currency.valueOf(source.uppercase())
    }

    @WritingConverter
    class CurrencyWritingConverter : Converter<Currency, String> {
        override fun convert(source: Currency): String = source.code
    }
}