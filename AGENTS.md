# Agentic Development Guidelines

Guidelines and rules for AI agents and human contributors to Metalla. Keep this file compact, high-density, and token-friendly.

## 🏗 Architecture & Logical Package Boundaries

Metalla uses a consolidated single-module (`:app`) structure with strict logical layering:

```text
com.digrec.metalla/
├── core/
│   ├── domain/        # Pure Kotlin: business logic, UseCases, repository interfaces, models
│   ├── data/          # Room DB/DAOs, network DTOs, repository impls, model mappers
│   ├── ui/theme/      # Signature dark theme (MetallaTheme, Color, Type)
│   └── util/          # Shared utilities (Timber logging, dispatchers)
├── features/[name]/   # [Feature]Screen (stateful), [Feature]Content (stateless), [Feature]ViewModel, UiState, UiAction
├── ui/                # App shell (MainActivity, MetallaApp, MetallaNavHost, MetallaDestination)
└── di/                # Koin modules (AppModule, CoreModule, DomainModule, DataModule, FeatureModule)
```

### Layer Rules
- **Domain Layer:** Pure Kotlin only. **Never import `android.*`** (no Android resource IDs like `drawableId`). Use `Instant` for timestamps and `BigDecimal` / integer cents for money. Use typed enums (`MetalType`, `ProductForm`) instead of raw Strings. See [GLOSSARY.md](docs/GLOSSARY.md).
- **Data Layer:** Implements Domain repository interfaces. Network DTOs and Room Entities are private to Data and must be mapped to/from Domain models.
- **Presentation Layer:** Interacts with Domain strictly via UseCases or Repositories. Consumes and renders Domain models.
- **DI:** Use [Koin](https://insert-koin.io/). Register bindings in the matching `di/` module (`CoreModule`, `DomainModule`, `DataModule`, `FeatureModule`) using constructor DSL (`singleOf`, `factoryOf`, `viewModelOf`) and keep `KoinModulesTest` passing.

## 📝 Coding Standards & Patterns

- **Kotlin First:** Idiomatic Kotlin (`when`, `let`, extensions, value classes).
- **Unidirectional Data Flow (UDF):**
  - **State:** Each ViewModel exposes a single immutable `StateFlow<[Feature]UiState>`.
  - **Actions:** ViewModels receive user events via a sealed interface `[Feature]UiAction` (e.g., `fun onAction(action: HomeUiAction)`).
- **Type-Driven Error Handling (Errors as Values):** Avoid throwing or propagating raw exceptions across layer boundaries. Use return types (`MetallaResult<T>` for suspend operations, `Flow<MetallaResult<T>>` for reactive streams) to communicate success, failure, and loading states. Catch exceptions at the boundary (e.g., Room/Network) and wrap them into `MetallaResult.Error`. Use functional operators (`map`, `onSuccess`, `onError`).
- **Coroutines & Threading:** Never hardcode `Dispatchers.IO` or `Dispatchers.Main`. Always inject `DispatcherProvider`.
- **Logging:** Use `Timber`. Strictly avoid `android.util.Log` and `java.util.logging`.
- **Theming:** Metalla has a **single signature dark brand theme** (`MetallaTheme`). Keep UI dark-optimized and consistent.
- **Documentation & ADRs:** Proactively keep project docs (`README.md`, `ROADMAP.md`, `docs/*`) in sync with code changes. Document significant architectural decisions, cross-cutting patterns, or core dependency adoptions in `docs/adr/` and register them in `docs/adr/README.md`.
- **Formatting & Static Analysis:** Formatting is enforced via `ktfmt` (`kotlinLangStyle`); run `./gradlew ktfmtFormat` before committing. Static analysis is enforced via Detekt 2.0 (`config/detekt/detekt.yml`) with Compose rules and `ForbiddenImport` guardrails, Android Lint, and `allWarningsAsErrors = true`.

## 🎨 Compose & UI Rules

- **Stateful / Stateless Split:**
  - `[Feature]Screen`: Handles DI (`koinViewModel()`), lifecycle-aware state collection (`collectAsStateWithLifecycle`), and action dispatch.
  - `[Feature]Content`: Pure, stateless UI accepting state and lambdas.
- **Previews:** Always provide `@Preview` targeting the stateless `[Feature]Content` wrapped in `MetallaTheme`.
- **Compose Stability:** Ensure UI state classes are `@Immutable` or `@Stable`. Avoid instantiating lambdas or objects inside composable loops.
- **Icons:** Use local Material Symbols vector drawables (`res/drawable/ic_*.xml`) loaded via `painterResource(...)`; do not add `material-icons-core` or `material-icons-extended`.

## 🧪 Testing Guidelines

- **Unit Tests:** MockK + Turbine + `kotlinx-coroutines-test`.
- **Dispatchers in Tests:** Always use `MainDispatcherRule` and `TestDispatcherProvider`.
- **Stateless UI Tests:** Test Compose UI in `src/test/` using `androidx.compose.ui.test.junit4.v2.createComposeRule()` + Robolectric (`app/src/test/resources/robolectric.properties`) against stateless `[Feature]Content` so CI executes them on every push.
- **Fakes over Mocks:** For repositories and data sources, prefer test fakes over deep mocking when practical.

## 📋 Feature Implementation Recipe

When implementing a feature or unit of work:
1. **Domain:** Define pure Models, Repository interfaces, and `UseCase` / `FlowUseCase`.
2. **Data:** Define Room Entity/DAO or Remote DTO, implement mappers, and implement Repository. Bind in Koin.
3. **Presentation:** Define `UiState`, `UiAction`, `ViewModel`, stateless `Content`, stateful `Screen`, and `@Preview`.
4. **Navigation:** Add type-safe destination to `MetallaDestination` and route in `MetallaNavHost`.
5. **Documentation & ADRs:** Proactively update project documentation (`README.md`, `ROADMAP.md`, `docs/*`). If introducing architectural shifts, new patterns, or core libraries, create an ADR in `docs/adr/` and register it in `docs/adr/README.md`.
6. **Verify:** Run verification commands (see below).

## 🤖 Agent Execution & Context Hygiene

- **Right-Sized Subagents:** Keep the main session lean and focused on architecture, decisions, and synthesis. Delegate broad codebase exploration, repetitive/boilerplate edits, and routine test or verification grunt work to subagents running on the fastest, most cost-efficient model tier suited to the task (never hardcode specific model names).
- **Direct for Quick Lookups:** Handle simple 1–2 file reads or targeted edits directly in the main session without spawning unnecessary subagents.

## 🔧 Build & Android CLI Conventions

- **Android CLI First:** Prefer the `android` CLI over raw SDK/`adb` commands (`android studio version-lookup --project=Metalla <artifacts...>`, `android emulator list`/`start <avd>`, `android run app`, `android layout`). Always reuse existing AVDs; do not create new ones unless requested.
- **`android run` Build Reference:** Pass the `:app` module path (`android run app` or `android run 'app?assembleStaging'` — quote `?` in zsh) from repo root; bare `android run` defaults to root project `:` and fails.
- **Gradle Wrapper Policy:** Keep `gradle/wrapper/gradle-wrapper.properties` aligned with AGP's default Gradle version (matching Android Studio's AGP Upgrade Assistant) rather than upgrading independently.
- **AGP 9 Minor `compileSdk` DSL:** Configure minor API levels via `compileSdk { version = release(...) { minorApiLevel = ... } }` using `compileSdk` + `compileSdkMinor` in `gradle/libs.versions.toml` (required when libraries like Compose 1.13+ need `37.1+`).

## ⚡ Verification Commands

Run these checks to verify code integrity:
```bash
./gradlew verify               # Full local & CI verification (ktfmtCheck, detektDebug, detektDebugUnitTest, testDebugUnitTest, lintDebug, compileDebugAndroidTestKotlin)
./gradlew ktfmtFormat          # Auto-format Kotlin code
./gradlew check                # Comprehensive Gradle check
```

## 📦 Git Commits
- Use **Conventional Commits** (`feat:`, `fix:`, `refactor:`, `chore:`, `docs:`).
- Always include AI co-author footer:
  `Co-authored-by: [Agent Name] <[agent@email.com]>`
