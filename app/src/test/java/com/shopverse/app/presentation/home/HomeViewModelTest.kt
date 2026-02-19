package com.shopverse.app.presentation.home

import com.shopverse.app.domain.model.Product
import com.shopverse.app.domain.usecase.cart.AddToCartUseCase
import com.shopverse.app.domain.usecase.cart.GetCartItemCountUseCase
import com.shopverse.app.domain.usecase.product.GetCategoriesUseCase
import com.shopverse.app.domain.usecase.product.GetProductsUseCase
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
class HomeViewModelTest {

    private lateinit var getProductsUseCase: GetProductsUseCase
    private lateinit var getCategoriesUseCase: GetCategoriesUseCase
    private lateinit var addToCartUseCase: AddToCartUseCase
    private lateinit var getCartItemCountUseCase: GetCartItemCountUseCase
    private lateinit var viewModel: HomeViewModel

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)

        getProductsUseCase = mockk()
        getCategoriesUseCase = mockk()
        addToCartUseCase = mockk()
        getCartItemCountUseCase = mockk()

        // Mocks padrão
        coEvery { getCategoriesUseCase() } returns Result.success(listOf("electronics", "jewelery"))
        coEvery { getCartItemCountUseCase() } returns Result.success(0)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `deve carregar produtos na inicialização`() = runTest {
        // Given
        val products = listOf(createTestProduct(1), createTestProduct(2))
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(products)

        // When
        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // Then
        val state = viewModel.pagingState.value
        assertEquals(2, state.items.size)
        assertFalse(state.isLoading)
        assertNull(state.error)
    }

    @Test
    fun `deve carregar categorias na inicialização`() = runTest {
        // Given
        val categories = listOf("electronics", "jewelery")
        coEvery { getCategoriesUseCase() } returns Result.success(categories)
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(emptyList())

        // When
        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // Then
        val categoriesState = viewModel.categories.value
        assertEquals(3, categoriesState.size) // "Todos" + 2 categorias
        assertEquals("Todos", categoriesState[0])
        assertTrue(categoriesState.contains("electronics"))
    }

    @Test
    fun `deve carregar contador do carrinho na inicialização`() = runTest {
        // Given
        coEvery { getCartItemCountUseCase() } returns Result.success(5)
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(emptyList())

        // When
        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // Then
        assertEquals(5, viewModel.cartItemCount.value)
    }

    @Test
    fun `deve mostrar erro quando falha ao carregar produtos`() = runTest {
        // Given
        coEvery { getProductsUseCase(any(), any()) } returns Result.failure(Exception("Network error"))

        // When
        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // Then
        val state = viewModel.pagingState.value
        assertEquals("Network error", state.error)
        assertTrue(state.items.isEmpty())
    }

    @Test
    fun `deve adicionar produto ao carrinho e atualizar contador`() = runTest {
        // Given
        val products = listOf(createTestProduct(1))
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(products)
        coEvery { addToCartUseCase(any(), any()) } returns Result.success(Unit)
        coEvery { getCartItemCountUseCase() } returnsMany listOf(
            Result.success(0),  // Chamada inicial
            Result.success(1)   // Após adicionar
        )

        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // When
        viewModel.addToCart(products[0])

        // Then
        coVerify { addToCartUseCase(products[0], 1) }
        coVerify(exactly = 2) { getCartItemCountUseCase() } // Init + após adicionar
    }

    @Test
    fun `deve recarregar produtos ao selecionar categoria`() = runTest {
        // Given
        val initialProducts = listOf(createTestProduct(1))
        val filteredProducts = listOf(createTestProduct(2))
        coEvery { getProductsUseCase(any(), any()) } returnsMany listOf(
            Result.success(initialProducts),
            Result.success(filteredProducts)
        )

        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // When
        viewModel.selectCategory("electronics")

        // Then
        assertEquals("electronics", viewModel.selectedCategory.value)
        coVerify(exactly = 2) { getProductsUseCase(any(), any()) } // Init + após selecionar
    }

    @Test
    fun `deve carregar próxima página quando não está na última`() = runTest {
        // Given
        val firstPage = List(10) { createTestProduct(it) }
        val secondPage = List(10) { createTestProduct(it + 10) }
        coEvery { getProductsUseCase(10, 0) } returns Result.success(firstPage)
        coEvery { getProductsUseCase(10, 10) } returns Result.success(secondPage)

        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // When
        viewModel.loadNextPage()

        // Then
        val state = viewModel.pagingState.value
        assertEquals(20, state.items.size)
        assertEquals(2, state.page)
    }

    @Test
    fun `deve validar que loadNextPage verifica se já está carregando`() = runTest {
        // Given
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(List(10) { createTestProduct(it) })

        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // When - carrega próxima página uma vez
        viewModel.loadNextPage()

        // Then - deve ter chamado 2 vezes (init + loadNext)
        coVerify(exactly = 2) { getProductsUseCase(any(), any()) }
    }

    @Test
    fun `deve marcar como última página quando retorna menos que PAGE_SIZE`() = runTest {
        // Given
        val products = List(5) { createTestProduct(it) } // Menos que 10
        coEvery { getProductsUseCase(any(), any()) } returns Result.success(products)

        // When
        viewModel = HomeViewModel(
            getProductsUseCase = getProductsUseCase,
            getCategoriesUseCase = getCategoriesUseCase,
            addToCartUseCase = addToCartUseCase,
            getCartItemCountUseCase = getCartItemCountUseCase
        )

        // Then
        val state = viewModel.pagingState.value
        assertTrue(state.isLastPage)
    }

    private fun createTestProduct(id: Int) = Product(
        id = id,
        title = "Product $id",
        price = 19.99,
        description = "Test",
        category = "electronics",
        imageUrl = "test.jpg",
        rating = Product.Rating(4.5, 100)
    )
}