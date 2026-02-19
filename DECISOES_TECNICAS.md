# 🏗️ Decisões Técnicas - ShopVerse

Este documento explica **TODAS** as decisões técnicas tomadas no projeto, com justificativas baseadas em princípios de engenharia de software.

---

## 📐 Arquitetura: Clean Architecture

### Decisão
Usar Clean Architecture com 3 camadas: **Domain**, **Data**, **Presentation**.

### Por quê?

**1. Separação de Responsabilidades**
```
Domain  → Regras de negócio (o QUE o app faz)
Data    → Como buscar/salvar dados (ONDE vêm os dados)
Presentation → Como mostrar para usuário (COMO exibir)
```

**2. Testabilidade**
- Domain testável sem Android (JUnit puro)
- Data mockável (interfaces)
- Presentation testável (ViewModels)

**3. Manutenibilidade**
- Mudança na API? → Apenas Data layer
- Nova regra de negócio? → Apenas Domain
- Redesign UI? → Apenas Presentation

**4. Escalabilidade**
- Fácil adicionar features
- Múltiplos devs podem trabalhar em paralelo
- Módulos podem ser separados depois

### Alternativas Consideradas

**MVVM simples**
- ❌ ViewModel chamaria Repository direto
- ❌ Lógica de negócio ficaria espalhada
- ✅ Mais simples para apps pequenos

**MVI (Model-View-Intent)**
- ✅ Unidirecional, previsível
- ❌ Mais complexo
- ❌ Overkill para este app

**Escolha: Clean Architecture**
- Balanço perfeito entre simplicidade e escalabilidade
- Padrão da indústria
- Fácil onboarding de novos devs

---

## 🎯 Domain Layer

### 1. Entities Puras (Kotlin nativo)

**Decisão**: Entities sem dependências Android

```kotlin
data class Product(
    val id: Int,
    val title: String,
    // Apenas tipos Kotlin
)
```

**Por quê?**
- ✅ Testável em JUnit (sem Robolectric)
- ✅ Rápido de compilar
- ✅ Pode rodar em backend (KMP)
- ✅ Sem acoplamento com frameworks

### 2. Repository = Interface

**Decisão**: Repository como interface no Domain

```kotlin
interface ProductRepository {
    suspend fun getProducts(): Result<List<Product>>
}
```

**Por quê?**
- ✅ **Dependency Inversion Principle** (SOLID)
- ✅ Domain não depende de implementação
- ✅ Facilita mocking em testes
- ✅ Pode trocar implementação (API → Mock)

### 3. Use Cases

**Decisão**: Um Use Case por operação

```kotlin
class GetProductsUseCase(private val repo: ProductRepository) {
    suspend operator fun invoke() = repo.getProducts()
}
```

**Por quê?**
- ✅ **Single Responsibility** (SOLID)
- ✅ Lógica de negócio isolada
- ✅ Fácil de testar
- ✅ Reutilizável

**Alternativa**: ViewModel chamar Repository direto
- ❌ Lógica ficaria no ViewModel
- ❌ Mais difícil de testar
- ❌ Não reutilizável

### 4. Result<T> para Tratamento de Erro

**Decisão**: Usar `Result<T>` do Kotlin

```kotlin
suspend fun getProducts(): Result<List<Product>>
```

**Por quê?**
- ✅ Explicita possibilidade de erro
- ✅ Type-safe
- ✅ Força tratamento
- ✅ Sem exceptions não tratadas

**Alternativa**: Lançar exceptions
- ❌ Fácil esquecer try/catch
- ❌ Não documentado na assinatura

---

## 💾 Data Layer

### 1. DTOs Separados de Entities

**Decisão**: DTO (Data Transfer Object) ≠ Entity

```kotlin
// DTO (API)
data class ProductDto(
    @SerializedName("id") val id: Int,
    // Annotations da API
)

// Entity (Domain)
data class Product(
    val id: Int,
    // Sem annotations
)
```

**Por quê?**
- ✅ **Open/Closed Principle** (SOLID)
- ✅ API muda → DTO muda → Entity não
- ✅ Domain limpo de annotations
- ✅ Controle total sobre conversão

**Alternativa**: Usar mesma classe
- ❌ Annotations poluem Domain
- ❌ Mudança na API quebra Domain

### 2. Mappers (Extension Functions)

**Decisão**: Extension functions para converter

```kotlin
fun ProductDto.toDomain(): Product {
    return Product(id = id, ...)
}
```

**Por quê?**
- ✅ Lê naturalmente: `dto.toDomain()`
- ✅ Sem classe extra
- ✅ Fácil de testar
- ✅ Transformações centralizadas

### 3. Repository Pattern com Cache

**Decisão**: Tentar cache primeiro, depois API

```kotlin
override suspend fun getProducts(): Result<List<Product>> {
    try {
        // 1. Tenta API
        val products = api.getProducts()
        // 2. Salva cache
        cache.save(products)
        return Result.success(products)
    } catch (e: Exception) {
        // 3. Fallback para cache
        val cached = cache.get()
        return if (cached.isNotEmpty()) {
            Result.success(cached)
        } else {
            Result.failure(e)
        }
    }
}
```

**Por quê?**
- ✅ **Offline-first**: Funciona sem internet
- ✅ Performance: Cache é mais rápido
- ✅ UX: Sempre mostra algo
- ✅ Economia de dados

**Alternativa**: Sempre buscar da API
- ❌ Não funciona offline
- ❌ Mais lento
- ❌ Gasta dados

### 4. Room para Cache

**Decisão**: Room ao invés de SharedPreferences

**Por quê?**
- ✅ Type-safe (compile-time checking)
- ✅ Queries SQL (buscar, filtrar)
- ✅ Relações entre tabelas
- ✅ Migration automático

**SharedPreferences seria:**
- ❌ Apenas key-value
- ❌ Sem tipo (tudo String)
- ❌ Difícil queries complexas

### 5. DataStore para Preferences

**Decisão**: DataStore ao invés de SharedPreferences

**Por quê?**
- ✅ Assíncrono (não bloqueia UI)
- ✅ Type-safe
- ✅ Flow (observável)
- ✅ Mais moderno

**SharedPreferences:**
- ❌ Síncrono (bloqueia)
- ❌ Não type-safe
- ❌ API antiga

---

## 💉 Dependency Injection: Koin

### Decisão
Usar Koin ao invés de Dagger/Hilt

### Por quê?

**Koin**
- ✅ Configuração em 5 minutos
- ✅ Sem geração de código
- ✅ Runtime (mais fácil debug)
- ✅ Curva de aprendizado suave
- ✅ Suficiente para 99% dos apps

**Dagger/Hilt**
- ✅ Compile-time (erros antes de rodar)
- ✅ Performance ligeiramente melhor
- ❌ Complexo de configurar
- ❌ Muito boilerplate
- ❌ Curva de aprendizado íngreme

**Para este app**: Koin é perfeito
- App médio porte
- Performance não crítica
- Simplicidade > Performance marginal

### Módulos Separados

**Decisão**: Um módulo por responsabilidade

```kotlin
networkModule     // Retrofit, OkHttp
databaseModule    // Room, DataStore
repositoryModule  // Repository implementations
useCaseModule     // Use Cases
viewModelModule   // ViewModels
```

**Por quê?**
- ✅ **Single Responsibility** (SOLID)
- ✅ Fácil encontrar dependências
- ✅ Pode carregar módulos condicionalmente
- ✅ Testes podem usar módulos mockados

---

## 🎨 Presentation Layer

### 1. MVVM com ViewModels

**Decisão**: ViewModel para cada tela

**Por quê?**
- ✅ Sobrevive a rotações
- ✅ Lifecycle-aware
- ✅ Padrão recomendado pelo Google
- ✅ Separa UI de lógica

### 2. StateFlow ao invés de LiveData

**Decisão**: Usar StateFlow

```kotlin
private val _state = MutableStateFlow(State.Loading)
val state: StateFlow<State> = _state.asStateFlow()
```

**Por quê?**
- ✅ Nativo do Kotlin (não Android)
- ✅ Sempre tem valor (não nullable)
- ✅ Melhor integração com Compose
- ✅ Operadores de Flow disponíveis

**LiveData:**
- ❌ Apenas Android
- ❌ Pode ser null
- ❌ Menos operadores

### 3. Jetpack Compose 100%

**Decisão**: Zero XML de layout

**Por quê?**
- ✅ UI declarativa (mais fácil raciocinar)
- ✅ Menos código
- ✅ State management integrado
- ✅ Recomposição automática
- ✅ Futuro do Android

**XML:**
- ❌ Imperativo (difícil prever estado)
- ❌ Mais boilerplate
- ❌ findViewById, ViewBinding
- ❌ Sem futuro (Google parou)

### 4. Single Activity Architecture

**Decisão**: 1 Activity, múltiplas Screens (Composables)

**Por quê?**
- ✅ Navegação mais simples
- ✅ Transições mais suaves
- ✅ Sem overhead de Activities
- ✅ Mais leve

**Multiple Activities:**
- ❌ Intent overhead
- ❌ Cada uma tem lifecycle
- ❌ Mais complexo compartilhar estado

### 5. Navigation Compose

**Decisão**: Usar NavHost para navegação

**Por quê?**
- ✅ Type-safe (sealed classes)
- ✅ Deep links fáceis
- ✅ Backstack gerenciado
- ✅ Integração com Compose

### 6. Bottom Navigation

**Decisão**: BottomNavigationBar para tabs principais

**Por quê?**
- ✅ Padrão Material Design
- ✅ Familiar para usuários
- ✅ Rápido trocar entre seções
- ✅ Estado preservado entre tabs

---

## ⚡ Performance

### 1. LazyVerticalGrid

**Decisão**: LazyGrid ao invés de Column + forEachIndex

**Por quê?**
- ✅ Renderiza apenas visíveis
- ✅ Reciclagem automática
- ✅ Scroll suave mesmo com 1000 itens
- ✅ Menos memória

**Column:**
- ❌ Renderiza tudo
- ❌ Trava com muitos itens

### 2. Coil para Imagens

**Decisão**: Coil ao invés de Glide/Picasso

**Por quê?**
- ✅ Escrito em Kotlin
- ✅ Coroutines nativo
- ✅ Compose integration
- ✅ Mais leve

### 3. Cache de Imagens

**Decisão**: Cache automático de imagens

**Por quê?**
- ✅ Não baixa novamente
- ✅ Funciona offline
- ✅ Economiza dados
- ✅ Mais rápido

### 4. Paginação

**Decisão**: Carregar 20 itens por vez

**Por quê?**
- ✅ Primeira tela rápida
- ✅ Menos memória inicial
- ✅ Scroll infinito UX moderna

**Carregar tudo:**
- ❌ Demora muito
- ❌ Usa muita memória
- ❌ Ruim em conexões lentas

---

## 🔐 Segurança

### 1. HTTPS Obrigatório

**Decisão**: usesCleartextTraffic = false

**Por quê?**
- ✅ Dados criptografados
- ✅ Previne man-in-the-middle
- ✅ Padrão da indústria

### 2. Token em DataStore

**Decisão**: Salvar token JWT

**Por quê?**
- ✅ Persistente entre sessões
- ✅ Fácil de limpar (logout)

**Para produção real:**
- Usar EncryptedDataStore
- Adicionar biometria
- Timeout automático

### 3. ProGuard em Release

**Decisão**: Ofuscar código em produção

**Por quê?**
- ✅ Dificulta engenharia reversa
- ✅ Reduz tamanho do APK
- ✅ Otimizações extras

---

## 📊 Gerenciamento de Estado

### 1. States Explícitos

**Decisão**: Sealed classes para estados

```kotlin
sealed class LoginState {
    object Idle : LoginState()
    object Loading : LoginState()
    object Success : LoginState()
    data class Error(val message: String) : LoginState()
}
```

**Por quê?**
- ✅ Todos estados conhecidos (compile-time)
- ✅ When exhaustivo
- ✅ Type-safe
- ✅ Fácil adicionar estados

### 2. Unidirectional Data Flow

**Decisão**: UI → ViewModel → UseCase → Repository

**Por quê?**
- ✅ Previsível
- ✅ Fácil debugar
- ✅ Evita estados inconsistentes

---

## 🧪 Testabilidade

### 1. Interfaces para Tudo

**Decisão**: Repository, UseCase = interfaces

**Por quê?**
- ✅ Fácil mockar
- ✅ Testes rápidos (sem DB/API real)
- ✅ Testes isolados

### 2. Use Cases Simples

**Decisão**: Use Cases pequenos

**Por quê?**
- ✅ Teste unitário rápido
- ✅ Fácil de entender
- ✅ Uma responsabilidade

### 3. ViewModels com Coroutines

**Decisão**: viewModelScope + runTest

**Por quê?**
- ✅ Testes síncronos
- ✅ Turbine para Flow
- ✅ Rápido de rodar

---

## 📈 Decisões de UX

### 1. Loading States Claros

**Decisão**: Mostrar loading, não travar

**Por quê?**
- ✅ Usuário sabe que algo está acontecendo
- ✅ Não parece travado
- ✅ Pode cancelar se quiser

### 2. Offline Support

**Decisão**: Cache → Funciona sem internet

**Por quê?**
- ✅ Melhor UX
- ✅ Nem sempre tem internet boa
- ✅ Economiza dados

### 3. Error Handling

**Decisão**: Erros com ação (retry)

**Por quê?**
- ✅ Usuário pode resolver
- ✅ Não fica preso
- ✅ Mensagem clara

---

## 🔄 Trade-offs Aceitos

### 1. Koin vs Dagger
- **Trade-off**: Runtime DI vs Compile-time
- **Aceitamos**: Runtime (mais simples)
- **Ganhamos**: Velocidade de desenvolvimento

### 2. Cache Simple vs Paging3
- **Trade-off**: Implementação custom vs library
- **Aceitamos**: Custom (mais controle)
- **Ganhamos**: Simplicidade, sem dependência

### 3. DataStore vs EncryptedDataStore
- **Trade-off**: Simplicidade vs Segurança máxima
- **Aceitamos**: DataStore normal (demo)
- **Nota**: Produção deveria usar Encrypted

---

## 📝 Conclusão

Cada decisão foi tomada pensando em:

1. **Manutenibilidade** - Fácil de entender e modificar
2. **Testabilidade** - Fácil de testar
3. **Performance** - Rápido e eficiente
4. **Escalabilidade** - Cresce sem quebrar
5. **Simplicidade** - Complexidade apenas quando necessário

**Princípio guia**: SOLID + Clean Architecture + Pragmatismo

Nem sempre seguir 100% os padrões é melhor. Às vezes simplicidade vence.

Mas neste projeto, **todos** os padrões foram aplicados **com propósito**.

---

**Resultado**: Código profissional, escalável e manutenível! 🚀
