package com.retroemulator.app.core.achievement

import com.retroemulator.app.RetroEmulatorApp
import com.retroemulator.app.data.local.Achievement
import com.retroemulator.app.data.local.Game
import com.retroemulator.app.data.remote.RetroAchievementsApi
import com.retroemulator.app.data.remote.RetroAchievementsAuthManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.withContext
import java.util.UUID

/**
 * Gerenciador de conquistas do RetroAchievements
 * Responsável por tracking em tempo real e sincronização
 */
class AchievementTracker {

    private val api = RetroAchievementsApi.create()
    private val authManager = RetroAchievementsAuthManager()
    private val database = RetroEmulatorApp.instance.database

    /**
     * Verifica se usuário está logado no RetroAchievements
     */
    suspend fun isLoggedIn(): Boolean {
        return authManager.getTokenSync() != null
    }

    /**
     * Identifica um jogo pelo hash MD5 da ROM
     * @return GameID do RetroAchievements ou null se não encontrado
     */
    suspend fun identifyGameByHash(md5Hash: String): Int? {
        return try {
            val response = api.getGameByHash(md5Hash)
            if (response.isSuccessful && response.body()?.Success == true) {
                response.body()?.GameID
            } else {
                null
            }
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Carrega conquistas de um jogo do RetroAchievements
     */
    suspend fun loadAchievements(gameId: String, raGameId: Int): Result<List<Achievement>> {
        return try {
            val credentials = authManager.getCredentials()
            val username = credentials.first
            val token = credentials.second

            if (username == null || token == null) {
                return Result.failure(Exception("Usuário não logado"))
            }

            val response = api.getGameInfo(raGameId, username, token)

            if (response.isSuccessful && response.body() != null) {
                val apiAchievements = response.body()!!.Achievements ?: emptyList()

                val achievements = apiAchievements.map { apiAch ->
                    Achievement(
                        id = apiAch.ID,
                        gameId = gameId,
                        title = apiAch.Title,
                        description = apiAch.Description,
                        points = apiAch.Points,
                        badgeUrl = "https://retroachievements.org/Badge/${apiAch.BadgeName}.png",
                        isUnlocked = false, // Será atualizado pelo getUserGameProgress
                        unlockedAt = null,
                        isHardcore = false,
                        rarity = calculateRarity(apiAch.NumAwarded, apiAch.NumAwardedHardcore)
                    )
                }

                // Salvar no banco de dados
                database.achievementDao().insertAll(achievements)

                Result.success(achievements)
            } else {
                Result.failure(Exception("Erro ao carregar conquistas"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Carrega o progresso do usuário em um jogo
     */
    suspend fun loadUserProgress(gameId: String, raGameId: Int): Result<Unit> {
        return try {
            val credentials = authManager.getCredentials()
            val username = credentials.first
            val token = credentials.second

            if (username == null || token == null) {
                return Result.failure(Exception("Usuário não logado"))
            }

            val response = api.getUserGameProgress(raGameId, username, token)

            if (response.isSuccessful && response.body() != null) {
                val userProgress = response.body()!!
                val unlockedAchievements = userProgress.Achievements?.filter {
                    it.DateEarned != null || it.DateEarnedHardcore != null
                } ?: emptyList()

                // Atualizar conquistas no banco de dados
                for (apiAch in unlockedAchievements) {
                    val unlockedAt = parseDate(apiAch.DateEarned ?: apiAch.DateEarnedHardcore)
                    val isHardcore = apiAch.DateEarnedHardcore != null

                    database.achievementDao().update(
                        Achievement(
                            id = apiAch.ID,
                            gameId = gameId,
                            title = apiAch.Title,
                            description = apiAch.Description,
                            points = apiAch.Points,
                            badgeUrl = "https://retroachievements.org/Badge/${apiAch.BadgeName}.png",
                            isUnlocked = true,
                            unlockedAt = unlockedAt,
                            isHardcore = isHardcore,
                            rarity = calculateRarity(apiAch.NumAwarded, apiAch.NumAwardedHardcore)
                        )
                    )
                }

                Result.success(Unit)
            } else {
                Result.failure(Exception("Erro ao carregar progresso"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Submete uma conquista desbloqueada
     */
    suspend fun submitAchievement(achievementId: Int, hardcore: Boolean = false): Result<Unit> {
        return try {
            val credentials = authManager.getCredentials()
            val username = credentials.first
            val token = credentials.second

            if (username == null || token == null) {
                return Result.failure(Exception("Usuário não logado"))
            }

            val response = api.submitAward(
                username = username,
                token = token,
                achievementId = achievementId,
                hardcore = if (hardcore) 1 else 0
            )

            if (response.isSuccessful && response.body()?.Success == true) {
                // Atualizar no banco de dados
                database.achievementDao().unlockAchievement(
                    achievementId,
                    System.currentTimeMillis()
                )

                Result.success(Unit)
            } else {
                Result.failure(Exception(response.body()?.Error ?: "Erro ao submeter conquista"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Flow que monitora conquistas desbloqueadas em tempo real
     * Faz polling a cada 30 segundos
     */
    fun trackAchievements(gameId: String, raGameId: Int): Flow<List<Achievement>> = flow {
        while (true) {
            val result = loadUserProgress(gameId, raGameId)
            if (result.isSuccess) {
                val achievements = database.achievementDao()
                    .getAchievementsByGame(gameId)
                    .first()
                emit(achievements)
            }
            kotlinx.coroutines.delay(30000) // 30 segundos
        }
    }.flowOn(Dispatchers.IO)

    /**
     * Sincroniza conquistas de um jogo com o RetroAchievements
     */
    suspend fun syncGameAchievements(game: Game): Result<Unit> = withContext(Dispatchers.IO) {
        // Verificar se já tem RA Game ID
        var raGameId = game.retroAchievementGameId

        // Se não tem, tentar identificar pelo hash
        if (raGameId == null && game.md5Hash != null) {
            raGameId = identifyGameByHash(game.md5Hash)
            if (raGameId != null) {
                // Salvar RA Game ID no banco
                database.gameDao().updateRetroAchievementId(game.id, raGameId)
            }
        }

        if (raGameId == null) {
            return@withContext Result.failure(Exception("Jogo não encontrado no RetroAchievements"))
        }

        // Carregar conquistas
        val loadResult = loadAchievements(game.id, raGameId)
        if (loadResult.isFailure) {
            return@withContext Result.failure(loadResult.exceptionOrNull())
        }

        // Carregar progresso do usuário
        loadUserProgress(game.id, raGameId)
    }

    /**
     * Calcula raridade da conquista baseado em quantos usuários desbloquearam
     */
    private fun calculateRarity(numAwarded: Int, numAwardedHardcore: Int): Float? {
        // NOTA: Isso é uma simplificação - o ideal é buscar dados totais de jogadores
        return null
    }

    /**
     * Parse de data do RetroAchievements
     */
    private fun parseDate(dateString: String?): Long? {
        if (dateString == null) return null
        return try {
            // Formato: "2024-01-15 14:30:00"
            val format = java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss", java.util.Locale.getDefault())
            format.parse(dateString)?.time
        } catch (e: Exception) {
            null
        }
    }

    /**
     * Verifica se uma conquista foi desbloqueada desde o último check
     */
    suspend fun checkNewUnlocks(gameId: String, raGameId: Int): List<Achievement> {
        val result = loadUserProgress(gameId, raGameId)
        if (result.isFailure) return emptyList()

        // Buscar conquistas recém desbloqueadas (últimos 5 minutos)
        val fiveMinutesAgo = System.currentTimeMillis() - 5 * 60 * 1000
        return database.achievementDao()
            .getUnlockedAchievements(gameId)
            .first()
            .filter { it.unlockedAt != null && it.unlockedAt!! > fiveMinutesAgo }
    }
}
