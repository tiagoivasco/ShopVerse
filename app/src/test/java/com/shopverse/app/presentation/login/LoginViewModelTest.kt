package com.shopverse.app.presentation.login

import com.shopverse.app.domain.model.AuthToken
import com.shopverse.app.domain.usecase.auth.LoginUseCase
import com.shopverse.app.presentation.auth.login.LoginViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.*
import org.junit.After
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LoginViewModelTest {

    private lateinit var loginUseCase: LoginUseCase
    private lateinit var viewModel: LoginViewModel

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        loginUseCase = mockk()
        viewModel = LoginViewModel(loginUseCase)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `deve atualizar username`() {
        // When
        viewModel.onUsernameChange("test_user")

        // Then
        assertEquals("test_user", viewModel.state.value.username)
    }

    @Test
    fun `deve atualizar password`() {
        // When
        viewModel.onPasswordChange("test_pass")

        // Then
        assertEquals("test_pass", viewModel.state.value.password)
    }

    @Test
    fun `deve fazer login com sucesso`() = runTest {
        // Given
        coEvery { loginUseCase(any(), any()) } returns Result.success(AuthToken("token", 1))
        viewModel.onUsernameChange("mor_2314")
        viewModel.onPasswordChange("83r5^_")

        // When
        viewModel.onLogin()

        // Then
        assertFalse(viewModel.state.value.isLoading)
        assertTrue(viewModel.state.value.loginSuccess)
        assertNull(viewModel.state.value.error)
        coVerify { loginUseCase("mor_2314", "83r5^_") }
    }

    @Test
    fun `deve mostrar erro quando login falha`() = runTest {
        // Given
        coEvery { loginUseCase(any(), any()) } returns Result.failure(Exception("Credenciais inválidas"))
        viewModel.onUsernameChange("wrong")
        viewModel.onPasswordChange("wrong")

        // When
        viewModel.onLogin()

        // Then
        assertFalse(viewModel.state.value.isLoading)
        assertFalse(viewModel.state.value.loginSuccess)
        assertEquals("Credenciais inválidas", viewModel.state.value.error)
    }

    @Test
    fun `deve limpar erro ao alterar campos`() = runTest {
        // Given
        coEvery { loginUseCase(any(), any()) } returns Result.failure(Exception("Error"))
        viewModel.onLogin()

        // When
        viewModel.onUsernameChange("new_username")

        // Then
        assertNull(viewModel.state.value.error)
    }
}