package com.shopverse.app.presentation.profile

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewModelScope
import com.shopverse.app.domain.model.User
import com.shopverse.app.domain.usecase.auth.LogoutUseCase
import com.shopverse.app.domain.usecase.user.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.koin.androidx.compose.koinViewModel

class ProfileViewModel(
    private val getUserProfileUseCase: GetUserProfileUseCase,
    private val getCurrentUserIdUseCase: GetCurrentUserIdUseCase,
    private val logoutUseCase: LogoutUseCase
) : ViewModel() {
    
    private val _user = MutableStateFlow<User?>(null)
    val user: StateFlow<User?> = _user
    
    init {
        loadUser()
    }
    
    private fun loadUser() {
        viewModelScope.launch {
            val userId = getCurrentUserIdUseCase() ?: 1
            getUserProfileUseCase(userId).onSuccess { _user.value = it }
        }
    }
    
    fun logout(onLogoutComplete: () -> Unit) {
        viewModelScope.launch {
            logoutUseCase()
            onLogoutComplete()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    onNavigateToLogin: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = koinViewModel()
) {
    val user by viewModel.user.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text("Sair") },
            text = { Text("Deseja realmente sair?") },
            confirmButton = {
                TextButton(onClick = { viewModel.logout(onNavigateToLogin) }) { Text("Sim") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) { Text("Não") }
            }
        )
    }
    
    Column(modifier.fillMaxSize()) {
        TopAppBar(title = { Text("Perfil") })
        
        user?.let { u ->
            Card(Modifier.fillMaxWidth().padding(16.dp)) {
                Column(Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("👤", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text(u.fullName, style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(u.email, style = MaterialTheme.typography.bodyMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("${u.address.city}, ${u.address.street}, ${u.address.number}", style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        
        LazyColumn(Modifier.weight(1f).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            item {
                ProfileMenuItem("📦 Meus Pedidos", onClick = {})
                ProfileMenuItem("❤️ Favoritos", onClick = {})
                ProfileMenuItem("📍 Endereços", onClick = {})
                ProfileMenuItem("💳 Pagamento", onClick = {})
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileMenuItem("🔔 Notificações", onClick = {})
                ProfileMenuItem("🌙 Modo Escuro", onClick = {})
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileMenuItem("❓ Ajuda", onClick = {})
                ProfileMenuItem("⭐ Avaliar App", onClick = {})
                Divider(Modifier.padding(vertical = 8.dp))
                ProfileMenuItem("🚪 Sair", onClick = { showLogoutDialog = true }, isDestructive = true)
            }
        }
    }
}

@Composable
fun ProfileMenuItem(
    text: String,
    onClick: () -> Unit,
    isDestructive: Boolean = false
) {
    Card(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isDestructive) MaterialTheme.colorScheme.errorContainer else MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text,
                color = if (isDestructive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
            Icon(Icons.Default.ChevronRight, null)
        }
    }
}
