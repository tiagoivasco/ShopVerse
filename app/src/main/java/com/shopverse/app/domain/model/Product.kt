package com.shopverse.app.domain.model

/**
 * Product - Entidade de Domínio
 * 
 * DECISÃO: Entidade pura, sem dependências do Android ou bibliotecas externas
 * - Representa o conceito de negócio "Produto"
 * - Imutável (data class)
 * - Tipos Kotlin nativos
 */
data class Product(
    val id: Int,
    val title: String,
    val price: Double,
    val description: String,
    val category: String,
    val imageUrl: String,
    val rating: Rating
) {
    data class Rating(
        val rate: Double,
        val count: Int
    )
}
