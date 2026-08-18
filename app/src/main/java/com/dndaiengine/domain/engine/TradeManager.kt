package com.dndaiengine.domain.engine

import com.dndaiengine.data.repository.GameRepository
import javax.inject.Inject

class TradeManager @Inject constructor(
    private val gameRepository: GameRepository
) {
    suspend fun executeTrade(trade: Map<String, Any>): String {
        val action = trade["action"] as? String ?: return ""
        val gameId = trade["game_id"] as? String ?: ""
        val character = gameRepository.getGameCharacterData(gameId) ?: return "Personaje no encontrado"

        return when (action) {
            "buy" -> handleBuy(gameId, trade, character)
            "sell" -> handleSell(gameId, trade, character)
            else -> "Accion de comercio no valida"
        }
    }

    private suspend fun handleBuy(gameId: String, trade: Map<String, Any>, character: Map<String, Any>): String {
        val price = (trade["price_gp"] as? Number)?.toInt() ?: 0
        @Suppress("UNCHECKED_CAST")
        val wallet = (character["wallet"] as? Map<String, Any>)?.toMutableMap() ?: return "Sin wallet"
        val gold = (wallet["gold"] as? Number)?.toInt() ?: 0
        if (gold < price) return "No tienes suficiente oro (tienes $gold, necesitas $price)"
        wallet["gold"] = gold - price
        gameRepository.updateGameCharacterData(gameId, character.toMutableMap().also { it["wallet"] = wallet })
        return "Compra exitosa por $price gp. Te quedan ${gold - price} gp."
    }

    private suspend fun handleSell(gameId: String, trade: Map<String, Any>, character: Map<String, Any>): String {
        val price = (trade["price_gp"] as? Number)?.toInt() ?: 0
        @Suppress("UNCHECKED_CAST")
        val wallet = (character["wallet"] as? Map<String, Any>)?.toMutableMap() ?: return "Sin wallet"
        val gold = (wallet["gold"] as? Number)?.toInt() ?: 0
        wallet["gold"] = gold + price
        gameRepository.updateGameCharacterData(gameId, character.toMutableMap().also { it["wallet"] = wallet })
        return "Venta exitosa por $price gp. Ahora tienes ${gold + price} gp."
    }
}
