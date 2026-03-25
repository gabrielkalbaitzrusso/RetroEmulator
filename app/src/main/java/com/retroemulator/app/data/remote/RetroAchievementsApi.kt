package com.retroemulator.app.data.remote

import com.retroemulator.app.data.local.Achievement
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * API do RetroAchievements
 * Documentação: https://retroachievements.org/API.php
 */
interface RetroAchievementsApi {

    companion object {
        private const val BASE_URL = "https://retroachievements.org/API/"
        
        // Console IDs
        const val CONSOLE_SNES = 3
        const val CONSOLE_GBA = 5

        fun create(): RetroAchievementsService {
            val retrofit = Retrofit.Builder()
                .baseUrl(BASE_URL)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
            
            return retrofit.create(RetroAchievementsService::class.java)
        }
    }
}

/**
 * Service interface para chamadas da API
 */
interface RetroAchievementsService {

    /**
     * Obtém token de autenticação
     */
    @GET("API_GetToken.php")
    suspend fun getToken(
        @Query("u") username: String,
        @Query("p") password: String
    ): Response<TokenResponse>

    /**
     * Obtém lista de jogos de um console
     */
    @GET("API_GetGameList.php")
    suspend fun getGameList(
        @Query("c") consoleId: Int,
        @Query("u") username: String,
        @Query("t") token: String
    ): Response<GameListResponse>

    /**
     * Obtém informações e progresso de um jogo
     */
    @GET("API_GetGameInfoAndProgress.php")
    suspend fun getGameInfo(
        @Query("g") gameId: Int,
        @Query("u") username: String,
        @Query("t") token: String
    ): Response<GameInfoResponse>

    /**
     * Obtém progresso do usuário em um jogo
     */
    @GET("API_GetUserGameProgress.php")
    suspend fun getUserGameProgress(
        @Query("g") gameId: Int,
        @Query("u") username: String,
        @Query("t") token: String
    ): Response<UserProgressResponse>

    /**
     * Submete conquista desbloqueada
     */
    @GET("API_SubmitAward.php")
    suspend fun submitAward(
        @Query("u") username: String,
        @Query("t") token: String,
        @Query("a") achievementId: Int,
        @Query("h") hardcore: Int = 0
    ): Response<SubmitAwardResponse>

    /**
     * Identifica jogo por hash MD5
     */
    @GET("API_GetGame.php")
    suspend fun getGameByHash(
        @Query("m") md5Hash: String
    ): Response<GameHashResponse>

    /**
     * Obtém informações do usuário
     */
    @GET("API_GetUserProfile.php")
    suspend fun getUserProfile(
        @Query("u") username: String,
        @Query("t") token: String
    ): Response<UserProfileResponse>
}

/**
 * Respostas da API
 */
data class TokenResponse(
    val Success: Boolean,
    val Token: String?,
    val Error: String?
)

data class GameListResponse(
    val Success: Boolean,
    val Games: List<GameApi>?,
    val Error: String?
)

data class GameApi(
    val ID: Int,
    val Title: String,
    val ConsoleID: Int,
    val ConsoleName: String,
    val Flags: Int,
    val ImageIcon: String?,
    val ImageTitle: String?,
    val ImageIngame: String?,
    val ImageBoxArt: String?
)

data class GameInfoResponse(
    val Success: Boolean,
    val ID: Int,
    val Title: String,
    val ConsoleID: Int,
    val ForumTopicID: Int?,
    val Flags: Int,
    val ImageIcon: String?,
    val ImageTitle: String?,
    val ImageIngame: String?,
    val ImageBoxArt: String?,
    val Publisher: String?,
    val Developer: String?,
    val Genre: String?,
    val Released: String?,
    val GameTitle: String?,
    val Console: String?,
    val Achievements: List<AchievementApi>?,
    val NumAwardedToUser: Int?,
    val NumPossibleAchievements: Int?,
    val PossibleScore: Int?,
    val UserScore: Int?
)

data class AchievementApi(
    val ID: Int,
    val NumAwarded: Int,
    val NumAwardedHardcore: Int,
    val Title: String,
    val Description: String,
    val Points: Int,
    val TrueRatio: Int,
    val Author: String,
    val DateModified: String,
    val DateCreated: String,
    val BadgeName: String,
    val DisplayOrder: Int,
    val MemAddr: String
)

data class UserProgressResponse(
    val Success: Boolean,
    val GameID: Int,
    val NumAwardedToUser: Int,
    val NumPossibleAchievements: Int,
    val UserIsAuthor: Boolean,
    val Achievements: List<UserAchievementProgress>?
)

data class UserAchievementProgress(
    val ID: Int,
    val NumAwarded: Int,
    val NumAwardedHardcore: Int,
    val Title: String,
    val Description: String,
    val Points: Int,
    val TrueRatio: Int,
    val Author: String,
    val DateModified: String,
    val DateCreated: String,
    val BadgeName: String,
    val DisplayOrder: Int,
    val MemAddr: String,
    val DateEarned: String?,
    val DateEarnedHardcore: String?
)

data class SubmitAwardResponse(
    val Success: Boolean,
    val Error: String?
)

data class GameHashResponse(
    val Success: Boolean,
    val GameID: Int?,
    val Error: String?
)

data class UserProfileResponse(
    val Success: Boolean,
    val User: String?,
    val TotalPoints: Int?,
    val TotalTruePoints: Int?,
    val Permissions: Int?,
    val MemberSince: String?,
    val LastActivity: String?,
    val RecentlyPlayedCount: Int?,
    val RecentlyPlayed: List<RecentlyPlayedGame>?,
    val Error: String?
)

data class RecentlyPlayedGame(
    val GameID: Int,
    val ConsoleID: Int,
    val ConsoleName: String,
    val GameTitle: String,
    val LastPlayed: String
)
