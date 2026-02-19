package com.shopverse.app.presentation.splash

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shopverse.app.domain.usecase.auth.IsLoggedInUseCase
import com.shopverse.app.presentation.theme.Blue
import com.shopverse.app.presentation.theme.Purple
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

// ViewModel
class SplashViewModel(
    private val isLoggedInUseCase: IsLoggedInUseCase
) : ViewModel() {
    
    private val _navigationState = MutableStateFlow<SplashNavigationState>(SplashNavigationState.Loading)
    val navigationState: StateFlow<SplashNavigationState> = _navigationState
    
    init {
        checkAuthStatus()
    }
    
    private fun checkAuthStatus() {
        viewModelScope.launch {
            delay(2000)
            val isLoggedIn = isLoggedInUseCase()
            _navigationState.value = if (isLoggedIn) {
                SplashNavigationState.NavigateToHome
            } else {
                SplashNavigationState.NavigateToLogin
            }
        }
    }
}

sealed class SplashNavigationState {
    object Loading : SplashNavigationState()
    object NavigateToLogin : SplashNavigationState()
    object NavigateToHome : SplashNavigationState()
}

// Screen
@Composable
fun SplashScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToHome: () -> Unit,
    viewModel: SplashViewModel = koinViewModel()
) {
    val navigationState by viewModel.navigationState.collectAsStateWithLifecycle()
    
    val scale by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(1000), label = ""
    )
    
    LaunchedEffect(navigationState) {
        when (navigationState) {
            SplashNavigationState.NavigateToLogin -> onNavigateToLogin()
            SplashNavigationState.NavigateToHome -> onNavigateToHome()
            else -> {}
        }
    }
    
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(Purple, Blue))),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.scale(scale)
        ) {
            Text(
                text = "🛍️",
                fontSize = 80.sp
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "ShopVerse",
                fontSize = 40.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Spacer(modifier = Modifier.height(24.dp))
            CircularProgressIndicator(color = MaterialTheme.colorScheme.onPrimary)
        }
    }
}
