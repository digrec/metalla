# Metalla Project Roadmap

This roadmap outlines the planned evolution of Metalla, prioritizing architectural purity, technical modernization, code quality, and agentic readiness before feature expansion.

> **Roadmap Conventions:**
> - **Keep categories pure:** Separate `TECH`, `ARCH`, `QUALITY`, `DESIGN`, and `FEATURE` items here; combine them into a single work unit/PR at implementation time when appropriate.
> - **Append, don't reopen:** Add a new numbered item for follow-up work rather than reopening completed `[x]` items.
> - **Stay screen-agnostic & doc-synced:** Avoid hardcoding mutable screen names in `ARCH`/`QUALITY` items, and note any impacted `AGENTS.md` or `docs/adr/*` updates.
> - **Respect schema ordering:** Finalize domain/entity field changes before freezing Room schemas or migrations.

---

## 🏗 Summary of Categories & Work Units

| Category | Description | Priority |
| :--- | :--- | :--- |
| **TECH** | Build system, dependencies, modern Kotlin APIs, dead code cleanup | **P0 (Immediate)** |
| **ARCH** | Clean Architecture boundaries, domain purity, data layer scaffolding, UDF | **P0 (Immediate)** |
| **QUALITY** | Compose UI testing, Room/Repo testing, static analysis, linting & CI | **P1 (High)** |
| **AGENTIC** | Agent guidelines, architecture decision records, token-efficient docs | **P1 (High)** |
| **DESIGN** | Material 3 signature dark theme, atomic UI components, navigation IA | **P2 (Medium)** |
| **FEATURE** | End-user product capabilities (Holdings -> Live Prices -> Analytics) | **P3 (Planned)** |

---

## 1. 🛠 Technical & Build Foundations (TECH)

- [x] **TECH-1: Remove Dead Code & Fix Timber Planting**
  - Delete unused `core/util/Klog.kt` (conflicts with Timber logging standards).
  - Update `App.kt` to only plant `Timber.DebugTree()` when `BuildConfig.DEBUG` is true.
- [x] **TECH-2: Modern Date/Time Migration (`kotlinx-datetime`)**
  - Add `kotlinx-datetime` to `gradle/libs.versions.toml`.
  - Replace `java.util.Date` across domain models (`Product`, `Item`, `Supplier`) with `kotlin.time.Instant` (promoted to stdlib in Kotlin 2.1+ / `kotlinx-datetime` 0.8.x).
- [x] **TECH-3: Gradle Quality & Release Optimization**
  - Enable and configure Android Lint in `app/build.gradle.kts` (`abortOnError = true`, `checkDependencies = true`).
  - Configure release build type with `isMinifyEnabled = true` and tuned ProGuard/R8 rules.
- [x] **TECH-4: KSP & Room Persistence Dependencies**
  - Add KSP plugin and Room (`room-runtime`, `room-compiler`) to `libs.versions.toml` and `app/build.gradle.kts`.
- [ ] **TECH-5: Network Client Dependencies**
  - Evaluate and integrate HTTP client dependencies for future live metals price API (Ktor Client or Retrofit + OkHttp with `kotlinx.serialization`).
- [x] **TECH-6: Build & Resource Hygiene**
  - Replace frozen `material-icons-core` / `material-icons-extended` dependencies with Material Symbols vector drawables (`res/drawable/ic_*.xml`).
  - Remove silent fallback to debug signing in `release` build type (and add a debug-signed `staging` build type for local R8-minified testing).
  - Clean up empty legacy resource directories (`res/layout`, `res/menu`, `res/navigation`) and replace broken placeholder image in `README.md`.
- [ ] **TECH-7: User Preferences (`Preferences DataStore`)**
  - Integrate `androidx.datastore:datastore-preferences` for display currency, preferred weight unit, and app settings.

---

## 2. 🏛 Architecture & Clean Layering (ARCH)

- [x] **ARCH-1: Domain Model Decoupling & Typification**
  - Remove Android framework resource ID (`drawableId: Int`) from `Product.kt`; decouple domain from Android UI dependencies.
  - Eliminate primitive obsession: Introduce domain enums `MetalType` (Gold, Silver, Platinum, Palladium), `ProductForm` (Bar, Coin, Round, Grain), and `WeightUnit` (Gram, Troy Ounce, Kilogram) with conversion utilities.
  - Replace floating-point `Double` in `Item.price` with safe financial representation (e.g., `BigDecimal` or minor currency units `Long` / `Money` value class).
- [x] **ARCH-2: Data Layer Scaffolding (Offline-First SSOT)**
  - Establish `core/data/local/`: Room Database (`MetallaDatabase`), DAOs (`ProductDao`, `SupplierDao`, `ItemDao`), Entities, and TypeConverters.
  - Establish `core/domain/repository/`: Domain repository interface (`PortfolioRepository`) with type-driven error handling (`MetallaResult`).
  - Establish `core/data/repository/`: Offline-first repository implementation (`OfflineFirstPortfolioRepository`) backed by Room DAOs.
  - Implement bidirectional mappers (`Entity <-> Domain`).
- [x] **ARCH-3: Unidirectional Data Flow (UDF) & UI State Standardization**
  - Standardize all feature ViewModels to expose a single immutable `StateFlow<[Feature]UiState>`.
  - Standardize UI action dispatch using the `[Feature]UiAction` pattern (e.g., `fun onAction(action: [Feature]UiAction)`).
- [ ] **ARCH-4: Global Scaffold & Navigation Enhancements**
  - Enhance `MetallaApp` Scaffold with dynamic top bar titles, navigation action callbacks, and a shared `SnackbarHostState`.
  - Define type-safe parameterized destinations for detail screens (e.g., `@Serializable data class ProductDetail(val id: Long)`).
  - Adopt adaptive `NavigationSuiteScaffold` to switch between `NavigationBar` and `NavigationRail` across screen sizes.
- [x] **ARCH-5: Koin Dependency Injection Modularization & Verification**
  - Split `di/Modules.kt` into dedicated files (`coreModule`, `domainModule`, `dataModule`, `featureModule`, composed via `appModule`) as UseCases and features grow.
  - Add `koin-android-test` module verification (`androidVerify()`) unit test to catch DI wiring issues at test time.
- [ ] **ARCH-6: Domain Model & Result Ergonomics Refinement**
  - Finalize domain/entity models before freezing Room v1 schema: add `Product.fineness` (purity), migrate `Product.weight` to `BigDecimal`, introduce typed `CurrencyCode`, clarify unit vs. total `Item.price`, make optional `Supplier` fields nullable, and add `TOLA`/`GRAIN` to `WeightUnit`.
  - Remove `Loading` from `MetallaResult` (keeping loading strictly in `UiState`), simplify `UseCase` to avoid double-wrapping `MetallaResult`, and sync `ADR-0001` & `AGENTS.md`.
- [ ] **ARCH-7: Room Persistence Hardening**
  - Replace `@Insert(OnConflictStrategy.REPLACE)` with `@Upsert` on parent DAOs (`ProductDao`, `SupplierDao`) to avoid `ForeignKey.RESTRICT` delete-on-replace failures.
  - Enable `exportSchema = true` with `room.schemaLocation` after `ARCH-6` / `FEATURE-1` entity fields are finalized to support automated migration testing.

---

## 3. 🧪 Code Quality & Testing (QUALITY)

- [x] **QUALITY-1: Test Suite Cleanup & Template Removal**
  - Remove starter template tests (`ExampleUnitTest.kt`, `ExampleInstrumentedTest.kt`).
- [x] **QUALITY-2: Compose UI Component & Screen Testing**
  - Add Compose UI tests (`v2.createComposeRule()` via Robolectric on the JVM so CI executes them on every push) verifying stateless `*Content` composables across all screens and `MetallaAppContent`.
- [x] **QUALITY-3: Data Layer & Room In-Memory Unit Tests**
  - Implement Room in-memory database tests for DAOs (`MetallaDatabaseTest`).
  - Implement repository unit tests using MockK, Turbine, and test dispatchers (`OfflineFirstPortfolioRepositoryTest`).
  - Implement unit tests for TypeConverters (`ConvertersTest`) and Mappers (`MappersTest`).
- [x] **QUALITY-4: Static Analysis (Detekt & Lint)**
  - Integrate Detekt 2.0 (`dev.detekt`) with `io.nlopez.compose.rules:detekt` Compose rules, Coroutines/naming rules, and `ForbiddenImport` guardrails (`Timber`-only, `DispatcherProvider`-only, Material Symbols-only) in `config/detekt/detekt.yml`, enable `allWarningsAsErrors = true`, and wire type-resolved `:app:detektDebug` & `:app:detektDebugUnitTest` into `./gradlew verify` & CI.
- [x] **QUALITY-5: Local Verification Task & CI**
  - Add a root Gradle `verify` lifecycle task (`./gradlew verify`) running `ktfmtCheck`, `testDebugUnitTest`, `lintDebug`, and `compileDebugAndroidTestKotlin` in one invocation.
  - Add GitHub Actions CI workflow (`.github/workflows/ci.yml`) invoking `./gradlew verify --continue` on PRs and pushes to `master`.

---

## 4. 🤖 Agentic AI & Developer Experience (AGENTIC)

- [x] **AGENTIC-1: Feature Implementation Recipe in `AGENTS.md`**
  - Standardized checklist for implementing new features across Domain, Data, Presentation, and Tests.
- [x] **AGENTIC-2: Architecture Directory Map & Boundaries in `AGENTS.md`**
  - Logical layer boundaries, package structure, and strict import rules.
- [x] **AGENTIC-3: Compose Hygiene & Stability Rules in `AGENTS.md`**
  - Explicit rules for `@Immutable`, `@Stable`, state hoisting, and preview conventions.
- [x] **AGENTIC-4: Architecture Decision Records (ADRs)**
  - Document key architectural decisions in `docs/adr/` (ADR-0001 Type-Driven Error Handling, ADR-0002 Offline-First Room Persistence).
- [x] **AGENTIC-5: Precious Metals Domain Glossary**
  - Domain glossary in `docs/GLOSSARY.md` (troy ounces, fineness, spot prices, bid/ask spreads) to prevent domain mistakes.
- [x] **AGENTIC-6: Subagent Delegation & Context Hygiene in `AGENTS.md`**
  - Model-agnostic guidance to delegate broad exploration, boilerplate, and verification grunt work to lightweight/fast subagents while keeping the main session lean.

---

## 5. 🎨 UI/UX & Design System (DESIGN)

- [ ] **DESIGN-1: Refine Signature Dark Brand Theme & Complete Color Roles**
  - Complete Material 3 color role tokens for the signature dark gold theme (`surfaceContainer*`, `surfaceVariant`, `outline`, `error`, semantic P&L gain/loss, and metal accents for Au/Ag/Pt/Pd).
  - Build out `Type.kt` typography hierarchy with tabular numerals (`fontFeatureSettings = "tnum"`) for financial figures.
  - Make `Surface` modifier in `MetallaTheme` configurable (avoiding mandatory `fillMaxSize()` in preview subcomponents) and refine `TopAppBar` to a sleek dark surface.
  - Configure dark `SystemBarStyle` in `enableEdgeToEdge()`, dark `windowBackground` in `themes.xml`, and `core-splashscreen` to prevent cold-start white flashes.
- [ ] **DESIGN-2: Reusable Atomic UI Components**
  - Create reusable core components (`MetallaCard`, `MetallaTopAppBar`, `LoadingState`, `ErrorState`, `EmptyState`).
- [ ] **DESIGN-3: App Information Architecture & Navigation UX**
  - Replace overlapping `Home` + `Dashboard` tabs with cohesive top-level destinations (`Portfolio`, `Holdings`, `Markets`, `Settings`).

---

## 6. ✨ Product Feature Roadmap (FEATURE)

- [ ] **FEATURE-1: Portfolio Holdings Management**
  - Add, edit, and delete precious metal items (bars, coins) and associate with products and suppliers.
  - Support optional lot metadata (`storageLocation`, `serialNumber`, `notes`) and manual spot price entry for offline valuation.
- [ ] **FEATURE-2: Portfolio Overview & Holding Details UI**
  - Total portfolio value, gross and fine/pure weight (`gross × fineness`) by metal type (gold, silver, platinum, palladium), average cost basis per ozt/g, Gold-to-Silver Ratio (GSR), and item list.
- [ ] **FEATURE-3: Live Metal Price Integration**
  - Integrate live metals spot price API (e.g. GoldAPI, Metals-API).
  - Implement Single Source of Truth (SSOT): network fetches update Room DB, UI strictly observes Room via `Flow`.
- [ ] **FEATURE-4: Background Sync & Price Alerts**
  - Periodic background sync via WorkManager; notifications for target spot price alerts.
- [ ] **FEATURE-5: Historical Performance Charts & Valuation**
  - Historical metal price charts, profit/loss calculations against purchase prices.
- [ ] **FEATURE-6: Multi-Currency Support**
  - Display portfolio values in multiple fiat currencies (USD, EUR, GBP, CHF) with FX conversion backed by `TECH-7` preferences and `FEATURE-3` price sync.
- [ ] **FEATURE-7: Encrypted Backup & Data Portability**
  - Encrypted local JSON/CSV portfolio backup, import, and export; review `android:allowBackup` manifest policy.
- [ ] **FEATURE-8: Bundled Bullion Catalog (Seed Data)**
  - Ship pre-populated common coins and bars (e.g., Maple Leaf, Krugerrand, American Eagle, standard bars) for fast 2-tap holding entry.
- [ ] **FEATURE-9: Privacy & Security**
  - Discreet Mode (1-tap balance masking) and optional Biometric App Lock.


