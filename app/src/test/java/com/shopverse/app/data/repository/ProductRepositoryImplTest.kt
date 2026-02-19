package com.shopverse.app.data.repository

import com.shopverse.app.data.local.database.dao.ProductDao
import com.shopverse.app.data.local.database.entity.ProductEntity
import com.shopverse.app.data.remote.api.FakeStoreApi
import com.shopverse.app.data.remote.dto.ProductDto
import io.mockk.*
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class ProductRepositoryImplTest {

    private lateinit var api: FakeStoreApi
    private lateinit var dao: ProductDao
    private lateinit var repository: ProductRepositoryImpl

    @Before
    fun setup() {
        api = mockk()
        dao = mockk(relaxed = true)
        repository = ProductRepositoryImpl(api, dao)
    }

    @Test
    fun `deve buscar produtos da API e cachear`() = runTest {
        // Given
        val productsDto = listOf(createTestProductDto(1), createTestProductDto(2))
        coEvery { api.getProducts(any(), any()) } returns productsDto

        // When
        val result = repository.getProducts(10, 0)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        coVerify { api.getProducts(10, 0) }
        coVerify { dao.insertProducts(any()) }
    }

    @Test
    fun `deve usar cache quando API falha`() = runTest {
        // Given
        coEvery { api.getProducts(any(), any()) } throws Exception("Network error")
        val cachedProducts = listOf(createTestProductEntity(1))
        coEvery { dao.getProducts(any(), any()) } returns cachedProducts

        // When
        val result = repository.getProducts(10, 0)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(1, result.getOrNull()?.size)
        coVerify { dao.getProducts(10, 0) }
    }

    @Test
    fun `deve retornar erro quando API e cache falham`() = runTest {
        // Given
        coEvery { api.getProducts(any(), any()) } throws Exception("Network error")
        coEvery { dao.getProducts(any(), any()) } returns emptyList()

        // When
        val result = repository.getProducts(10, 0)

        // Then
        assertTrue(result.isFailure)
    }

    @Test
    fun `deve buscar produto por ID do cache se não expirado`() = runTest {
        // Given
        val cachedProduct = createTestProductEntity(1, cachedAt = System.currentTimeMillis())
        coEvery { dao.getProductById(1) } returns cachedProduct

        // When
        val result = repository.getProductById(1)

        // Then
        assertTrue(result.isSuccess)
        coVerify(exactly = 0) { api.getProductById(any()) }
    }

    private fun createTestProductDto(id: Int) = ProductDto(
        id = id,
        title = "Product $id",
        price = 19.99,
        description = "Test",
        category = "test",
        image = "test.jpg",
        rating = ProductDto.RatingDto(4.5, 100)
    )

    private fun createTestProductEntity(id: Int, cachedAt: Long = System.currentTimeMillis()) =
        ProductEntity(
            id = id,
            title = "Product $id",
            price = 19.99,
            description = "Test",
            category = "test",
            imageUrl = "test.jpg",
            ratingRate = 4.5,
            ratingCount = 100,
            cachedAt = cachedAt
        )
}