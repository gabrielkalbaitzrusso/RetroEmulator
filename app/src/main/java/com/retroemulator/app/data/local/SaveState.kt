package com.retroemulator.app.data.local

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * Entidade que representa um save state
 */
@Entity(
    tableName = "save_states",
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
data class SaveState(
    @PrimaryKey
    val id: String,
    
    val gameId: String,
    
    val slot: Int,
    
    val localPath: String,
    
    val cloudSynced: Boolean,
    
    val cloudPath: String?,
    
    val lastSynced: Long?,
    
    val createdAt: Long = System.currentTimeMillis(),
    
    val updatedAt: Long = System.currentTimeMillis()
) {
    /**
     * Retorna o nome do arquivo de save
     */
    fun getSaveFileName(): String {
        return "save_slot_$slot.state"
    }
}
