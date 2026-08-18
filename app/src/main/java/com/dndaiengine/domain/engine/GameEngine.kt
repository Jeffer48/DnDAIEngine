package com.dndaiengine.domain.engine

import android.content.Context
import com.dndaiengine.data.local.daos.GameDataDao
import com.dndaiengine.data.repository.GameRepository
import com.dndaiengine.data.repository.NpcRepository
import com.dndaiengine.data.repository.HistoryRepository
import com.dndaiengine.data.repository.DeltaRepository
import com.dndaiengine.domain.agents.*
import com.dndaiengine.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class GameEngine @Inject constructor(
    @ApplicationContext private val context: Context,
    private val gameRepository: GameRepository,
    private val npcRepository: NpcRepository,
    private val historyRepository: HistoryRepository,
    private val deltaRepository: DeltaRepository,
    private val gameDataDao: GameDataDao,
    private val director: DirectorAgent,
    private val bard: BardAgent,
    private val actorConductor: ActorConductorAgent,
    private val actorIndividual: ActorIndividualAgent,
    private val referee: RefereeAgent,
    private val cronista: CronistaAgent,
    private val sculptor: SculptorAgent,
    private val dramaturgo: DramaturgoAgent
) {
    private var gameId: String = ""

    val turnManager by lazy {
        TurnManager(this, director, bard, actorConductor, actorIndividual,
            referee, cronista, sculptor, dramaturgo, gameRepository,
            npcRepository, historyRepository, deltaRepository)
    }
    val combatManager by lazy { CombatManager(this, bard, referee, gameRepository, npcRepository, historyRepository, deltaRepository, gameDataDao) }
    val dialogueManager by lazy { DialogueManager(this, actorIndividual, actorConductor, bard, referee, sculptor, cronista, gameRepository, npcRepository, historyRepository) }
    val dungeonManager by lazy { DungeonManager(this, bard, sculptor, gameRepository, historyRepository) }
    val questManager by lazy { QuestManager(this, bard, cronista, gameRepository, historyRepository) }
    val tradeManager by lazy { TradeManager(gameRepository) }
    val levelUpManager by lazy { LevelUpManager(gameRepository, referee, cronista, gameDataDao, this) }
    val companionManager by lazy { CompanionManager(gameRepository, npcRepository) }
    val eventManager by lazy { EventManager(context, this, dramaturgo, bard, gameRepository, historyRepository) }

    private val _displayText = MutableStateFlow("")
    val displayText: StateFlow<String> = _displayText.asStateFlow()

    private val _gameMode = MutableStateFlow(GameMode.NORMAL)
    val gameMode: StateFlow<GameMode> = _gameMode.asStateFlow()

    var npcCounter: Int = 0
        private set

    fun init(gameId: String) {
        this.gameId = gameId
    }

    suspend fun initAsync() {
        npcCounter = npcRepository.countTemporalNpcs(gameId)
        dialogueManager.resumeActorMode()
    }

    fun getGameId(): String = gameId

    suspend fun getCurrentLocationName(): String {
        if (gameId.isEmpty()) return ""
        val worldState = gameRepository.getWorldStateMap(gameId) ?: return ""
        val locationId = worldState["current_location"] as? String ?: return ""
        val location = gameRepository.getLocationData(gameId, locationId) ?: return locationId
        return location["name"] as? String ?: locationId
    }

    suspend fun processTurn(playerInput: String): String {
        return turnManager.processTurn(playerInput)
    }

    suspend fun processCombatTurn(playerInput: String): String {
        return combatManager.processCombatTurn(playerInput)
    }

    suspend fun processActorTurn(playerInput: String): String {
        return dialogueManager.processActorTurn(playerInput)
    }

    fun getCombatState(): CombatState = combatManager.getCombatState()

    suspend fun getDungeonState(): DungeonState = dungeonManager.getDungeonState()

    fun setGameMode(mode: GameMode) {
        _gameMode.value = mode
    }

    fun updateDisplayText(text: String) {
        _displayText.value = text
    }

    fun incrementNpcCounter() {
        npcCounter++
    }

    suspend fun renderOpeningScene(): String {
        return turnManager.renderOpeningScene()
    }
}

enum class GameMode {
    NORMAL, ACTOR, COMBAT, DUNGEON
}

data class GameState(
    val worldState: WorldState = WorldState(),
    val character: Character = Character(),
    val combatState: CombatState = CombatState(),
    val turnCount: Int = 0
)
