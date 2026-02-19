package com.shopverse.app.domain.usecase.user

import com.shopverse.app.domain.model.User
import com.shopverse.app.domain.repository.UserRepository

class GetUserProfileUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(userId: Int): Result<User> {
        return repository.getUserProfile(userId)
    }
}

class GetCurrentUserIdUseCase(private val repository: UserRepository) {
    suspend operator fun invoke(): Int? = repository.getCurrentUserId()
}
