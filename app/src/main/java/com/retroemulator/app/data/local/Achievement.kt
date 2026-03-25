package com.retroemulator.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidade que representa uma conquista do RetroAchievements
 */
@Entity(
    tableName = "achievements",
    foreignKeys = [
        ForeignKey(
            entity = Game::class,
            parentColumns = ["id"],
            childColumns = ["gameId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("gameId")]
)
data class Achievement(
    @PrimaryKey
    val id: Int,
    
    val gameId: String,
    
    val title: String,
    
    val description: String,
    
    val points: Int,
    
    val badgeUrl: String?,
    
    val isUnlocked: Boolean,
    
    val unlockedAt: Long?,
    
    val isHardcore: Boolean = false,
    
    val rarity: Float? = null
) {
    /**
     * Retorna a raridade da conquista como porcentagem
     */
    fun getRarityPercentage(): String {
        return rarity?.let { "%.1f%%".format(it) } ?: "N/A"
    }

    /**
     * Verifica se é uma conquista rara (< 10%)
     */
    fun isRare(): Boolean {
        return rarity?.let { it < 10.0f } ?: false
    }
}
