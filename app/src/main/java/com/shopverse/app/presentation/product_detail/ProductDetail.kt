package com.shopverse.app.presentation.product_detail

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import coil.compose.AsyncImage
import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.usecase.cart.AddToCartUseCase
import com.shopverse.app.domain.usecase.product.GetProductByIdUseCase
import com.shopverse.app.presentation.theme.Green
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel
import org.koin.core.parameter.parametersOf

class ProductDetailViewModel(
    private val productId: Int,
    private val getProductByIdUseCase: GetProductByIdUseCase,
    private val addToCartUseCase: AddToCartUseCase
) : ViewModel() {
    
    private val _state = MutableStateFlow<ProductDetailState>(ProductDetailState.Loading)
    val state: StateFlow<ProductDetailState> = _state
    
    private val _quantity = MutableStateFlow(1)
    val quantity: StateFlow<Int> = _quantity
    
    init {
        loadProduct()
    }
    
    private fun loadProduct() {
        viewModelScope.launch {
            getProductByIdUseCase(productId)
                .onSuccess { _state.value = ProductDetailState.Success(it) }
                .onFailure { _state.value = ProductDetailState.Error(it.message ?: "Erro") }
        }
    }
    
    fun incrementQuantity() { _quantity.value++ }
    fun decrementQuantity() { if (_quantity.value > 1) _quantity.value-- }
    
    fun addToCart(product: Product) {
        viewModelScope.launch {
            addToCartUseCase(product, _quantity.value)
        }
    }
}

sealed class ProductDetailState {
    object Loading : ProductDetailState()
    data class Success(val product: Product) : ProductDetailState()
    data class Error(val message: String) : ProductDetailState()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProductDetailScreen(
    productId: Int,
    onNavigateBack: () -> Unit,
    onNavigateToCart: () -> Unit,
    viewModel: ProductDetailViewModel = koinViewModel { parametersOf(productId) }
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val quantity by viewModel.quantity.collectAsStateWithLifecycle()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detalhes") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, null)
                    }
                }
            )
        }
    ) { padding ->
        when (val s = state) {
            is ProductDetailState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ProductDetailState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Erro: ${s.message}")
                }
            }
            is ProductDetailState.Success -> {
                Column(Modifier.fillMaxSize().padding(padding)) {
                    AsyncImage(
                        model = s.product.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxWidth().height(300.dp),
                        contentScale = ContentScale.Fit
                    )
                    Column(Modifier.padding(16.dp).weight(1f)) {
                        Text(s.product.title, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text("$${s.product.price}", style = MaterialTheme.typography.headlineMedium, color = Green, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(16.dp))
                        Text("Descrição", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        Spacer(Modifier.height(8.dp))
                        Text(s.product.description)
                    }
                    Row(
                        Modifier.fillMaxWidth().padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { viewModel.decrementQuantity() }) {
                                Icon(Icons.Default.Remove, null)
                            }
                            Text("$quantity", style = MaterialTheme.typography.titleLarge, modifier = Modifier.padding(horizontal = 16.dp))
                            IconButton(onClick = { viewModel.incrementQuantity() }) {
                                Icon(Icons.Default.Add, null)
                            }
                        }
                        Button(onClick = {
                            viewModel.addToCart(s.product)
                            onNavigateToCart()
                        }) {
                            Text("Adicionar ao Carrinho")
                        }
                    }
                }
            }
        }
    }
}
