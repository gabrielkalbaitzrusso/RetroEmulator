package com.retroemulator.app.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Entidade que representa um jogo na biblioteca
 */
@Entity(tableName = "games")
data class Game(
    @PrimaryKey
    val id: String,
    
    val title: String,
    
    val console: ConsoleType,
    
    val romPath: String,
    
    val fileSize: Long,
    
    val md5Hash: String?,
    
    val isInstalled: Boolean,
    
    val lastPlayed: Long?,
    
    val totalPlayTime: Long,
    
    val isFavorite: Boolean,
    
    val retroAchievementGameId: Int?,
    
    val coverImageUrl: String?,
    
    val addedAt: Long = System.currentTimeMillis()
) {
    /**
     * Retorna o nome do arquivo da ROM
     */
    fun getRomFileName(): String {
        return romPath.substringAfterLast('/')
    }

    /**
     * Retorna o tempo de jogo formatado
     */
    fun getFormattedPlayTime(): String {
        val hours = totalPlayTime / 3600
        val minutes = (totalPlayTime % 3600) / 60
        
        return when {
            hours > 0 -> "${hours}h ${minutes}m"
            minutes > 0 -> "${minutes}m"
            else -> "< 1m"
        }
    }
}
