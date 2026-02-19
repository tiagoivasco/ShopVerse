package com.shopverse.app.presentation

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.shopverse.app.presentation.navigation.AppNavigation
import com.shopverse.app.presentation.theme.ShopVerseTheme

/**
 * MainActivity - Activity principal
 * 
 * DECISÃO: Activity única (Single Activity Architecture)
 * - Navegação toda via Compose Navigation
 * - Mais leve e performático
 * - Estado gerenciado por Navigation
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ShopVerseTheme {
                AppNavigation()
            }
        }
    }
}
