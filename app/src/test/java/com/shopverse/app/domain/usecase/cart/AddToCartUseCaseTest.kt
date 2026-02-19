package com.shopverse.app.domain.usecase.cart

import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.repository.CartRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class AddToCartUseCaseTest {

    private lateinit var repository: CartRepository
    private lateinit var useCase: AddToCartUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = AddToCartUseCase(repository)
    }

    @Test
    fun `deve adicionar produto ao carrinho com sucesso`() = runTest {
        // Given
        val product = createTestProduct()
        coEvery { repository.addToCart(any(), any()) } returns Result.success(Unit)

        // When
        val result = useCase(product, quantity = 2)

        // Then
        assertTrue(result.isSuccess)
        coVerify { repository.addToCart(product, 2) }
    }

    @Test
    fun `deve falhar quando quantidade é zero`() = runTest {
        // Given
        val product = createTestProduct()

        // When/Then
        try {
            useCase(product, quantity = 0)
            fail("Deveria ter lançado IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            // Sucesso - esperado
            assertEquals("Quantity must be positive", e.message)
        }
    }

    @Test
    fun `deve falhar quando quantidade é negativa`() = runTest {
        // Given
        val product = createTestProduct()

        // When/Then
        try {
            useCase(product, quantity = -1)
            fail("Deveria ter lançado IllegalArgumentException")
        } catch (e: IllegalArgumentException) {
            // Sucesso - esperado
            assertEquals("Quantity must be positive", e.message)
        }
    }

    @Test
    fun `deve usar quantidade padrão 1 quando não especificado`() = runTest {
        // Given
        val product = createTestProduct()
        coEvery { repository.addToCart(any(), any()) } returns Result.success(Unit)

        // When
        useCase(product)

        // Then
        coVerify { repository.addToCart(product, 1) }
    }

    private fun createTestProduct() = Product(
        id = 1,
        title = "Test Product",
        price = 29.99,
        description = "Test",
        category = "test",
        imageUrl = "test.jpg",
        rating = Product.Rating(4.5, 100)
    )
}