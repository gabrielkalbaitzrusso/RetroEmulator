package com.retroemulator.app.core.achievement

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.retroemulator.app.RetroEmulatorApp
import com.retroemulator.app.data.local.ConsoleType
import kotlinx.coroutines.flow.first

/**
 * Worker para sincronização em background das conquistas
 */
class AchievementSyncWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        const val WORK_NAME = "achievement_sync"
    }

    private val tracker = AchievementTracker()
    private val database = RetroEmulatorApp.instance.database

    override suspend fun doWork(): Result {
        return try {
            // Verificar se está logado
            if (!tracker.isLoggedIn()) {
                return Result.success() // Não está logado, skip
            }

            // Buscar todos os jogos com RetroAchievement ID
            val games = database.gameDao()
                .getGamesByConsole(ConsoleType.SNES)
                .first()

            // Sincronizar cada jogo
            for (game in games) {
                if (game.retroAchievementGameId != null) {
                    tracker.syncGameAchievements(game)
                }
            }

            Result.success()
        } catch (e: Exception) {
            Result.retry()
        }
    }
}
