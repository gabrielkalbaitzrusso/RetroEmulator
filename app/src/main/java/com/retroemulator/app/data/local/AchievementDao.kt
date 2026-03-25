package com.retroemulator.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operações com conquistas
 */
@Dao
interface AchievementDao {

    @Query("SELECT * FROM achievements WHERE gameId = :gameId ORDER BY points DESC")
    fun getAchievementsByGame(gameId: String): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE gameId = :gameId AND isUnlocked = 1")
    fun getUnlockedAchievements(gameId: String): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE gameId = :gameId AND isUnlocked = 0")
    fun getLockedAchievements(gameId: String): Flow<List<Achievement>>

    @Query("SELECT * FROM achievements WHERE id = :id")
    suspend fun getAchievementById(id: Int): Achievement?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(achievement: Achievement)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(achievements: List<Achievement>)

    @Update
    suspend fun update(achievement: Achievement)

    @Delete
    suspend fun delete(achievement: Achievement)

    @Query("UPDATE achievements SET isUnlocked = 1, unlockedAt = :timestamp WHERE id = :id")
    suspend fun unlockAchievement(id: Int, timestamp: Long)

    @Query("SELECT COUNT(*) FROM achievements WHERE gameId = :gameId")
    fun getTotalAchievementsCount(gameId: String): Flow<Int>

    @Query("SELECT COUNT(*) FROM achievements WHERE gameId = :gameId AND isUnlocked = 1")
    fun getUnlockedAchievementsCount(gameId: String): Flow<Int>

    @Query("SELECT SUM(points) FROM achievements WHERE gameId = :gameId")
    fun getTotalPoints(gameId: String): Flow<Int?>

    @Query("SELECT SUM(points) FROM achievements WHERE gameId = :gameId AND isUnlocked = 1")
    fun getEarnedPoints(gameId: String): Flow<Int?>

    @Query("DELETE FROM achievements WHERE gameId = :gameId")
    suspend fun deleteByGameId(gameId: String)
}
