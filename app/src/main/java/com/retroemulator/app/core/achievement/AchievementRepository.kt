package com.retroemulator.app.core.achievement

import com.retroemulator.app.data.local.Achievement
import com.retroemulator.app.data.local.Game
import kotlinx.coroutines.flow.Flow

/**
 * Repositório de conquistas - camada intermediária entre UI e dados
 */
class AchievementRepository {

    private val tracker = AchievementTracker()

    /**
     * Sincroniza conquistas de um jogo com RetroAchievements
     */
    suspend fun syncGame(game: Game): Result<Unit> {
        return tracker.syncGameAchievements(game)
    }

    /**
     * Obtém conquistas de um jogo como Flow
     */
    fun getAchievementsFlow(gameId: String): Flow<List<Achievement>> {
        // TODO: Implementar com DAO
        return tracker.trackAchievements(gameId, 0)
    }

    /**
     * Verifica novas conquistas desbloqueadas
     */
    suspend fun checkNewUnlocks(gameId: String, raGameId: Int): List<Achievement> {
        return tracker.checkNewUnlocks(gameId, raGameId)
    }

    /**
     * Identifica jogo pelo hash
     */
    suspend fun identifyGame(md5Hash: String): Int? {
        return tracker.identifyGameByHash(md5Hash)
    }

    /**
     * Verifica se está logado
     */
    suspend fun isLoggedIn(): Boolean {
        return tracker.isLoggedIn()
    }
}
