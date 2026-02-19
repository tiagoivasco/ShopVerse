package com.shopverse.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.shopverse.app.domain.model.PagingState
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.usecase.cart.AddToCartUseCase
import com.shopverse.app.domain.usecase.cart.GetCartItemCountUseCase
import com.shopverse.app.domain.usecase.product.GetCategoriesUseCase
import com.shopverse.app.domain.usecase.product.GetProductsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class HomeViewModel(
    private val getProductsUseCase: GetProductsUseCase,
    private val getCategoriesUseCase: GetCategoriesUseCase,
    private val addToCartUseCase: AddToCartUseCase,
    private val getCartItemCountUseCase: GetCartItemCountUseCase
) : ViewModel() {
    
    companion object {
        private const val PAGE_SIZE = 10
    }
    
    private val _pagingState = MutableStateFlow(PagingState<Product>())
    val pagingState: StateFlow<PagingState<Product>> = _pagingState
    
    private val _categories = MutableStateFlow<List<String>>(emptyList())
    val categories: StateFlow<List<String>> = _categories
    
    private val _selectedCategory = MutableStateFlow("Todos")
    val selectedCategory: StateFlow<String> = _selectedCategory
    
    private val _cartItemCount = MutableStateFlow(0)
    val cartItemCount: StateFlow<Int> = _cartItemCount
    
    init {
        loadCategories()
        loadFirstPage()
        loadCartCount()
    }
    
    private fun loadCategories() {
        viewModelScope.launch {
            getCategoriesUseCase()
                .onSuccess { cats ->
                    _categories.value = listOf("Todos") + cats
                }
        }
    }
    
    fun loadFirstPage() {
        viewModelScope.launch {
            _pagingState.value = PagingState<Product>().setLoading()
            loadPage(offset = 0, isFirstPage = true)
        }
    }
    
    fun loadNextPage() {
        val current = _pagingState.value
        if (current.isLoading || current.isLastPage) return
        
        viewModelScope.launch {
            _pagingState.value = current.setLoading()
            val offset = current.page * PAGE_SIZE
            loadPage(offset = offset, isFirstPage = false)
        }
    }
    
    private suspend fun loadPage(offset: Int, isFirstPage: Boolean) {
        getProductsUseCase(limit = PAGE_SIZE, offset = offset)
            .onSuccess { products ->
                _pagingState.value = if (isFirstPage) {
                    PagingState(
                        items = products,
                        page = 1,
                        isLoading = false,
                        isLastPage = products.size < PAGE_SIZE
                    )
                } else {
                    _pagingState.value.appendItems(products)
                }
            }
            .onFailure { error ->
                _pagingState.value = _pagingState.value.setError(
                    error.message ?: "Erro ao carregar produtos"
                )
            }
    }
    
    fun selectCategory(category: String) {
        _selectedCategory.value = category
        // TODO: Implementar filtro por categoria
        loadFirstPage()
    }
    
    fun addToCart(product: Product) {
        viewModelScope.launch {
            addToCartUseCase(product, 1)
                .onSuccess {
                    loadCartCount()
                }
        }
    }
    
    private fun loadCartCount() {
        viewModelScope.launch {
            getCartItemCountUseCase()
                .onSuccess { count ->
                    _cartItemCount.value = count
                }
        }
    }
}
