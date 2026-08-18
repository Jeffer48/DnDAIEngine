package com.dndaiengine.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.dndaiengine.data.remote.KeyStoreManager
import com.dndaiengine.ui.screens.character_creation.CharacterCreationScreen
import com.dndaiengine.ui.screens.character_sheet.CharacterSheetScreen
import com.dndaiengine.ui.screens.companions.CompanionsScreen
import com.dndaiengine.ui.screens.game.GameScreen
import com.dndaiengine.ui.screens.home.HomeScreen
import com.dndaiengine.ui.screens.inventory.InventoryScreen
import com.dndaiengine.ui.screens.quests.QuestsScreen
import com.dndaiengine.ui.screens.settings.SettingsScreen

object Routes {
    const val HOME = "home"
    const val GAME = "game/{gameId}"
    const val SETTINGS = "settings"
    const val CHARACTER_CREATOR = "character_creator"
    const val CHARACTER_SHEET = "character_sheet/{gameId}"
    const val INVENTORY = "inventory/{gameId}"
    const val COMPANIONS = "companions/{gameId}"
    const val QUESTS = "quests/{gameId}"

    fun game(gameId: String) = "game/$gameId"
    fun characterSheet(gameId: String) = "character_sheet/$gameId"
    fun inventory(gameId: String) = "inventory/$gameId"
    fun companions(gameId: String) = "companions/$gameId"
    fun quests(gameId: String) = "quests/$gameId"
}

@Composable
fun AppNavigation(navController: NavHostController, keyStore: KeyStoreManager) {
    NavHost(navController = navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onNewGame = { navController.navigate(Routes.CHARACTER_CREATOR) },
                onLoadGame = { gameId -> navController.navigate(Routes.game(gameId)) },
                onSettings = { navController.navigate(Routes.SETTINGS) }
            )
        }
        composable(
            route = Routes.GAME,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) {
            val gameId = it.arguments?.getString("gameId") ?: return@composable
            GameScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() },
                onOpenCharacterSheet = { navController.navigate(Routes.characterSheet(gameId)) },
                onOpenInventory = { navController.navigate(Routes.inventory(gameId)) },
                onOpenCompanions = { navController.navigate(Routes.companions(gameId)) },
                onOpenQuests = { navController.navigate(Routes.quests(gameId)) }
            )
        }
        composable(Routes.SETTINGS) {
            SettingsScreen(onBack = { navController.popBackStack() }, keyStore = keyStore)
        }
        composable(Routes.CHARACTER_CREATOR) {
            CharacterCreationScreen(
                onComplete = { gameId ->
                    navController.navigate(Routes.game(gameId)) {
                        popUpTo(Routes.CHARACTER_CREATOR) { inclusive = true }
                    }
                },
                onCancel = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.CHARACTER_SHEET,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            CharacterSheetScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.INVENTORY,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            InventoryScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.COMPANIONS,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            CompanionsScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() }
            )
        }
        composable(
            route = Routes.QUESTS,
            arguments = listOf(navArgument("gameId") { type = NavType.StringType })
        ) { backStackEntry ->
            val gameId = backStackEntry.arguments?.getString("gameId") ?: return@composable
            QuestsScreen(
                gameId = gameId,
                onBack = { navController.popBackStack() }
            )
        }
    }
}
