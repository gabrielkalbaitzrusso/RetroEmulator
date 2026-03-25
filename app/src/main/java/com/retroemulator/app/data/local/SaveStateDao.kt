package com.retroemulator.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operações com save states
 */
@Dao
interface SaveStateDao {

    @Query("SELECT * FROM save_states WHERE gameId = :gameId ORDER BY slot ASC")
    fun getSaveStatesByGame(gameId: String): Flow<List<SaveState>>

    @Query("SELECT * FROM save_states WHERE id = :id")
    suspend fun getSaveStateById(id: String): SaveState?

    @Query("SELECT * FROM save_states WHERE gameId = :gameId AND slot = :slot")
    suspend fun getSaveStateBySlot(gameId: String, slot: Int): SaveState?

    @Query("SELECT * FROM save_states WHERE cloudSynced = 0")
    suspend fun getUnsyncedSaveStates(): List<SaveState>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(saveState: SaveState)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(saveStates: List<SaveState>)

    @Update
    suspend fun update(saveState: SaveState)

    @Delete
    suspend fun delete(saveState: SaveState)

    @Query("UPDATE save_states SET cloudSynced = 1, cloudPath = :cloudPath, lastSynced = :timestamp, updatedAt = :timestamp WHERE id = :id")
    suspend fun markAsSynced(id: String, cloudPath: String?, timestamp: Long)

    @Query("DELETE FROM save_states WHERE gameId = :gameId")
    suspend fun deleteByGameId(gameId: String)
}
