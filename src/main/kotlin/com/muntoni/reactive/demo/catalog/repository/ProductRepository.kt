package com.muntoni.reactive.demo.catalog.repository

import com.muntoni.reactive.demo.catalog.domain.Product
import kotlinx.coroutines.flow.Flow
import org.springframework.data.r2dbc.repository.Query
import org.springframework.data.repository.kotlin.CoroutineCrudRepository
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
interface ProductRepository : CoroutineCrudRepository<Product, UUID> {

    @Query("SELECT * FROM product WHERE deleted_at IS NULL")
    override fun findAll(): Flow<Product>

    @Query("SELECT * FROM product WHERE id = :id AND deleted_at IS NULL")
    override suspend fun findById(id: UUID): Product?
}