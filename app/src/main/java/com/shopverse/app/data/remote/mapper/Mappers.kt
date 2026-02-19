package com.shopverse.app.data.remote.mapper

import com.shopverse.app.data.remote.dto.ProductDto
import com.shopverse.app.data.remote.dto.UserDto
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.model.User

/**
 * Mappers - Convertem DTOs em entidades de Domain
 * 
 * DECISÃO: Extension functions para clareza
 * - Fácil de testar
 * - Separação de responsabilidades
 * - Transformações em um só lugar
 */

fun ProductDto.toDomain(): Product {
    return Product(
        id = id,
        title = title,
        price = price,
        description = description,
        category = category,
        imageUrl = image,
        rating = Product.Rating(
            rate = rating.rate,
            count = rating.count
        )
    )
}

fun UserDto.toDomain(): User {
    return User(
        id = id,
        email = email,
        username = username,
        firstName = name.firstname,
        lastName = name.lastname,
        phone = phone,
        address = User.Address(
            city = address.city,
            street = address.street,
            number = address.number,
            zipcode = address.zipcode
        )
    )
}
