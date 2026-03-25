package com.retroemulator.app.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

/**
 * DAO para operações com jogos
 */
@Dao
interface GameDao {

    @Query("SELECT * FROM games ORDER BY addedAt DESC")
    fun getAllGames(): Flow<List<Game>>

    @Query("SELECT * FROM games ORDER BY lastPlayed DESC NULLS LAST")
    fun getGamesByLastPlayed(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isFavorite = 1 ORDER BY addedAt DESC")
    fun getFavoriteGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE isInstalled = 1 ORDER BY lastPlayed DESC NULLS LAST")
    fun getInstalledGames(): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE console = :console ORDER BY title ASC")
    fun getGamesByConsole(console: ConsoleType): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE title LIKE '%' || :query || '%' ORDER BY title ASC")
    fun searchGames(query: String): Flow<List<Game>>

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun getGameById(id: String): Game?

    @Query("SELECT * FROM games WHERE md5Hash = :hash")
    suspend fun getGameByHash(hash: String): Game?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(game: Game)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(games: List<Game>)

    @Update
    suspend fun update(game: Game)

    @Delete
    suspend fun delete(game: Game)

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun deleteById(id: String)

    @Query("UPDATE games SET lastPlayed = :timestamp, totalPlayTime = totalPlayTime + :playTime WHERE id = :id")
    suspend fun updatePlayTime(id: String, timestamp: Long, playTime: Long)

    @Query("UPDATE games SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: String, isFavorite: Boolean)

    @Query("UPDATE games SET retroAchievementGameId = :raGameId WHERE id = :id")
    suspend fun updateRetroAchievementId(id: String, raGameId: Int?)

    @Query("SELECT COUNT(*) FROM games")
    fun getGameCount(): Flow<Int>

    @Query("SELECT * FROM games WHERE console = :console AND isInstalled = 1")
    fun getInstalledGamesByConsole(console: ConsoleType): Flow<List<Game>>
}
