package com.dndaiengine.data.local

import android.content.Context
import android.util.Log
import com.dndaiengine.data.local.daos.CampaignDao
import com.dndaiengine.data.local.daos.CharacterDao
import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.local.daos.UserDao
import com.dndaiengine.data.local.entities.*
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.withTimeoutOrNull
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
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
    private val seedDone = CompletableDeferred<Unit>()

    suspend fun seedAll(context: Context) {
        try {
            seedCampaigns(context)
            seedGameData(context)
            seedDefaultUser()
            seedDefaultCharacter()
        } finally {
            seedDone.complete(Unit)
        }
    }

    /**
     * Espera a que el seed termine antes de crear una partida, para que la
     * campaña (starts, locations, npcs, quests) esté disponible y la escena
     * de apertura se pueda generar. Nunca bloquea para siempre: tras un
     * timeout razonable se continúa igualmente.
     */
    suspend fun awaitSeeded(timeoutMillis: Long = 15_000) {
        withTimeoutOrNull(timeoutMillis) { seedDone.await() }
    }

    private suspend fun seedCampaigns(context: Context) {
        val campaignsDir = "campaigns"
        val campaignDirs = context.assets.list(campaignsDir) ?: return

        for (campaignDir in campaignDirs) {
            val campaignId = campaignDir
            val basePath = "$campaignsDir/$campaignDir"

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
                Log.w("SeedHelper", "Failed to seed campaign meta for $campaignDir", e)
            }

            seedStarts(context, campaignId, basePath)
            seedLocations(context, campaignId, basePath)
            seedNpcs(context, campaignId, basePath)
            seedQuests(context, campaignId, basePath)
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
            Log.w("SeedHelper", "Failed to seed starts for $campaignId", e)
        }
    }

    private suspend fun seedLocations(context: Context, campaignId: String, basePath: String) {
        try {
            val locationsJson = context.assets.open("$basePath/locations.json").bufferedReader().readText()
            val element = json.parseToJsonElement(locationsJson)

            val locations = when {
                element is JsonArray -> element
                element is JsonObject && element.containsKey("surrounding_locations") ->
                    element["surrounding_locations"]?.jsonArray
                element is JsonObject && element.containsKey("locations") ->
                    element["locations"]?.jsonArray
                else -> null
            } ?: return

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
            Log.w("SeedHelper", "Failed to seed locations for $campaignId", e)
        }
    }

    private suspend fun seedNpcs(context: Context, campaignId: String, basePath: String) {
        try {
            val npcsJson = context.assets.open("$basePath/npcs.json").bufferedReader().readText()
            val element = json.parseToJsonElement(npcsJson)

            val npcs = when {
                element is JsonArray -> element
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
            Log.w("SeedHelper", "Failed to seed NPCs for $campaignId", e)
        }
    }

    private suspend fun seedQuests(context: Context, campaignId: String, basePath: String) {
        try {
            val questsJson = context.assets.open("$basePath/quests.json").bufferedReader().readText()
            val element = json.parseToJsonElement(questsJson)

            val quests = when {
                element is JsonArray -> element
                else -> JsonArray(listOf(element))
            }

            for (quest in quests) {
                var obj = quest.jsonObject
                var questId = obj["id"]?.jsonPrimitive?.content ?: ""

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
            Log.w("SeedHelper", "Failed to seed quests for $campaignId", e)
        }
    }

    private suspend fun seedEvents(context: Context, campaignId: String, basePath: String) {
        try {
            val eventsJson = context.assets.open("$basePath/events.json").bufferedReader().readText()
            val obj = json.parseToJsonElement(eventsJson).jsonObject ?: return

            for ((eventType, events) in obj) {
                if (events is JsonArray) {
                    for (event in events) {
                        val ev = event.jsonObject
                        campaignDao.insertEvent(
                            CampaignEventEntity(
                                id = ev["id"]?.jsonPrimitive?.content ?: "",
                                campaignId = campaignId,
                                eventType = eventType,
                                data = ev.toString()
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Log.w("SeedHelper", "Failed to seed events for $campaignId", e)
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
                    element is JsonArray -> element
                    element is JsonObject && element.containsKey("items") ->
                        element["items"]?.jsonArray ?: return
                    else -> JsonArray(listOf(element))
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
                Log.w("SeedHelper", "Failed to seed game data from $filename", e)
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
