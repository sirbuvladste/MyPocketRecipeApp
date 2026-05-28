# MyPocketRecipe

MyPocketRecipe is an Android application built with Jetpack Compose that lets users explore recipes from the Spoonacular API, save favourites for offline reading, and create and edit their own recipes with photos and categories, all stored locally in a Room database.

---

## Features

- **Browse Categories**: explore curated recipe collections (Desserts, Vegan, Quick Meals, Main Course, and more)
- **Recipe Details**: full ingredient lists, step-by-step instructions, and nutrition information pulled from the Spoonacular API
- **Favourites with Offline Access**: saving a recipe as a favourite automatically downloads and stores the full recipe locally; tapping it later opens the local copy with no network call needed
- **My Creations**: add your own recipes with a title, ingredients, instructions, category, and an optional photo from your device
- **Edit Recipes**: every user-created recipe can be updated at any time; all fields are editable and a new photo can be picked from the gallery
- **Dark Mode**: toggle between light and dark themes; the preference is persisted across app restarts using Jetpack DataStore
- **Offline First**: all favourited and user-created recipes are available without a network connection

---

## Requirements Coverage

Requirements as stated in the assignment, and whether they are implemented:

### Base Requirements

| Requirement | Status | Notes |
|---|---|---|
| Use Kotlin programming language | Yes | 100% Kotlin, no Java |
| Use the Jetpack Compose toolkit | Yes | All 7 screens are pure Compose, no XML layouts |
| Include at least two screens | Yes | 7 screens: Category Explorer, Recipe List, Recipe Detail, My Pocket, Create Recipe, Edit Recipe, Settings |
| Navigate between the screens using Jetpack Navigation | Yes | Jetpack Navigation Compose with a sealed `Screen` class and typed routes |
| Follow the recommended application architecture | Yes | MVVM with Repository pattern and Hilt dependency injection |
| Integrate with at least one API (e.g. Retrofit) | Yes | Retrofit + Spoonacular API (`complexSearch`, `getRecipeInformation`) |

### Bonus Points

| Requirement | Points | Status | Notes |
|---|---|---|---|
| Using a database (e.g. SQLite, Room) | 0.5 | Yes | Room database with two entities: `FavoriteRecipeEntity` and `UserRecipeEntity`; schema migrated from v1 to v2 |
| Input sanitization for database storage (to prevent SQLite injection) | 0.5 | Yes | `InputSanitizer` strips null bytes, SQL comments, HTML tags and enforces length limits before every DB write |
| Encrypt the data for sensitive communication (e.g. over network / Bluetooth) | 0.5 | Yes | API key stored in `EncryptedSharedPreferences` (AES-256-GCM, Android Keystore); never hardcoded or committed to git |
| Settings screen (customize colors, language) | 0.5 | Yes | Settings screen with dark/light mode toggle; preference persisted in Jetpack DataStore |
| Unit testing | 0.5 | Yes | `RecipeViewModelTest` covers success and error paths using MockK and `UnconfinedTestDispatcher` |
| Code readability, modularization, clean code | 0.5 | Yes | MVVM layers, single-responsibility classes, Hilt scoping, sealed route class, `InputSanitizer` utility object |
| Coroutines / Dispatcher | 0.5 | Yes | `suspend` functions throughout, `withContext(Dispatchers.IO)` for file I/O, `Flow` + `stateIn(WhileSubscribed)` for reactive state |

---

## Architecture

The app follows the **MVVM (Model-View-ViewModel)** pattern with a single-source-of-truth repository layer.

```
+---------------------------------------------+
|                  UI Layer                   |
|     Jetpack Compose screens                 |
|     collectAsState / StateFlow observers    |
+--------------------+------------------------+
                     |
+--------------------v------------------------+
|              ViewModel Layer                |
|  RecipeViewModel, MyPocketViewModel         |
|  SettingsViewModel                          |
+----------+---------------------+------------+
           |                     |
+----------v----------+ +--------v------------+
|   Remote (Retrofit) | |  Local (Room DB)    |
|   Spoonacular API   | |  Favorites + User   |
|                     | |  recipes            |
+---------------------+ +---------------------+
```

**Dependency injection** is handled by Hilt throughout; all ViewModels use `@HiltViewModel`, the repository and data sources are `@Singleton`, and the `Application` class is annotated with `@HiltAndroidApp`.

---

## Screens and Navigation

Seven screens, all written in pure Jetpack Compose with no XML layouts:

| Screen | Route | Purpose |
|---|---|---|
| Category Explorer | `category_explorer` | Home screen; grid of recipe categories |
| Recipe List | `recipe_list/{category}` | Scrollable list of recipes for a given category |
| Recipe Detail | `recipe_detail/{recipeId}?isUserRecipe={isUserRecipe}` | Full recipe view; FAB toggles favourite |
| My Pocket | `my_pocket` | Tabs: Favourites and My Creations |
| Create Recipe | `create_recipe` | Form to add a new user recipe |
| Edit Recipe | `edit_recipe/{recipeId}` | Same form, pre-filled for updating an existing recipe |
| Settings | `settings` | Dark mode toggle |

Navigation is handled by **Jetpack Navigation Compose** with a sealed `Screen` class for type-safe route construction. The bottom `NavigationBar` uses `saveState = true` / `restoreState = true` so switching tabs preserves scroll position and avoids redundant API calls.

---

## Local Database (Room / SQLite)

The app uses **Room** to persist data across sessions and provide full offline access.

### Database definition

`AppDatabase` declares the schema version and lists the entities:

```kotlin
@Database(
    entities = [FavoriteRecipeEntity::class, UserRecipeEntity::class],
    version = 2,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
}
```

Room generates all the boilerplate SQL at compile time from the annotated entity and DAO classes.

### Tables

#### `favorite_recipes`

Stores the lightweight reference needed to show the Favourites tab. Each row represents one Spoonacular recipe the user has starred.

```kotlin
@Entity(tableName = "favorite_recipes")
data class FavoriteRecipeEntity(
    @PrimaryKey val id: Int,   // Spoonacular recipe ID (stable, API-assigned)
    val title: String,
    val image: String          // remote image URL for display in the list
)
```

SQL equivalent:

```sql
CREATE TABLE favorite_recipes (
    id    INTEGER PRIMARY KEY NOT NULL,
    title TEXT    NOT NULL,
    image TEXT    NOT NULL
);
```

#### `user_recipes`

Stores both user-created recipes and the full offline copies that are saved automatically when an API recipe is favourited.

```kotlin
@Entity(tableName = "user_recipes")
data class UserRecipeEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val title: String,
    val ingredients: String,   // newline-separated list
    val instructions: String,
    val category: String = "Main Course",
    val imageUri: String? = null,          // file path (internal storage) or remote URL
    val createdAt: Long = System.currentTimeMillis(),
    val sourceApiId: Int = 0               // 0 = user-created; non-zero = saved from Spoonacular
)
```

SQL equivalent:

```sql
CREATE TABLE user_recipes (
    id           INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
    title        TEXT    NOT NULL,
    ingredients  TEXT    NOT NULL,
    instructions TEXT    NOT NULL,
    category     TEXT    NOT NULL DEFAULT 'Main Course',
    imageUri     TEXT,
    createdAt    INTEGER NOT NULL,
    sourceApiId  INTEGER NOT NULL DEFAULT 0
);
```

The `sourceApiId` column is the key to two behaviours:

- **Offline favourites**: when a Spoonacular recipe is starred, its full content (title, all ingredients, instructions, image URL) is written into `user_recipes` with `sourceApiId = recipe.id`. Opening the recipe later reads from this row instead of the network.
- **My Creations filter**: the My Creations tab queries `WHERE sourceApiId = 0`, so auto-saved API copies never appear there; only recipes the user wrote themselves are shown.

### Schema migration

The `sourceApiId` column was added in schema version 2. Room requires an explicit migration so existing installs are upgraded without losing data:

```kotlin
val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(database: SupportSQLiteDatabase) {
        database.execSQL(
            "ALTER TABLE user_recipes ADD COLUMN sourceApiId INTEGER NOT NULL DEFAULT 0"
        )
    }
}
```

The migration is registered in the Hilt module:

```kotlin
Room.databaseBuilder(context, AppDatabase::class.java, "recipe_db")
    .addMigrations(MIGRATION_1_2)
    .build()
```

### DAO (Data Access Object)

`RecipeDao` declares all queries as either `suspend` functions (one-shot reads and writes) or functions returning `Flow<List<T>>` (reactive streams that re-emit whenever the underlying table changes):

```kotlin
// Reactive queries - UI updates automatically when data changes
fun getAllFavorites(): Flow<List<FavoriteRecipeEntity>>
fun getUserCreations(): Flow<List<UserRecipeEntity>>   // sourceApiId = 0 only

// One-shot writes
suspend fun insertFavorite(recipe: FavoriteRecipeEntity)
suspend fun deleteFavorite(recipe: FavoriteRecipeEntity)
suspend fun insertUserRecipe(recipe: UserRecipeEntity) // OnConflictStrategy.REPLACE = upsert
suspend fun deleteUserRecipe(recipe: UserRecipeEntity)

// Lookups
suspend fun isFavorite(id: Int): Boolean
suspend fun getUserRecipeById(id: Int): UserRecipeEntity?
suspend fun getUserRecipeBySourceApiId(sourceApiId: Int): UserRecipeEntity?
```

`insertUserRecipe` uses `OnConflictStrategy.REPLACE`, which means passing an entity with an existing `id` performs an in-place update. This is how recipe editing works: `updateUserRecipe` in `MyPocketViewModel` calls `repository.addUserRecipe(recipe.copy(...))` with the same primary key, and Room replaces the row.

### How data flows from the DAO to the UI

Room `Flow` queries are converted to `StateFlow` in the ViewModel with `stateIn`:

```kotlin
val userRecipes: StateFlow<List<UserRecipeEntity>> = repository.getUserCreations()
    .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
```

`WhileSubscribed(5000)` keeps the upstream Flow active for 5 seconds after the last collector disappears (e.g., during a configuration change), which avoids re-querying Room on every screen rotation.

---

## Key Implementations

### Offline Save on Favourite

When a user taps the heart on a Spoonacular recipe, `RecipeViewModel.toggleFavorite` does two things atomically in `viewModelScope.launch`:

1. Writes a `FavoriteRecipeEntity(id, title, image)` to `favorite_recipes`
2. Converts the full `RecipeDetail` to a `UserRecipeEntity` and writes it to `user_recipes` with `sourceApiId = recipe.id` (duplicate-guarded with a pre-check)

When the recipe is opened from the Favourites tab, `getRecipeDetail` checks `getUserRecipeBySourceApiId(id)` first. If a local row is found, the UI is built from that row and no network call is made. The favourite/unfavourite FAB is still shown because the screen opens with `isUserRecipe = false`, keeping the normal API recipe flow while reading content from local storage.

Unfavouriting only removes the `favorite_recipes` row; the local copy in `user_recipes` is kept so the content remains accessible offline.

### Input Sanitization

Every piece of free-text entered by the user is cleaned by `InputSanitizer` before it is written to the database. This happens inside `MyPocketViewModel.addUserRecipe()` and `updateUserRecipe()`:

```kotlin
val cleanTitle        = InputSanitizer.sanitizeTitle(title)
val cleanIngredients  = InputSanitizer.sanitizeMultiline(ingredients)
val cleanInstructions = InputSanitizer.sanitizeMultiline(instructions)
```

`InputSanitizer` (in `util/InputSanitizer.kt`) applies the following transformations in order:

1. Trims leading/trailing whitespace
2. Strips null bytes via `.filter { it.code != 0 }`
3. Collapses SQL line-comment sequences (`--`) to a single dash
4. Removes SQL block comments (`/* ... */`)
5. Strips HTML/XML tags (`<...>`)
6. Enforces a hard length limit (150 chars for titles, 5 000 chars for multiline fields)

Room's parameterized queries already prevent SQL injection at the driver level; this sanitization layer makes the intent explicit and guards against unexpected content stored in the database.

The same sanitizer runs on API recipe content before it is written as an offline copy, ensuring that any HTML the Spoonacular API embeds in instructions is stripped at save time rather than at display time.

---

### Encrypted API Key Storage

The API key is kept out of source control and encrypted at runtime in two layers:

**Layer 1 - Build time: `secrets.properties` (gitignored)**

The key is stored in a `secrets.properties` file at the project root that is listed in `.gitignore` and never committed. A `secrets.properties.example` template is committed instead so collaborators know what to create.

```
# secrets.properties  (gitignored)
SPOONACULAR_API_KEY=your_key_here
```

`app/build.gradle.kts` reads the file at build time using `java.util.Properties` and injects the value into `BuildConfig`:

```kotlin
val secrets = Properties().apply {
    if (secretsFile.exists()) load(secretsFile.inputStream())
}
// inside defaultConfig:
buildConfigField("String", "API_KEY", "\"${secrets.getProperty("SPOONACULAR_API_KEY", "")}\"")
```

**Layer 2 - Runtime: `EncryptedSharedPreferences` backed by the Android Keystore**

On first launch, `EncryptedKeyStorage` (`data/local/EncryptedKeyStorage.kt`) reads the key from `BuildConfig.API_KEY` once and stores it in `EncryptedSharedPreferences` using AES-256-GCM. All subsequent reads come from the encrypted store; the plain `BuildConfig` value is never used again:

```kotlin
val masterKey = MasterKey.Builder(context)
    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
    .build()

val encryptedPrefs = EncryptedSharedPreferences.create(
    context, "secure_prefs", masterKey,
    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
)
```

`RecipeRepository` receives `EncryptedKeyStorage` via Hilt injection and calls `keyStorage.apiKey` for every network request.

---

### Persistent Theme Settings

Dark mode preference is stored using **Jetpack DataStore** (Preferences) in `data/preferences/ThemePreferences.kt`:

```kotlin
private val Context.dataStore by preferencesDataStore(name = "settings")

val isDarkMode: Flow<Boolean> = context.dataStore.data
    .map { prefs -> prefs[booleanPreferencesKey("dark_mode")] ?: false }

suspend fun setDarkMode(enabled: Boolean) {
    context.dataStore.edit { prefs -> prefs[darkModeKey] = enabled }
}
```

`SettingsViewModel` wraps this as a `StateFlow<Boolean>` using `stateIn(WhileSubscribed(5_000))`. `MainActivity` reads the flow with `collectAsState()` and passes it down to `MyPocketRecipeTheme`, so the theme is applied globally and survives app restarts and process death.

---

## Coroutines and Flow

Kotlin Coroutines are used throughout the data layer:

- All repository methods that hit the network or database are `suspend` functions, called from `viewModelScope.launch`
- File I/O (saving a photo to internal storage) runs on `withContext(Dispatchers.IO)` to avoid blocking the main thread
- The Room DAO returns `Flow<List<T>>` for reactive queries; these are converted to `StateFlow` in the ViewModel with `stateIn(SharingStarted.WhileSubscribed(5_000), emptyList())`, so the UI updates automatically when the database changes and the subscription is dropped when no collector is active

---

## Unit Testing

`RecipeViewModelTest` (in `src/test/`) covers the ViewModel's two main paths:

- **Success path**: mocked repository returns a list of recipes; asserts that `uiState` transitions to the loaded state with the correct data
- **Error path**: mocked repository throws an exception; asserts that `uiState` transitions to the error state

Tests use **MockK** for mocking and `UnconfinedTestDispatcher` from `kotlinx-coroutines-test` to run coroutines synchronously in a test environment.

---

## Project Structure

```
com.vld.mypocketrecipe
+-- MainActivity.kt                  # Nav host, bottom bar, theme wiring
+-- MyPocketRecipeApp.kt             # @HiltAndroidApp entry point
|
+-- data/
|   +-- local/
|   |   +-- AppDatabase.kt           # Room database definition + MIGRATION_1_2
|   |   +-- RecipeDao.kt             # DAO (favourites + user recipes)
|   |   +-- RecipeEntities.kt        # FavoriteRecipeEntity, UserRecipeEntity
|   |   +-- EncryptedKeyStorage.kt   # AES-256-GCM API key storage
|   +-- model/
|   |   +-- RecipeModels.kt          # API response + UI data classes
|   +-- preferences/
|   |   +-- ThemePreferences.kt      # DataStore-backed dark mode
|   +-- remote/
|   |   +-- SpoonacularApi.kt        # Retrofit interface
|   +-- repository/
|       +-- RecipeRepository.kt      # Single source of truth
|
+-- di/
|   +-- AppModule.kt                 # Hilt module (Retrofit, Room, migrations)
|
+-- ui/
|   +-- navigation/
|   |   +-- NavRoutes.kt             # Sealed Screen class, typed routes
|   +-- screen/
|   |   +-- CategoryExplorerScreen.kt
|   |   +-- RecipeListScreen.kt
|   |   +-- RecipeDetailScreen.kt
|   |   +-- MyPocketScreen.kt
|   |   +-- CreateRecipeScreen.kt
|   |   +-- EditRecipeScreen.kt
|   |   +-- SettingsScreen.kt
|   +-- viewmodel/
|   |   +-- RecipeViewModel.kt
|   |   +-- MyPocketViewModel.kt
|   |   +-- SettingsViewModel.kt
|   +-- theme/                       # Color, Type, Shape, Theme wrapper
|
+-- util/
    +-- InputSanitizer.kt            # Text sanitization before DB writes
```

---

## Technologies

| Category | Library / Tool |
|---|---|
| Language | Kotlin |
| UI | Jetpack Compose |
| Navigation | Jetpack Navigation Compose |
| Dependency Injection | Hilt |
| Networking | Retrofit + OkHttp |
| Local Database | Room (SQLite) |
| Encrypted Storage | EncryptedSharedPreferences + Android Keystore |
| Persistent Preferences | Jetpack DataStore (Preferences) |
| Image Loading | Coil |
| Concurrency | Kotlin Coroutines + Flow |
| Testing | JUnit 4, MockK, kotlinx-coroutines-test |
