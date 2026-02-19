package com.shopverse.app.domain.usecase.auth

import com.shopverse.app.domain.model.AuthToken
import com.shopverse.app.domain.repository.AuthRepository

class LoginUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(username: String, password: String): Result<AuthToken> {
        // Validações de negócio
        if (username.isBlank()) {
            return Result.failure(Exception("Username não pode estar vazio"))
        }
        if (password.length < 3) {
            return Result.failure(Exception("Senha deve ter no mínimo 3 caracteres"))
        }
        return repository.login(username, password)
    }
}

class LogoutUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Result<Unit> = repository.logout()
}

class IsLoggedInUseCase(private val repository: AuthRepository) {
    suspend operator fun invoke(): Boolean = repository.isLoggedIn()
}
