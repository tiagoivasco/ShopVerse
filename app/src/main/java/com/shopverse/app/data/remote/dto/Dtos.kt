package com.shopverse.app.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTOs - Data Transfer Objects da API
 * 
 * DECISÃO: DTOs separados das entidades de domínio
 * - API pode mudar sem afetar domínio
 * - Mapper converte DTO → Domain
 */
data class ProductDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("title")
    val title: String,
    @SerializedName("price")
    val price: Double,
    @SerializedName("description")
    val description: String,
    @SerializedName("category")
    val category: String,
    @SerializedName("image")
    val image: String,
    @SerializedName("rating")
    val rating: RatingDto
) {
    data class RatingDto(
        @SerializedName("rate")
        val rate: Double,
        @SerializedName("count")
        val count: Int
    )
}

data class LoginRequestDto(
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String
)

data class LoginResponseDto(
    @SerializedName("token")
    val token: String
)

data class UserDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("email")
    val email: String,
    @SerializedName("username")
    val username: String,
    @SerializedName("password")
    val password: String,
    @SerializedName("name")
    val name: NameDto,
    @SerializedName("address")
    val address: AddressDto,
    @SerializedName("phone")
    val phone: String
) {
    data class NameDto(
        @SerializedName("firstname")
        val firstname: String,
        @SerializedName("lastname")
        val lastname: String
    )
    
    data class AddressDto(
        @SerializedName("city")
        val city: String,
        @SerializedName("street")
        val street: String,
        @SerializedName("number")
        val number: Int,
        @SerializedName("zipcode")
        val zipcode: String,
        @SerializedName("geolocation")
        val geolocation: GeoLocationDto
    ) {
        data class GeoLocationDto(
            @SerializedName("lat")
            val lat: String,
            @SerializedName("long")
            val long: String
        )
    }
}
