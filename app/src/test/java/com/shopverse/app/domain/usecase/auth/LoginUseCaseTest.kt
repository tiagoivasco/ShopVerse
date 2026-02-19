package com.shopverse.app.domain.usecase.auth

import com.shopverse.app.domain.model.AuthToken
import com.shopverse.app.domain.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class LoginUseCaseTest {

    private lateinit var repository: AuthRepository
    private lateinit var useCase: LoginUseCase

    @Before
    fun setup() {
        repository = mockk()
        useCase = LoginUseCase(repository)
    }

    @Test
    fun `deve fazer login com sucesso`() = runTest {
        // Given
        val expectedToken = AuthToken("test_token", 1)
        coEvery { repository.login(any(), any()) } returns Result.success(expectedToken)

        // When
        val result = useCase("mor_2314", "83r5^_")

        // Then
        assertTrue(result.isSuccess)
        assertEquals("test_token", result.getOrNull()?.token)
    }

    @Test
    fun `deve falhar quando username está vazio`() = runTest {
        // When
        val result = useCase("", "password123")

        // Then
        assertTrue(result.isFailure)
        assertEquals("Username não pode estar vazio", result.exceptionOrNull()?.message)
    }

    @Test
    fun `deve falhar quando senha tem menos de 3 caracteres`() = runTest {
        // When
        val result = useCase("username", "12")

        // Then
        assertTrue(result.isFailure)
        assertEquals("Senha deve ter no mínimo 3 caracteres", result.exceptionOrNull()?.message)
    }

    @Test
    fun `deve aceitar senha com exatamente 3 caracteres`() = runTest {
        // Given
        val expectedToken = AuthToken("test_token", 1)
        coEvery { repository.login(any(), any()) } returns Result.success(expectedToken)

        // When
        val result = useCase("username", "123")

        // Then
        assertTrue(result.isSuccess)
    }
}