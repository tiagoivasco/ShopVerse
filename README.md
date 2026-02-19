# ShopVerse - E-commerce Android App

![Kotlin](https://img.shields.io/badge/Kotlin-1.9.22-purple)
![Jetpack Compose](https://img.shields.io/badge/Compose-2024.02.00-green)
![Clean Architecture](https://img.shields.io/badge/Architecture-Clean-blue)
![SOLID](https://img.shields.io/badge/Principles-SOLID-red)

Um aplicativo Android de **e-commerce completo e funcional** construído com as melhores práticas.

---

## Features Implementadas

### Autenticação
- Login com FakeStore API
- Token JWT salvo em DataStore
- Verificação automática de login (Splash)
- Logout com limpeza de dados

### Home (Produtos)
- Lista de produtos em grid (2 colunas)
- Paginação (carrega 20 produtos)
- Filtro por categorias
- Imagens com cache (Coil)
- Adicionar ao carrinho direto da lista
- Preços destacados

### Detalhes do Produto
- Imagem grande
- Título, preço, descrição
- Seletor de quantidade
- Adicionar ao carrinho
- Navegação para carrinho

### Carrinho
- Persistência local (Room)
- Incrementar/decrementar quantidade
- Remover itens
- Limpar carrinho
- Cálculo de total automático
- Não perde ao fechar app

### Perfil
- Dados do usuário (nome, email, endereço)
- Menu de opções
- Logout com confirmação
- Carrega info da API

---

## Arquitetura

### Clean Architecture (3 Camadas)

```
┌─────────────────────────────────────────┐
│  PRESENTATION (UI)                      │
│  - Screens (Compose)                    │
│  - ViewModels                           │
│  - Navigation                           │
│  - Theme                                │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│  DOMAIN (Business Logic)                │
│  - Entities (Product, User, Cart...)    │
│  - Repository Interfaces                │
│  - Use Cases                            │
└──────────────┬──────────────────────────┘
               │
┌──────────────▼──────────────────────────┐
│  DATA (Data Sources)                    │
│  - Repository Implementations           │
│  - API (Retrofit)                       │
│  - Database (Room)                      │
│  - DataStore (Preferences)              │
└─────────────────────────────────────────┘
```

### Princípios SOLID Aplicados

**S - Single Responsibility**
- Cada classe tem UMA responsabilidade
- ViewModels apenas gerenciam UI state
- Use Cases apenas executam lógica de negócio
- Repositories apenas gerenciam dados

**O - Open/Closed**
- Interfaces abertas para extensão
- Repository pode ter múltiplas implementações
- Fácil adicionar novos Use Cases

**L - Liskov Substitution**
- Implementações respeitam contratos
- Mocks podem substituir implementations

**I - Interface Segregation**
- Interfaces específicas e focadas
- Sem métodos desnecessários

**D - Dependency Inversion**
- ViewModels dependem de Use Cases (abstração)
- Use Cases dependem de Repositories (interface)
- Nada depende de implementações concretas

---

## Tecnologias

### Core
- **Kotlin 1.9.22** - Linguagem moderna
- **Jetpack Compose** - UI declarativa
- **Material 3** - Design system
- **Coroutines** - Async/await
- **Flow** - Streams reativos

### Injeção de Dependências
- **Koin 3.5.3** - DI simples e eficiente

### Networking
- **Retrofit 2.9.0** - Cliente HTTP
- **OkHttp 4.12.0** - Logging, interceptors
- **Gson** - JSON serialization

### Persistência Local
- **Room 2.6.1** - Database SQLite
- **DataStore 1.0.0** - Preferences

### Imagens
- **Coil 2.5.0** - Async image loading

### Navegação
- **Navigation Compose 2.7.7** - Multi-screen navigation

---

## Telas

### 1. Splash Screen
- Logo animado
- Verifica se está logado
- Navega para Login ou Home

### 2. Login Screen
- Campos de username e password
- Validação em tempo real
- Loading state
- Credenciais de teste pré-preenchidas
- **Use: mor_2314 / 83r5^_**

### 3. Home Screen
- Grid de produtos (2 colunas)
- Chips de categorias
- Adicionar ao carrinho
- Navegação para detalhes

### 4. Product Detail Screen
- Imagem grande
- Descrição completa
- Seletor de quantidade
- Botão adicionar ao carrinho

### 5. Cart Screen
- Lista de itens
- Incrementar/decrementar quantidade
- Remover itens
- Total calculado
- Limpar carrinho

### 6. Profile Screen
- Dados do usuário
- Menu de opções
- Logout

---

## Como Executar

### Pré-requisitos
- Android Studio Hedgehog (2023.1.1+)
- JDK 17
- Android SDK (API 34)
- Conexão com internet

---

## Estrutura de Arquivos

```
ShopVerse/
├── app/
│   ├── src/main/
│   │   ├── java/com/shopverse/app/
│   │   │   ├── data/              # Camada de Dados
│   │   │   │   ├── local/
│   │   │   │   │   ├── database/  # Room
│   │   │   │   │   └── datastore/ # Preferences
│   │   │   │   ├── remote/        # API
│   │   │   │   └── repository/    # Implementations
│   │   │   │
│   │   │   ├── domain/            # Camada de Domínio
│   │   │   │   ├── model/         # Entities
│   │   │   │   ├── repository/    # Interfaces
│   │   │   │   └── usecase/       # Use Cases
│   │   │   │
│   │   │   ├── di/                # Koin Modules
│   │   │   │
│   │   │   └── presentation/      # Camada de UI
│   │   │       ├── splash/
│   │   │       ├── auth/login/
│   │   │       ├── home/
│   │   │       ├── product_detail/
│   │   │       ├── cart/
│   │   │       ├── profile/
│   │   │       ├── navigation/
│   │   │       └── theme/
│   │   │
│   │   ├── res/                   # Resources
│   │   └── AndroidManifest.xml
│   │
│   └── build.gradle.kts
│
├── build.gradle.kts
├── settings.gradle.kts
└── README.md
```

---

## Decisões Técnicas Principais

### 1. Clean Architecture
**Por quê?**
- Separação clara de responsabilidades
- Fácil testar cada camada isoladamente
- Mudanças em uma camada não afetam outras
- Código escalável e manutenível

### 2. MVVM + Use Cases
**Por quê?**
- ViewModels sobrevivem a rotações de tela
- Use Cases isolam lógica de negócio
- Facilita testes unitários
- Padrão recomendado pelo Google

### 3. Koin ao invés de Dagger/Hilt
**Por quê?**
- Mais simples e rápido de configurar
- Menos boilerplate
- Suficiente para apps de médio porte
- Fácil de entender e debugar

### 4. Room + DataStore
**Por quê?**
- **Room**: Cache de produtos, carrinho persistente
- **DataStore**: Preferences modernas, type-safe
- Offline-first: app funciona sem internet
- Melhor performance

### 5. Jetpack Compose ao invés de XML
**Por quê?**
- UI declarativa e reativa
- Menos código, mais produtividade
- State management simplificado
- Futuro do Android

### 6. Repository Pattern com Cache
**Por quê?**
- Tenta cache primeiro (mais rápido)
- Fallback para API se cache vazio
- Salva novos dados no cache
- Offline-first approach

---

## Segurança

### Implementado
- Token salvo em DataStore
- HTTPS obrigatório (FakeStore API)
- ProGuard configurado para release
- Validações de input

### Para Produção (não implementado)
- EncryptedDataStore para token
- Certificate Pinning
- Biometria para login
- Logout automático após inatividade

---

## Performance

### Otimizações Implementadas
- **LazyGrid**: Renderiza apenas itens visíveis
- **Coil Cache**: Imagens em cache (memória + disco)
- **Room Cache**: Produtos em cache local
- **Paginação**: Carrega 20 por vez
- **Coroutines**: Operações assíncronas não travam UI
- **derivedStateOf**: Evita recomposições desnecessárias

### Métricas
- Splash → Home: < 2s (com internet)
- Home inicial: < 3s
- Adicionar ao carrinho: < 100ms

---

## Testabilidade

### Arquitetura Preparada
- Use Cases testáveis unitariamente
- Repositories mockáveis
- ViewModels testáveis com Turbine
- Koin facilita DI em testes

### Testes Recomendados (não implementados)
```kotlin
// Unit Tests
- Use Cases (lógica de negócio)
- ViewModels (estados e fluxos)
- Mappers (DTO → Domain)

// Integration Tests
- Repository + Room
- Repository + API

// UI Tests
- Navigation flows
- User interactions
```

---

## Features Futuras

### Curto Prazo
- Busca de produtos
- Favoritos sincronizados
- Histórico de pedidos
- Modo escuro completo

### Médio Prazo
- Checkout completo
- Múltiplos endereços
- Formas de pagamento
- Notificações push

### Longo Prazo
- Recomendações personalizadas
- Reviews e avaliações
- Chat com suporte
- Programa de fidelidade

---

## API Utilizada

**FakeStore API**: https://fakestoreapi.com/

### Endpoints
- `GET /products` - Lista produtos
- `GET /products/{id}` - Detalhes do produto
- `GET /products/categories` - Lista categorias
- `POST /auth/login` - Login
- `GET /users/{id}` - Dados do usuário

### Credenciais de Teste
- Username: `mor_2314`
- Password: `83r5^_`

---

## Documentação Adicional

- **ARQUITETURA.md** - Detalhes sobre Clean Architecture
- **DECISOES_TECNICAS.md** - Explicação de cada decisão


---


## Desenvolvedor

Projeto criado seguindo as melhores práticas.

**Stack**: Kotlin, Jetpack Compose, Clean Architecture, SOLID

---

## Licença

Projeto para demonstração de habilidades técnicas.

---

**ShopVerse** - E-commerce Android profissional! 🛍️✨

**Código limpo. Arquitetura sólida. Performance otimizada.** 🚀


---
