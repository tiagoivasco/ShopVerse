package com.shopverse.app.di

import androidx.room.Room
import com.shopverse.app.data.local.database.ShopDatabase
import com.shopverse.app.data.local.datastore.PreferencesManager
import com.shopverse.app.data.remote.api.FakeStoreApi
import com.shopverse.app.data.repository.*
import com.shopverse.app.domain.repository.*
import com.shopverse.app.domain.usecase.auth.*
import com.shopverse.app.domain.usecase.cart.*
import com.shopverse.app.domain.usecase.product.*
import com.shopverse.app.domain.usecase.user.*
import com.shopverse.app.presentation.auth.login.LoginViewModel
import com.shopverse.app.presentation.cart.CartViewModel
import com.shopverse.app.presentation.home.HomeViewModel
import com.shopverse.app.presentation.product_detail.ProductDetailViewModel
import com.shopverse.app.presentation.profile.ProfileViewModel
import com.shopverse.app.presentation.splash.SplashViewModel
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import org.koin.android.ext.koin.androidContext
import org.koin.androidx.viewmodel.dsl.viewModel
import org.koin.dsl.module
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Network Module - Retrofit + OkHttp
 * 
 * DECISÃO: Singleton para Retrofit/OkHttp
 * - Reutiliza conexões
 * - Economiza memória
 * - Logging apenas em debug
 */
val networkModule = module {
    
    single {
        HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }
    }
    
    single {
        OkHttpClient.Builder()
            .addInterceptor(get<HttpLoggingInterceptor>())
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }
    
    single {
        Retrofit.Builder()
            .baseUrl(FakeStoreApi.BASE_URL)
            .client(get())
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
    
    single {
        get<Retrofit>().create(FakeStoreApi::class.java)
    }
}

val databaseModule = module {
    
    single {
        Room.databaseBuilder(
            androidContext(),
            ShopDatabase::class.java,
            ShopDatabase.DATABASE_NAME
        )
            .fallbackToDestructiveMigration()
            .build()
    }
    
    single { get<ShopDatabase>().productDao() }
    single { get<ShopDatabase>().cartDao() }
    single { get<ShopDatabase>().favoriteDao() }
    
    single { PreferencesManager(androidContext()) }
}


val repositoryModule = module {
    
    single<ProductRepository> {
        ProductRepositoryImpl(get(), get())
    }
    
    single<CartRepository> {
        CartRepositoryImpl(get())
    }
    
    single<AuthRepository> {
        AuthRepositoryImpl(get(), get())
    }
    
    single<UserRepository> {
        UserRepositoryImpl(get(), get())
    }
}

/**
 * UseCase Module - Casos de uso
 * 
 * DECISÃO: Factory ao invés de Single
 * - Cria nova instância a cada injeção
 * - Use cases são leves (apenas chamam repository)
 * - Evita estado compartilhado
 */
val useCaseModule = module {
    
    // Product
    factory { GetProductsUseCase(get()) }
    factory { GetProductByIdUseCase(get()) }
    factory { GetProductsByCategoryUseCase(get()) }
    factory { GetCategoriesUseCase(get()) }
    factory { SearchProductsUseCase(get()) }
    
    // Cart
    factory { GetCartUseCase(get()) }
    factory { AddToCartUseCase(get()) }
    factory { UpdateCartItemUseCase(get()) }
    factory { RemoveFromCartUseCase(get()) }
    factory { ClearCartUseCase(get()) }
    factory { GetCartItemCountUseCase(get()) }
    
    // Auth
    factory { LoginUseCase(get()) }
    factory { LogoutUseCase(get()) }
    factory { IsLoggedInUseCase(get()) }
    
    // User
    factory { GetUserProfileUseCase(get()) }
    factory { GetCurrentUserIdUseCase(get()) }
}

val viewModelModule = module {
    
    viewModel { SplashViewModel(get()) }
    viewModel { LoginViewModel(get()) }
    viewModel { HomeViewModel(get(), get(), get(), get()) }
    viewModel { parameters -> ProductDetailViewModel(parameters.get(), get(), get()) }
    viewModel { CartViewModel(get(), get(), get(), get()) }
    viewModel { ProfileViewModel(get(), get(), get()) }
}

val appModules = listOf(
    networkModule,
    databaseModule,
    repositoryModule,
    useCaseModule,
    viewModelModule
)
