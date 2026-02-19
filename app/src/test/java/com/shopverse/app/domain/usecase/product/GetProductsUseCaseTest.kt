package com.shopverse.app.domain.usecase.product

import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.repository.ProductRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class GetProductsUseCaseTest {

    private lateinit var repository: ProductRepository
    private lateinit var useCase: GetProductsUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = GetProductsUseCase(repository)
    }

    @Test
    fun `deve retornar lista de produtos com sucesso`() = runTest {
        // Given
        val expectedProducts = listOf(
            createTestProduct(1, "Product 1"),
            createTestProduct(2, "Product 2")
        )
        coEvery { repository.getProducts(any(), any()) } returns Result.success(expectedProducts)

        // When
        val result = useCase(limit = 10, offset = 0)

        // Then
        assertTrue(result.isSuccess)
        assertEquals(2, result.getOrNull()?.size)
        coVerify(exactly = 1) { repository.getProducts(10, 0) }
    }

    @Test
    fun `deve retornar erro quando repository falha`() = runTest {
        // Given
        val expectedException = Exception("Network error")
        coEvery { repository.getProducts(any(), any()) } returns Result.failure(expectedException)

        // When
        val result = useCase(limit = 10, offset = 0)

        // Then
        assertTrue(result.isFailure)
        assertEquals("Network error", result.exceptionOrNull()?.message)
    }

    @Test
    fun `deve usar valores padrão quando não especificado`() = runTest {
        // Given
        coEvery { repository.getProducts(any(), any()) } returns Result.success(emptyList())

        // When
        useCase()

        // Then
        coVerify { repository.getProducts(10, 0) }
    }

    private fun createTestProduct(id: Int, title: String) = Product(
        id = id,
        title = title,
        price = 19.99,
        description = "Test description",
        category = "electronics",
        imageUrl = "https://test.com/image.jpg",
        rating = Product.Rating(4.5, 100)
    )
}