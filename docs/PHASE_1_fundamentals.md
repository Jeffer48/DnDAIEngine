# Fase 1: Fundamentos

## Objetivo

Configurar la base de datos Room con todas las entidades y DAOs, implementar el seed de datos desde assets, crear el cliente API para DeepSeek, y configurar Hilt para inyección de dependencias.

Al finalizar esta fase, la app debe poder:
- Inicializar la base de datos con el schema completo
- Cargar datos de campañas y game_data desde assets JSON
- Hacer llamadas a la API de DeepSeek
- Acceder a datos mediante repositories

## Referencia Python

| Kotlin | Python | Descripción |
|--------|--------|-------------|
| `AppDatabase.kt` | `../remake/db/schema.py` | Schema de 20 tablas |
| `*Entity.kt` | `../remake/db/schema.py` | Entity classes |
| `*Dao.kt` | `../remake/db/queries.py` | Queries parametrizadas |
| `SeedHelper.kt` | `../remake/db/seed.py` | Import JSON a SQLite |
| `ApiClient.kt` | `../remake/ai/client.py` | Wrapper DeepSeek |
| `DeepSeekApi.kt` | `../remake/ai/client.py` | Retrofit interface |

## Archivos a Crear

### 1. `build.gradle.kts` (Project level)

**Ubicación**: `android-app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application") version "8.2.2" apply false
    id("org.jetbrains.kotlin.android") version "1.9.22" apply false
    id("com.google.dagger.hilt.android") version "2.50" apply false
    id("com.google.devtools.ksp") version "1.9.22-1.0.17" apply false
    id("org.jetbrains.kotlin.plugin.serialization") version "1.9.22" apply false
}
```

### 2. `build.gradle.kts` (App level)

**Ubicación**: `android-app/app/build.gradle.kts`

```kotlin
plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.android")
    id("com.google.dagger.hilt.android")
    id("com.google.devtools.ksp")
    id("org.jetbrains.kotlin.plugin.serialization")
}

android {
    namespace = "com.dndaiengine"
    compileSdk = 34

    defaultConfig {
        applicationId = "com.dndaiengine"
        minSdk = 26
        targetSdk = 34
        versionCode = 1
        versionName = "1.0"

        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
        vectorDrawables {
            useSupportLibrary = true
        }

        buildConfigField("String", "DEEPSEEK_API_KEY", "\"${project.findProperty("DEEPSEEK_API_KEY") ?: ""}\"")
        buildConfigField("String", "DEEPSEEK_BASE_URL", "\"https://api.deepseek.com\"")
        buildConfigField("String", "DEEPSEEK_MODEL", "\"deepseek-v4-flash\"")
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    kotlinOptions {
        jvmTarget = "17"
    }
    buildFeatures {
        compose = true
        buildConfig = true
    }
    composeOptions {
        kotlinCompilerExtensionVersion = "1.5.8"
    }
    packaging {
        resources {
            excludes += "/META-INF/{AL2.0,LGPL2.1}"
        }
    }
}

dependencies {
    val composeBom = platform("androidx.compose:compose-bom:2024.02.00")
    implementation(composeBom)
    androidTestImplementation(composeBom)

    // Core
    implementation("androidx.core:core-ktx:1.12.0")
    implementation("androidx.lifecycle:lifecycle-runtime-ktx:2.7.0")
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.7.0")
    implementation("androidx.activity:activity-compose:1.8.2")

    // Compose
    implementation("androidx.compose.ui:ui")
    implementation("androidx.compose.ui:ui-graphics")
    implementation("androidx.compose.ui:ui-tooling-preview")
    implementation("androidx.compose.material3:material3")
    implementation("androidx.compose.material:material-icons-extended")

    // Navigation
    implementation("androidx.navigation:navigation-compose:2.7.7")

    // Room
    implementation("androidx.room:room-runtime:2.6.1")
    implementation("androidx.room:room-ktx:2.6.1")
    ksp("androidx.room:room-compiler:2.6.1")

    // Retrofit + OkHttp
    implementation("com.squareup.retrofit2:retrofit:2.9.0")
    implementation("com.squareup.retrofit2:converter-gson:2.9.0")
    implementation("com.squareup.okhttp3:okhttp:4.12.0")
    implementation("com.squareup.okhttp3:logging-interceptor:4.12.0")

    // Hilt
    implementation("com.google.dagger:hilt-android:2.50")
    ksp("com.google.dagger:hilt-compiler:2.50")
    implementation("androidx.hilt:hilt-navigation-compose:1.1.0")

    // Coroutines
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.7.3")

    // Serialization
    implementation("org.jetbrains.kotlinx:kotlinx-serialization-json:1.6.2")

    // Testing
    testImplementation("junit:junit:4.13.2")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.7.3")
    testImplementation("androidx.room:room-testing:2.6.1")
    androidTestImplementation("androidx.test.ext:junit:1.1.5")
    androidTestImplementation("androidx.test.espresso:espresso-core:3.5.1")
    androidTestImplementation("androidx.compose.ui:ui-test-junit4")
    debugImplementation("androidx.compose.ui:ui-tooling")
    debugImplementation("androidx.compose.ui:ui-test-manifest")
}
```

### 3. `gradle.properties`

**Ubicación**: `android-app/gradle.properties`

```properties
org.gradle.jvmargs=-Xmx2048m -Dfile.encoding=UTF-8
android.useAndroidX=true
kotlin.code.style=official
android.nonTransitiveRClass=true

# DeepSeek API Configuration
DEEPSEEK_API_KEY=sk-c9b...
```

### 4. `settings.gradle.kts`

**Ubicación**: `android-app/settings.gradle.kts`

```kotlin
pluginManagement {
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}
dependencyResolutionManagement {
    repositoriesMode.set(RepositoriesMode.FAIL_ON_PROJECT_REPOS)
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "DnDAIEngine"
include(":app")
```

---

## ENTITIES

### 5. `UserEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/UserEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `users`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey
    val id: String,
    val username: String,
    val email: String? = null,
    val createdAt: String = java.time.Instant.now().toString()
)
```

### 6. `CampaignEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaigns`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "campaigns")
data class CampaignEntity(
    @PrimaryKey
    val id: String,
    val name: String,
    val setting: String? = null,
    val description: String? = null,
    val maxLevel: Int = 5
)
```

### 7. `CampaignStartEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignStartEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaign_starts`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_starts",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignStartEntity(
    val id: String,
    val campaignId: String,
    val title: String? = null,
    val locationId: String? = null,
    val timeOfDay: String? = null,
    val weather: String? = null,
    val initialContext: String? = null,
    val incitingIncident: String? = null,
    val narrativeGoal: String? = null,
    val startingNpc: String? = null,
    val openingLine: String? = null
)
```

### 8. `CampaignLocationEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignLocationEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaign_locations`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_locations",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignLocationEntity(
    val id: String,
    val campaignId: String,
    val name: String? = null,
    val data: String // JSON string
)
```

### 9. `CampaignNpcEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignNpcEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaign_npcs`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_npcs",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignNpcEntity(
    val id: String,
    val campaignId: String,
    val locationId: String? = null,
    val data: String // JSON string
)
```

### 10. `CampaignQuestEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignQuestEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaign_quests`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_quests",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignQuestEntity(
    val id: String,
    val campaignId: String,
    val data: String // JSON string
)
```

### 11. `CampaignEventEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CampaignEventEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `campaign_events`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "campaign_events",
    primaryKeys = ["campaignId", "id"]
)
data class CampaignEventEntity(
    val id: String,
    val campaignId: String,
    val eventType: String? = null,
    val data: String // JSON string
)
```

### 12. `CharacterEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/CharacterEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `characters`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "characters")
data class CharacterEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val name: String,
    val data: String // JSON string
)
```

### 13. `GameEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `games`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "games")
data class GameEntity(
    @PrimaryKey
    val id: String,
    val userId: String,
    val campaignId: String,
    val characterId: String,
    val name: String? = null,
    val createdAt: String = java.time.Instant.now().toString(),
    val turnCount: Int = 0,
    val gameDay: Int = 1
)
```

### 14. `GameWorldStateEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameWorldStateEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_world_state`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_world_state")
data class GameWorldStateEntity(
    @PrimaryKey
    val gameId: String,
    val currentLocation: String? = null,
    val timeDay: Int = 1,
    val timeHour: Int = 12,
    val timePeriod: String = "morning",
    val weather: String = "clear",
    val companions: String = "[]", // JSON array
    val flags: String = "{}", // JSON object
    val economy: String = "{}" // JSON object
)
```

### 15. `GameCharacterEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameCharacterEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_character`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_character")
data class GameCharacterEntity(
    @PrimaryKey
    val gameId: String,
    val data: String // JSON string
)
```

### 16. `GameLocationEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameLocationEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_locations`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_locations",
    primaryKeys = ["gameId", "locationId"]
)
data class GameLocationEntity(
    val gameId: String,
    val locationId: String,
    val name: String? = null,
    val data: String // JSON string
)
```

### 17. `GameNpcEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameNpcEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_npcs`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_npcs",
    primaryKeys = ["gameId", "npcId"]
)
data class GameNpcEntity(
    val gameId: String,
    val npcId: String,
    val locationId: String? = null,
    val data: String // JSON string
)
```

### 18. `GameQuestEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameQuestEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_quests`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_quests",
    primaryKeys = ["gameId", "questId"]
)
data class GameQuestEntity(
    val gameId: String,
    val questId: String,
    val data: String // JSON string
)
```

### 19. `GameEventEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameEventEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_events`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_events",
    primaryKeys = ["gameId", "eventId"]
)
data class GameEventEntity(
    val gameId: String,
    val eventId: String,
    val eventType: String? = null,
    val data: String // JSON string
)
```

### 20. `GameTemporalNpcEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameTemporalNpcEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_temporal_npcs`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity

@Entity(
    tableName = "game_temporal_npcs",
    primaryKeys = ["gameId", "npcId"]
)
data class GameTemporalNpcEntity(
    val gameId: String,
    val npcId: String,
    val locationId: String? = null,
    val data: String // JSON string
)
```

### 21. `GameDeltaEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameDeltaEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_deltas`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_deltas")
data class GameDeltaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: String,
    val turn: Int,
    val timestamp: String = java.time.Instant.now().toString(),
    val playerInput: String? = null,
    val changes: String? = null, // JSON string
    val agentsUsed: String? = null // JSON string
)
```

### 22. `GameHistoryEntity.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/GameHistoryEntity.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_history`

```kotlin
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val gameId: String,
    val agent: String,
    val role: String,
    val content: String? = null,
    val toolCalls: String? = null, // JSON string
    val createdAt: String = java.time.Instant.now().toString()
)
```

### 23. Game Data Entities

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/entities/`

```kotlin
// GameClassEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_classes")
data class GameClassEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

```kotlin
// GameMonsterEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_monsters")
data class GameMonsterEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

```kotlin
// GameWeaponEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_weapons")
data class GameWeaponEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

```kotlin
// GameArmorEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_armor")
data class GameArmorEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

```kotlin
// GameSpellEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_spells")
data class GameSpellEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

```kotlin
// GameItemEntity.kt
package com.dndaiengine.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "game_items")
data class GameItemEntity(
    @PrimaryKey val id: String,
    val name: String? = null,
    val data: String // JSON string
)
```

---

## DAOS

### 24. `UserDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/UserDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `create_user`, `get_user`, `get_user_by_username`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.UserEntity

@Dao
interface UserDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(user: UserEntity)

    @Query("SELECT * FROM users WHERE id = :userId")
    suspend fun getUser(userId: String): UserEntity?

    @Query("SELECT * FROM users WHERE username = :username")
    suspend fun getUserByUsername(username: String): UserEntity?

    @Query("SELECT * FROM users")
    suspend fun getAllUsers(): List<UserEntity>
}
```

### 25. `CampaignDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/CampaignDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `get_campaign_list`, `get_campaign`, `get_campaign_starts`, etc.

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.*

@Dao
interface CampaignDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertCampaign(campaign: CampaignEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertStart(start: CampaignStartEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertLocation(location: CampaignLocationEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNpc(npc: CampaignNpcEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertQuest(quest: CampaignQuestEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertEvent(event: CampaignEventEntity)

    @Query("SELECT id, name, setting, description FROM campaigns")
    suspend fun getCampaignList(): List<CampaignEntity>

    @Query("SELECT * FROM campaigns WHERE id = :campaignId")
    suspend fun getCampaign(campaignId: String): CampaignEntity?

    @Query("SELECT * FROM campaign_starts WHERE campaignId = :campaignId")
    suspend fun getCampaignStarts(campaignId: String): List<CampaignStartEntity>

    @Query("SELECT * FROM campaign_locations WHERE campaignId = :campaignId")
    suspend fun getCampaignLocations(campaignId: String): List<CampaignLocationEntity>

    @Query("SELECT * FROM campaign_npcs WHERE campaignId = :campaignId")
    suspend fun getCampaignNpcs(campaignId: String): List<CampaignNpcEntity>

    @Query("SELECT * FROM campaign_quests WHERE campaignId = :campaignId")
    suspend fun getCampaignQuests(campaignId: String): List<CampaignQuestEntity>

    @Query("SELECT * FROM campaign_events WHERE campaignId = :campaignId")
    suspend fun getCampaignEvents(campaignId: String): List<CampaignEventEntity>
}
```

### 26. `CharacterDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/CharacterDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `create_character`, `get_character`, `get_characters_by_user`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.CharacterEntity

@Dao
interface CharacterDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(character: CharacterEntity)

    @Query("SELECT * FROM characters WHERE id = :characterId")
    suspend fun getCharacter(characterId: String): CharacterEntity?

    @Query("SELECT * FROM characters WHERE userId = :userId")
    suspend fun getCharactersByUser(userId: String): List<CharacterEntity>

    @Query("DELETE FROM characters WHERE id = :characterId")
    suspend fun deleteCharacter(characterId: String)
}
```

### 27. `GameDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `create_game`, `get_game`, `get_games_by_user`, `increment_turn`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameEntity

@Dao
interface GameDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: GameEntity)

    @Query("SELECT * FROM games WHERE id = :gameId")
    suspend fun getGame(gameId: String): GameEntity?

    @Query("SELECT * FROM games WHERE userId = :userId")
    suspend fun getGamesByUser(userId: String): List<GameEntity>

    @Query("UPDATE games SET turnCount = turnCount + 1 WHERE id = :gameId")
    suspend fun incrementTurn(gameId: String)

    @Query("UPDATE games SET gameDay = :day WHERE id = :gameId")
    suspend fun updateGameDay(gameId: String, day: Int)

    @Query("DELETE FROM games WHERE id = :gameId")
    suspend fun deleteGame(gameId: String)
}
```

### 28. `GameWorldStateDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameWorldStateDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `create_world_state`, `get_world_state`, `update_world_state`, `set_flag`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameWorldStateEntity

@Dao
interface GameWorldStateDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(state: GameWorldStateEntity)

    @Query("SELECT * FROM game_world_state WHERE gameId = :gameId")
    suspend fun getWorldState(gameId: String): GameWorldStateEntity?

    @Query("""
        UPDATE game_world_state SET 
            currentLocation = COALESCE(:currentLocation, currentLocation),
            timeDay = COALESCE(:timeDay, timeDay),
            timeHour = COALESCE(:timeHour, timeHour),
            timePeriod = COALESCE(:timePeriod, timePeriod),
            weather = COALESCE(:weather, weather),
            companions = COALESCE(:companions, companions),
            flags = COALESCE(:flags, flags),
            economy = COALESCE(:economy, economy)
        WHERE gameId = :gameId
    """)
    suspend fun updateWorldState(
        gameId: String,
        currentLocation: String? = null,
        timeDay: Int? = null,
        timeHour: Int? = null,
        timePeriod: String? = null,
        weather: String? = null,
        companions: String? = null,
        flags: String? = null,
        economy: String? = null
    )
}
```

### 29. `GameCharacterDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameCharacterDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `create_game_character`, `get_game_character`, `update_game_character`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameCharacterEntity

@Dao
interface GameCharacterDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(character: GameCharacterEntity)

    @Query("SELECT data FROM game_character WHERE gameId = :gameId")
    suspend fun getGameCharacter(gameId: String): String?

    @Query("UPDATE game_character SET data = :data WHERE gameId = :gameId")
    suspend fun updateGameCharacter(gameId: String, data: String)
}
```

### 30. `GameLocationDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameLocationDao.kt`
**Referencia Python**: `../remake/db/queries.py` función `get_game_location`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameLocationEntity

@Dao
interface GameLocationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(location: GameLocationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(locations: List<GameLocationEntity>)

    @Query("SELECT data FROM game_locations WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getLocation(gameId: String, locationId: String): String?

    @Query("SELECT * FROM game_locations WHERE gameId = :gameId")
    suspend fun getAllLocations(gameId: String): List<GameLocationEntity>

    @Query("UPDATE game_locations SET data = :data WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun updateLocation(gameId: String, locationId: String, data: String)
}
```

### 31. `GameNpcDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameNpcDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `get_game_npc`, `get_npcs_by_location`, `update_game_npc`, `save_temp_npc`, `promote_temp_npc`, `is_temporary_npc`, `count_temp_npcs`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameNpcEntity
import com.dndaiengine.data.local.entities.GameTemporalNpcEntity

@Dao
interface GameNpcDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNpc(npc: GameNpcEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllNpcs(npcs: List<GameNpcEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTemporalNpc(npc: GameTemporalNpcEntity)

    @Query("SELECT data FROM game_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getNpc(gameId: String, npcId: String): String?

    @Query("SELECT data FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getTemporalNpc(gameId: String, npcId: String): String?

    @Query("SELECT npcId, data FROM game_npcs WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getNpcsByLocation(gameId: String, locationId: String): List<GameNpcEntity>

    @Query("SELECT npcId, data FROM game_temporal_npcs WHERE gameId = :gameId AND locationId = :locationId")
    suspend fun getTemporalNpcsByLocation(gameId: String, locationId: String): List<GameTemporalNpcEntity>

    @Query("UPDATE game_npcs SET data = :data WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateNpc(gameId: String, npcId: String, data: String)

    @Query("UPDATE game_temporal_npcs SET data = :data WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateTemporalNpc(gameId: String, npcId: String, data: String)

    @Query("SELECT 1 FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun isTemporalNpc(gameId: String, npcId: String): Int?

    @Query("SELECT COUNT(*) FROM game_temporal_npcs WHERE gameId = :gameId")
    suspend fun countTemporalNpcs(gameId: String): Int

    @Query("SELECT data, locationId FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun getTemporalNpcWithLocation(gameId: String, npcId: String): GameTemporalNpcEntity?

    @Query("DELETE FROM game_temporal_npcs WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun deleteTemporalNpc(gameId: String, npcId: String)

    @Query("UPDATE game_npcs SET locationId = :locationId WHERE gameId = :gameId AND npcId = :npcId")
    suspend fun updateNpcLocation(gameId: String, npcId: String, locationId: String)
}
```

### 32. `GameQuestDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameQuestDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `get_active_quests`, `get_game_quest`, `get_all_game_quests`, `update_game_quest`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameQuestEntity

@Dao
interface GameQuestDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(quest: GameQuestEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(quests: List<GameQuestEntity>)

    @Query("SELECT data FROM game_quests WHERE gameId = :gameId AND questId = :questId")
    suspend fun getQuest(gameId: String, questId: String): String?

    @Query("SELECT questId, data FROM game_quests WHERE gameId = :gameId")
    suspend fun getAllQuests(gameId: String): List<GameQuestEntity>

    @Query("SELECT questId, data FROM game_quests WHERE gameId = :gameId AND json_extract(data, '$.status') = 'active'")
    suspend fun getActiveQuests(gameId: String): List<GameQuestEntity>

    @Query("UPDATE game_quests SET data = :data WHERE gameId = :gameId AND questId = :questId")
    suspend fun updateQuest(gameId: String, questId: String, data: String)
}
```

### 33. `GameEventDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameEventDao.kt`
**Referencia Python**: `../remake/db/schema.py` tabla `game_events`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameEventEntity

@Dao
interface GameEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: GameEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<GameEventEntity>)

    @Query("SELECT * FROM game_events WHERE gameId = :gameId")
    suspend fun getAllEvents(gameId: String): List<GameEventEntity>

    @Query("SELECT * FROM game_events WHERE gameId = :gameId AND eventId = :eventId")
    suspend fun getEvent(gameId: String, eventId: String): GameEventEntity?
}
```

### 34. `GameDeltaDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameDeltaDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `save_delta`, `get_recent_deltas`, `get_turn_count`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameDeltaEntity

@Dao
interface GameDeltaDao {
    @Insert
    suspend fun insert(delta: GameDeltaEntity)

    @Query("SELECT * FROM game_deltas WHERE gameId = :gameId ORDER BY turn DESC LIMIT :limit")
    suspend fun getRecentDeltas(gameId: String, limit: Int = 3): List<GameDeltaEntity>

    @Query("SELECT MAX(turn) FROM game_deltas WHERE gameId = :gameId")
    suspend fun getMaxTurn(gameId: String): Int?
}
```

### 35. `GameHistoryDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameHistoryDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `add_history_message`, `get_history`, `clear_history`, `get_recent_history_all`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.dndaiengine.data.local.entities.GameHistoryEntity

@Dao
interface GameHistoryDao {
    @Insert
    suspend fun insert(message: GameHistoryEntity)

    @Query("SELECT role, content, toolCalls FROM game_history WHERE gameId = :gameId AND agent = :agent ORDER BY id ASC")
    suspend fun getHistory(gameId: String, agent: String): List<GameHistoryEntity>

    @Query("SELECT role, content, toolCalls FROM game_history WHERE gameId = :gameId AND agent = :agent ORDER BY id DESC LIMIT :limit")
    suspend fun getHistoryWithLimit(gameId: String, agent: String, limit: Int): List<GameHistoryEntity>

    @Query("SELECT agent, role, content, toolCalls FROM game_history WHERE gameId = :gameId ORDER BY id DESC LIMIT :limit")
    suspend fun getRecentHistoryAll(gameId: String, limit: Int = 10): List<GameHistoryEntity>

    @Query("DELETE FROM game_history WHERE gameId = :gameId AND agent = :agent")
    suspend fun clearHistory(gameId: String, agent: String)

    @Query("DELETE FROM game_history WHERE gameId = :gameId")
    suspend fun clearAllHistory(gameId: String)
}
```

### 36. `GameDataDao.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/daos/GameDataDao.kt`
**Referencia Python**: `../remake/db/queries.py` funciones `get_class`, `get_monster`, `get_all_monsters`, `get_weapon`, `get_armor`, `get_spell`, `get_item`

```kotlin
package com.dndaiengine.data.local.daos

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dndaiengine.data.local.entities.*

@Dao
interface GameDataDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertClass(gameClass: GameClassEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertMonster(monster: GameMonsterEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertWeapon(weapon: GameWeaponEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertArmor(armor: GameArmorEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSpell(spell: GameSpellEntity)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertItem(item: GameItemEntity)

    @Query("SELECT data FROM game_classes WHERE id = :classId OR name = :classId")
    suspend fun getClass(classId: String): String?

    @Query("SELECT data FROM game_monsters WHERE id = :monsterId")
    suspend fun getMonster(monsterId: String): String?

    @Query("SELECT id, data FROM game_monsters")
    suspend fun getAllMonsters(): List<GameMonsterEntity>

    @Query("SELECT data FROM game_weapons WHERE id = :weaponId")
    suspend fun getWeapon(weaponId: String): String?

    @Query("SELECT data FROM game_armor WHERE id = :armorId")
    suspend fun getArmor(armorId: String): String?

    @Query("SELECT data FROM game_spells WHERE id = :spellId")
    suspend fun getSpell(spellId: String): String?

    @Query("SELECT data FROM game_items WHERE id = :itemId")
    suspend fun getItem(itemId: String): String?
}
```

---

## DATABASE

### 37. `AppDatabase.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/AppDatabase.kt`

```kotlin
package com.dndaiengine.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.dndaiengine.data.local.converters.Converters
import com.dndaiengine.data.local.daos.*
import com.dndaiengine.data.local.entities.*

@Database(
    entities = [
        UserEntity::class,
        CampaignEntity::class,
        CampaignStartEntity::class,
        CampaignLocationEntity::class,
        CampaignNpcEntity::class,
        CampaignQuestEntity::class,
        CampaignEventEntity::class,
        CharacterEntity::class,
        GameEntity::class,
        GameWorldStateEntity::class,
        GameCharacterEntity::class,
        GameLocationEntity::class,
        GameNpcEntity::class,
        GameQuestEntity::class,
        GameEventEntity::class,
        GameTemporalNpcEntity::class,
        GameDeltaEntity::class,
        GameHistoryEntity::class,
        GameClassEntity::class,
        GameMonsterEntity::class,
        GameWeaponEntity::class,
        GameArmorEntity::class,
        GameSpellEntity::class,
        GameItemEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun campaignDao(): CampaignDao
    abstract fun characterDao(): CharacterDao
    abstract fun gameDao(): GameDao
    abstract fun gameWorldStateDao(): GameWorldStateDao
    abstract fun gameCharacterDao(): GameCharacterDao
    abstract fun gameLocationDao(): GameLocationDao
    abstract fun gameNpcDao(): GameNpcDao
    abstract fun gameQuestDao(): GameQuestDao
    abstract fun gameEventDao(): GameEventDao
    abstract fun gameDeltaDao(): GameDeltaDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun gameDataDao(): GameDataDao
}
```

### 38. `Converters.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/converters/Converters.kt`

```kotlin
package com.dndaiengine.data.local.converters

import androidx.room.TypeConverter
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class Converters {
    private val json = Json { ignoreUnknownKeys = true }

    @TypeConverter
    fun fromStringList(value: List<String>?): String {
        return value?.let { json.encodeToString(it) } ?: "[]"
    }

    @TypeConverter
    fun toStringList(value: String): List<String> {
        return try {
            json.decodeFromString<List<String>>(value)
        } catch (e: Exception) {
            emptyList()
        }
    }

    @TypeConverter
    fun fromStringMap(value: Map<String, String>?): String {
        return value?.let { json.encodeToString(it) } ?: "{}"
    }

    @TypeConverter
    fun toStringMap(value: String): Map<String, String> {
        return try {
            json.decodeFromString<Map<String, String>>(value)
        } catch (e: Exception) {
            emptyMap()
        }
    }
}
```

---

## API CLIENT

### 39. `DeepSeekApi.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/remote/DeepSeekApi.kt`
**Referencia Python**: `../remake/ai/client.py`

```kotlin
package com.dndaiengine.data.remote

import com.dndaiengine.data.remote.dto.ChatCompletionRequest
import com.dndaiengine.data.remote.dto.ChatCompletionResponse
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.POST

interface DeepSeekApi {
    @POST("v1/chat/completions")
    suspend fun createChatCompletion(
        @Header("Authorization") authorization: String,
        @Body request: ChatCompletionRequest
    ): ChatCompletionResponse
}
```

### 40. `ChatCompletionRequest.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/remote/dto/ChatCompletionRequest.kt`

```kotlin
package com.dndaiengine.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionRequest(
    val model: String,
    val messages: List<ChatMessage>,
    val temperature: Double = 1.0,
    val tools: List<ToolDefinition>? = null,
    @SerialName("tool_choice")
    val toolChoice: String? = null,
    @SerialName("response_format")
    val responseFormat: ResponseFormat? = null
)

@Serializable
data class ChatMessage(
    val role: String,
    val content: String? = null,
    @SerialName("tool_calls")
    val toolCalls: List<ToolCall>? = null,
    @SerialName("tool_call_id")
    val toolCallId: String? = null
)

@Serializable
data class ToolDefinition(
    val type: String = "function",
    val function: FunctionDefinition
)

@Serializable
data class FunctionDefinition(
    val name: String,
    val description: String,
    val parameters: FunctionParameters
)

@Serializable
data class FunctionParameters(
    val type: String = "object",
    val properties: Map<String, PropertyDefinition>,
    val required: List<String> = emptyList()
)

@Serializable
data class PropertyDefinition(
    val type: String,
    val description: String? = null,
    val enum: List<String>? = null,
    val items: PropertyDefinition? = null
)

@Serializable
data class ResponseFormat(
    val type: String = "json_object"
)
```

### 41. `ChatCompletionResponse.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/remote/dto/ChatCompletionResponse.kt`

```kotlin
package com.dndaiengine.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class ChatCompletionResponse(
    val id: String,
    val choices: List<Choice>,
    val usage: Usage? = null
)

@Serializable
data class Choice(
    val index: Int,
    val message: ResponseMessage,
    @SerialName("finish_reason")
    val finishReason: String? = null
)

@Serializable
data class ResponseMessage(
    val role: String,
    val content: String? = null,
    @SerialName("tool_calls")
    val toolCalls: List<ToolCall>? = null
)

@Serializable
data class ToolCall(
    val id: String,
    val type: String = "function",
    val function: FunctionCall
)

@Serializable
data class FunctionCall(
    val name: String,
    val arguments: String
)

@Serializable
data class Usage(
    @SerialName("prompt_tokens")
    val promptTokens: Int,
    @SerialName("completion_tokens")
    val completionTokens: Int,
    @SerialName("total_tokens")
    val totalTokens: Int
)
```

### 42. `ApiClient.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/remote/ApiClient.kt`
**Referencia Python**: `../remake/ai/client.py` función `get_ai_response`

```kotlin
package com.dndaiengine.data.remote

import com.dndaiengine.BuildConfig
import com.dndaiengine.data.remote.dto.*
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ApiClient @Inject constructor() {
    private val json = Json { ignoreUnknownKeys = true }

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(120, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.DEEPSEEK_BASE_URL)
        .client(okHttpClient)
        .addConverterFactory(GsonConverterFactory.create())
        .build()

    private val api = retrofit.create(DeepSeekApi::class.java)

    private val apiKey = BuildConfig.DEEPSEEK_API_KEY
    private val model = BuildConfig.DEEPSEEK_MODEL

    suspend fun getAiResponse(
        messages: List<ChatMessage>,
        tools: List<ToolDefinition>? = null,
        temperature: Double = 1.0,
        jsonMode: Boolean = false
    ): AiResponse {
        val request = ChatCompletionRequest(
            model = model,
            messages = messages,
            temperature = temperature,
            tools = tools,
            toolChoice = if (tools != null) "auto" else null,
            responseFormat = if (jsonMode && tools == null) ResponseFormat("json_object") else null
        )

        return try {
            val response = api.createChatCompletion("Bearer $apiKey", request)
            val choice = response.choices.firstOrNull()

            AiResponse(
                content = choice?.message?.content ?: "",
                toolCalls = choice?.message?.toolCalls?.map { tc ->
                    ParsedToolCall(
                        id = tc.id,
                        name = tc.function.name,
                        arguments = try {
                            json.decodeFromString<Map<String, String>>(tc.function.arguments)
                        } catch (e: Exception) {
                            emptyMap()
                        }
                    )
                },
                finishReason = choice?.finishReason,
                error = null
            )
        } catch (e: Exception) {
            AiResponse(
                content = "Error: ${e.message}",
                toolCalls = null,
                finishReason = "error",
                error = e.message
            )
        }
    }
}

data class AiResponse(
    val content: String,
    val toolCalls: List<ParsedToolCall>?,
    val finishReason: String?,
    val error: String?
)

data class ParsedToolCall(
    val id: String,
    val name: String,
    val arguments: Map<String, String>
)
```

---

## SEED HELPER

### 43. `SeedHelper.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/local/SeedHelper.kt`
**Referencia Python**: `../remake/db/seed.py`

```kotlin
package com.dndaiengine.data.local

import android.content.Context
import com.dndaiengine.data.local.daos.CampaignDao
import com.dndaiengine.data.local.daos.CharacterDao
import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.local.daos.UserDao
import com.dndaiengine.data.local.entities.*
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SeedHelper @Inject constructor(
    private val userDao: UserDao,
    private val campaignDao: CampaignDao,
    private val characterDao: CharacterDao,
    private val gameDataDao: GameDataDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    suspend fun seedAll(context: Context) {
        seedCampaigns(context)
        seedGameData(context)
        seedDefaultUser()
        seedDefaultCharacter()
    }

    private suspend fun seedCampaigns(context: Context) {
        val campaignsDir = "campaigns"
        val campaignDirs = context.assets.list(campaignsDir) ?: return

        for (campaignDir in campaignDirs) {
            val campaignId = campaignDir
            val basePath = "$campaignsDir/$campaignDir"

            // Seed meta.json
            try {
                val metaJson = context.assets.open("$basePath/meta.json").bufferedReader().readText()
                val meta = json.parseToJsonElement(metaJson).jsonObject
                campaignDao.insertCampaign(
                    CampaignEntity(
                        id = campaignId,
                        name = meta["name"]?.jsonPrimitive?.content ?: campaignDir,
                        setting = meta["setting"]?.jsonPrimitive?.content,
                        description = meta["description"]?.jsonPrimitive?.content,
                        maxLevel = meta["max_level"]?.jsonPrimitive?.content?.toIntOrNull() ?: 5
                    )
                )
            } catch (e: Exception) {
                // meta.json not found or invalid
            }

            // Seed starts.json
            seedStarts(context, campaignId, basePath)

            // Seed locations.json
            seedLocations(context, campaignId, basePath)

            // Seed npcs.json
            seedNpcs(context, campaignId, basePath)

            // Seed quests.json
            seedQuests(context, campaignId, basePath)

            // Seed events.json
            seedEvents(context, campaignId, basePath)
        }
    }

    private suspend fun seedStarts(context: Context, campaignId: String, basePath: String) {
        try {
            val startsJson = context.assets.open("$basePath/starts.json").bufferedReader().readText()
            val starts = json.parseToJsonElement(startsJson).jsonArray

            for (start in starts) {
                val obj = start.jsonObject
                campaignDao.insertStart(
                    CampaignStartEntity(
                        id = obj["id"]?.jsonPrimitive?.content ?: "",
                        campaignId = campaignId,
                        title = obj["title"]?.jsonPrimitive?.content,
                        locationId = obj["location_id"]?.jsonPrimitive?.content,
                        timeOfDay = obj["time_of_day"]?.jsonPrimitive?.content,
                        weather = obj["weather"]?.jsonPrimitive?.content,
                        initialContext = obj["initial_context"]?.jsonPrimitive?.content,
                        incitingIncident = obj["inciting_incident"]?.jsonPrimitive?.content,
                        narrativeGoal = obj["narrative_goal"]?.jsonPrimitive?.content,
                        startingNpc = obj["starting_npc"]?.jsonPrimitive?.content,
                        openingLine = obj["opening_line"]?.jsonPrimitive?.content
                    )
                )
            }
        } catch (e: Exception) {
            // starts.json not found or invalid
        }
    }

    private suspend fun seedLocations(context: Context, campaignId: String, basePath: String) {
        try {
            val locationsJson = context.assets.open("$basePath/locations.json").bufferedReader().readText()
            val element = json.parseToJsonElement(locationsJson)

            val locations = when {
                element is kotlinx.serialization.json.JsonArray -> element
                element is JsonObject && element.containsKey("surrounding_locations") ->
                    element["surrounding_locations"]?.jsonArray
                element is JsonObject && element.containsKey("locations") ->
                    element["locations"]?.jsonArray
                else -> null
            } ?: return

            // Handle main_city if present
            if (element is JsonObject && element.containsKey("main_city")) {
                val mainCity = element["main_city"]?.jsonObject
                if (mainCity != null) {
                    campaignDao.insertLocation(
                        CampaignLocationEntity(
                            id = "main_city",
                            campaignId = campaignId,
                            name = mainCity["name"]?.jsonPrimitive?.content ?: "Main City",
                            data = mainCity.toString()
                        )
                    )
                }
            }

            for (loc in locations) {
                val obj = loc.jsonObject
                campaignDao.insertLocation(
                    CampaignLocationEntity(
                        id = obj["id"]?.jsonPrimitive?.content ?: "",
                        campaignId = campaignId,
                        name = obj["name"]?.jsonPrimitive?.content,
                        data = obj.toString()
                    )
                )
            }
        } catch (e: Exception) {
            // locations.json not found or invalid
        }
    }

    private suspend fun seedNpcs(context: Context, campaignId: String, basePath: String) {
        try {
            val npcsJson = context.assets.open("$basePath/npcs.json").bufferedReader().readText()
            val element = json.parseToJsonElement(npcsJson)

            val npcs = when {
                element is kotlinx.serialization.json.JsonArray -> element
                element is JsonObject && element.containsKey("npcs") ->
                    element["npcs"]?.jsonArray
                else -> null
            } ?: return

            for (npc in npcs) {
                val obj = npc.jsonObject
                campaignDao.insertNpc(
                    CampaignNpcEntity(
                        id = obj["id"]?.jsonPrimitive?.content ?: "",
                        campaignId = campaignId,
                        locationId = obj["location_id"]?.jsonPrimitive?.content
                            ?: obj["place_id"]?.jsonPrimitive?.content,
                        data = obj.toString()
                    )
                )
            }
        } catch (e: Exception) {
            // npcs.json not found or invalid
        }
    }

    private suspend fun seedQuests(context: Context, campaignId: String, basePath: String) {
        try {
            val questsJson = context.assets.open("$basePath/quests.json").bufferedReader().readText()
            val element = json.parseToJsonElement(questsJson)

            val quests = when {
                element is kotlinx.serialization.json.JsonArray -> element
                else -> kotlinx.serialization.json.JsonArray(listOf(element))
            }

            for (quest in quests) {
                var obj = quest.jsonObject
                var questId = obj["id"]?.jsonPrimitive?.content ?: ""

                // Handle main_quest_detail wrapper
                if (obj.containsKey("main_quest_detail")) {
                    val detail = obj["main_quest_detail"]?.jsonObject
                    if (detail != null) {
                        questId = detail["id"]?.jsonPrimitive?.content ?: questId
                        obj = detail
                    }
                }

                campaignDao.insertQuest(
                    CampaignQuestEntity(
                        id = questId,
                        campaignId = campaignId,
                        data = obj.toString()
                    )
                )
            }
        } catch (e: Exception) {
            // quests.json not found or invalid
        }
    }

    private suspend fun seedEvents(context: Context, campaignId: String, basePath: String) {
        try {
            val eventsJson = context.assets.open("$basePath/events.json").bufferedReader().readText()
            val element = json.parseToJsonElement(eventsJson).jsonObject

            for ((eventType, events) in element) {
                if (events is kotlinx.serialization.json.JsonArray) {
                    for (event in events) {
                        val obj = event.jsonObject
                        campaignDao.insertEvent(
                            CampaignEventEntity(
                                id = obj["id"]?.jsonPrimitive?.content ?: "",
                                campaignId = campaignId,
                                eventType = eventType,
                                data = obj.toString()
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            // events.json not found or invalid
        }
    }

    private suspend fun seedGameData(context: Context) {
        val gameDataDir = "game_data"
        val files = context.assets.list(gameDataDir) ?: return

        val tableMap = mapOf(
            "classes.json" to "class",
            "monsters.json" to "monster",
            "weapons.json" to "weapon",
            "armor.json" to "armor",
            "spells.json" to "spell",
            "items.json" to "item"
        )

        for (filename in files) {
            val type = tableMap[filename] ?: continue
            try {
                val fileJson = context.assets.open("$gameDataDir/$filename").bufferedReader().readText()
                val element = json.parseToJsonElement(fileJson)

                val items = when {
                    element is kotlinx.serialization.json.JsonArray -> element
                    element is JsonObject && element.containsKey("items") ->
                        element["items"]?.jsonArray
                    else -> kotlinx.serialization.json.JsonArray(listOf(element))
                }

                for (item in items) {
                    val obj = item.jsonObject
                    val itemId = obj["id"]?.jsonPrimitive?.content ?: ""
                    val itemName = obj["name"]?.jsonPrimitive?.content ?: ""

                    when (type) {
                        "class" -> gameDataDao.insertClass(GameClassEntity(itemId, itemName, obj.toString()))
                        "monster" -> gameDataDao.insertMonster(GameMonsterEntity(itemId, itemName, obj.toString()))
                        "weapon" -> gameDataDao.insertWeapon(GameWeaponEntity(itemId, itemName, obj.toString()))
                        "armor" -> gameDataDao.insertArmor(GameArmorEntity(itemId, itemName, obj.toString()))
                        "spell" -> gameDataDao.insertSpell(GameSpellEntity(itemId, itemName, obj.toString()))
                        "item" -> gameDataDao.insertItem(GameItemEntity(itemId, itemName, obj.toString()))
                    }
                }
            } catch (e: Exception) {
                // File not found or invalid
            }
        }
    }

    private suspend fun seedDefaultUser() {
        userDao.insert(
            UserEntity(
                id = "default_player",
                username = "Jugador",
                email = "jugador@test.com"
            )
        )
    }

    private suspend fun seedDefaultCharacter() {
        val charData = """
        {
            "name": "Falomir",
            "class": "Bardo",
            "level": 1,
            "experience": 0,
            "background": "Criminal",
            "race": "Humano",
            "stats": {
                "hp": {"max": 10, "current": 10, "temp": 0},
                "ac": 14,
                "proficiency_bonus": 2,
                "attributes": {
                    "strength": 10, "dexterity": 16, "constitution": 12,
                    "intelligence": 16, "wisdom": 8, "charisma": 16
                },
                "spell_slots": {
                    "1": {"max": 2, "current": 2}
                }
            },
            "skills_proficient": ["persuasion", "deception", "stealth", "perception"],
            "weapons": [
                {"name": "Daga", "damage": "1d4", "type": "melee", "properties": ["finesse", "light"]}
            ],
            "armor": {"name": "Armadura de Cuero", "ac": 11, "type": "light"},
            "inventory": [
                {"name": "Herramientas de Ladron", "type": "tool"},
                {"name": "Pocion de Curacion", "type": "potion", "effect": "heal_2d4+2", "quantity": 2},
                {"name": "Antorcha", "type": "light", "quantity": 3}
            ],
            "spells_known": [
                {"name": "Burla Danina", "level": 0, "damage": "1d4", "type": "spell_attack", "range": "near", "save": "WIS"},
                {"name": "Palabra de Curacion", "level": 1, "damage": "1d4+3", "type": "heal", "range": "near"},
                {"name": "Luz", "level": 0, "damage": "0", "type": "utility", "range": "close"}
            ],
            "wallet": {"gold": 15, "silver": 0, "copper": 0}
        }
        """.trimIndent()

        characterDao.insert(
            CharacterEntity(
                id = "char_default",
                userId = "default_player",
                name = "Falomir",
                data = charData
            )
        )
    }
}
```

---

## REPOSITORIES

### 44. `GameRepository.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/data/repository/GameRepository.kt`

```kotlin
package com.dndaiengine.data.repository

import com.dndaiengine.data.local.daos.*
import com.dndaiengine.data.local.entities.*
import kotlinx.serialization.json.Json
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class GameRepository @Inject constructor(
    private val gameDao: GameDao,
    private val gameWorldStateDao: GameWorldStateDao,
    private val gameCharacterDao: GameCharacterDao,
    private val gameLocationDao: GameLocationDao,
    private val campaignDao: CampaignDao
) {
    private val json = Json { ignoreUnknownKeys = true }

    private fun generateId(): String = UUID.randomUUID().toString().take(12)

    suspend fun createGame(
        userId: String,
        campaignId: String,
        characterId: String,
        name: String
    ): String {
        val gameId = generateId()
        gameDao.insert(
            GameEntity(
                id = gameId,
                userId = userId,
                campaignId = campaignId,
                characterId = characterId,
                name = name
            )
        )
        return gameId
    }

    suspend fun getGame(gameId: String): GameEntity? = gameDao.getGame(gameId)

    suspend fun getGamesByUser(userId: String): List<GameEntity> = gameDao.getGamesByUser(userId)

    suspend fun incrementTurn(gameId: String) = gameDao.incrementTurn(gameId)

    suspend fun createWorldState(
        gameId: String,
        currentLocation: String,
        timeDay: Int = 1,
        timeHour: Int = 12,
        timePeriod: String = "morning",
        weather: String = "clear",
        companions: List<String> = emptyList(),
        flags: Map<String, Any> = emptyMap(),
        economy: Map<String, Any> = emptyMap()
    ) {
        gameWorldStateDao.insert(
            GameWorldStateEntity(
                gameId = gameId,
                currentLocation = currentLocation,
                timeDay = timeDay,
                timeHour = timeHour,
                timePeriod = timePeriod,
                weather = weather,
                companions = json.encodeToString(kotlinx.serialization.builtins.ListSerializer(kotlinx.serialization.builtins.serializer<String>()), companions),
                flags = json.encodeToString(kotlinx.serialization.builtins.MapSerializer(kotlinx.serialization.builtins.serializer<String>(), kotlinx.serialization.builtins.serializer<String>()), flags.mapValues { it.value.toString() }),
                economy = json.encodeToString(kotlinx.serialization.builtins.MapSerializer(kotlinx.serialization.builtins.serializer<String>(), kotlinx.serialization.builtins.serializer<String>()), economy.mapValues { it.value.toString() })
            )
        )
    }

    suspend fun getWorldState(gameId: String): GameWorldStateEntity? =
        gameWorldStateDao.getWorldState(gameId)

    suspend fun updateWorldState(
        gameId: String,
        currentLocation: String? = null,
        timeDay: Int? = null,
        timeHour: Int? = null,
        timePeriod: String? = null,
        weather: String? = null,
        companions: String? = null,
        flags: String? = null,
        economy: String? = null
    ) {
        gameWorldStateDao.updateWorldState(
            gameId, currentLocation, timeDay, timeHour, timePeriod,
            weather, companions, flags, economy
        )
    }

    suspend fun createGameCharacter(gameId: String, data: String) {
        gameCharacterDao.insert(GameCharacterEntity(gameId, data))
    }

    suspend fun getGameCharacter(gameId: String): String? =
        gameCharacterDao.getGameCharacter(gameId)

    suspend fun updateGameCharacter(gameId: String, data: String) {
        gameCharacterDao.updateGameCharacter(gameId, data)
    }

    suspend fun copyCampaignToGame(gameId: String, campaignId: String) {
        // Copy locations
        val locations = campaignDao.getCampaignLocations(campaignId)
        val gameLocations = locations.map { loc ->
            GameLocationEntity(
                gameId = gameId,
                locationId = loc.id,
                name = loc.name,
                data = loc.data
            )
        }
        gameLocationDao.insertAll(gameLocations)

        // Copy NPCs, quests, events would be done similarly
        // For now, this is a simplified version
    }
}
```

---

## HILT MODULES

### 45. `DatabaseModule.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/di/DatabaseModule.kt`

```kotlin
package com.dndaiengine.di

import android.content.Context
import androidx.room.Room
import com.dndaiengine.data.local.AppDatabase
import com.dndaiengine.data.local.daos.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "dndaiengine.db"
        )
            .setJournalMode(RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .build()
    }

    @Provides
    fun provideUserDao(db: AppDatabase): UserDao = db.userDao()

    @Provides
    fun provideCampaignDao(db: AppDatabase): CampaignDao = db.campaignDao()

    @Provides
    fun provideCharacterDao(db: AppDatabase): CharacterDao = db.characterDao()

    @Provides
    fun provideGameDao(db: AppDatabase): GameDao = db.gameDao()

    @Provides
    fun provideGameWorldStateDao(db: AppDatabase): GameWorldStateDao = db.gameWorldStateDao()

    @Provides
    fun provideGameCharacterDao(db: AppDatabase): GameCharacterDao = db.gameCharacterDao()

    @Provides
    fun provideGameLocationDao(db: AppDatabase): GameLocationDao = db.gameLocationDao()

    @Provides
    fun provideGameNpcDao(db: AppDatabase): GameNpcDao = db.gameNpcDao()

    @Provides
    fun provideGameQuestDao(db: AppDatabase): GameQuestDao = db.gameQuestDao()

    @Provides
    fun provideGameEventDao(db: AppDatabase): GameEventDao = db.gameEventDao()

    @Provides
    fun provideGameDeltaDao(db: AppDatabase): GameDeltaDao = db.gameDeltaDao()

    @Provides
    fun provideGameHistoryDao(db: AppDatabase): GameHistoryDao = db.gameHistoryDao()

    @Provides
    fun provideGameDataDao(db: AppDatabase): GameDataDao = db.gameDataDao()
}
```

### 46. `NetworkModule.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/di/NetworkModule.kt`

```kotlin
package com.dndaiengine.di

import com.dndaiengine.data.remote.ApiClient
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideApiClient(): ApiClient = ApiClient()
}
```

### 47. `AppModule.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/di/AppModule.kt`

```kotlin
package com.dndaiengine.di

import android.content.Context
import com.dndaiengine.data.local.SeedHelper
import com.dndaiengine.data.local.daos.*
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSeedHelper(
        userDao: UserDao,
        campaignDao: CampaignDao,
        characterDao: CharacterDao,
        gameDataDao: GameDataDao
    ): SeedHelper = SeedHelper(userDao, campaignDao, characterDao, gameDataDao)

    @Provides
    @Singleton
    fun provideApplicationContext(
        @ApplicationContext context: Context
    ): Context = context
}
```

---

## APPLICATION CLASS

### 48. `DnDAIEngineApplication.kt`

**Ubicación**: `app/src/main/java/com/dndaiengine/DnDAIEngineApplication.kt`

```kotlin
package com.dndaiengine

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class DnDAIEngineApplication : Application()
```

---

## ANDROID MANIFEST

### 49. `AndroidManifest.xml`

**Ubicación**: `app/src/main/AndroidManifest.xml`

```xml
<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <uses-permission android:name="android.permission.INTERNET" />

    <application
        android:name=".DnDAIEngineApplication"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="@string/app_name"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.DnDAIEngine">
        <activity
            android:name=".MainActivity"
            android:exported="true"
            android:theme="@style/Theme.DnDAIEngine">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />
                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
```

---

## ASSETS

### 50. Copiar datos del prototipo

Copiar los siguientes archivos desde `../remake/data/` a `app/src/main/assets/`:

```bash
# Desde la raíz del workspace
cp -r remake/data/campaigns/sunless_citadel/* android-app/app/src/main/assets/campaigns/sunless_citadel/
cp -r remake/data/game_data/* android-app/app/src/main/assets/game_data/
cp remake/data/events_catalog.json android-app/app/src/main/assets/
```

---

## CRITERIOS DE ACEPTACIÓN

- [ ] El proyecto compila sin errores (`./gradlew build`)
- [ ] Room database se crea correctamente al iniciar la app
- [ ] SeedHelper carga todos los datos de assets sin errores
- [ ] ApiClient puede hacer una llamada exitosa a DeepSeek API
- [ ] Todos los DAOs están inyectados correctamente vía Hilt
- [ ] GameRepository puede crear y recuperar una partida

---

## NOTAS

1. **API Key**: La API key se almacena en `gradle.properties` y se inyecta vía `BuildConfig`. En producción, usar Android Keystore.

2. **JSON Fields**: Los campos `data` en las entidades son strings JSON. Se parsean en los repositories usando `kotlinx.serialization`.

3. **Composite Keys**: Las tablas con claves compuestas (como `game_npcs`) usan `primaryKeys = ["gameId", "npcId"]` en Room.

4. **WAL Mode**: Room se configura con Write-Ahead Logging para mejor rendimiento concurrente.

5. **Seed on First Run**: El seed debe ejecutarse solo la primera vez que se abre la app. Verificar si la tabla `campaigns` está vacía antes de ejecutar.

6. **Error Handling**: Los métodos del SeedHelper capturan excepciones individualmente para que un archivo malformado no detenga todo el seed.
