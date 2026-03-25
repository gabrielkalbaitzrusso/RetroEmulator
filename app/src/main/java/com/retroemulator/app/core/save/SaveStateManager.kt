package com.retroemulator.app.core.save

import android.content.Context
import com.retroemulator.app.RetroEmulatorApp
import com.retroemulator.app.data.local.ConsoleType
import com.retroemulator.app.data.local.SaveState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.util.UUID

/**
 * Gerenciador de Save States - cuida do salvamento local e sincronização
 */
class SaveStateManager(private val context: Context) {

    private val savesDir = File(context.filesDir, "saves")
    private val cloudSyncDir = File(context.cacheDir, "cloud_sync")

    init {
        savesDir.mkdirs()
        cloudSyncDir.mkdirs()
    }

    /**
     * Salva um save state local
     */
    suspend fun saveState(gameId: String, console: ConsoleType, slot: Int, data: ByteArray): Result<SaveState> = withContext(Dispatchers.IO) {
        try {
            val gameDir = File(savesDir, gameId)
            gameDir.mkdirs()

            val saveFile = File(gameDir, "save_slot_$slot.state")
            
            FileOutputStream(saveFile).use { fos ->
                fos.write(data)
            }

            val saveState = SaveState(
                id = UUID.randomUUID().toString(),
                gameId = gameId,
                slot = slot,
                localPath = saveFile.absolutePath,
                cloudSynced = false,
                cloudPath = null,
                lastSynced = null
            )

            // Inserir no database
            RetroEmulatorApp.instance.database.saveStateDao().insert(saveState)

            Result.success(saveState)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Carrega um save state
     */
    suspend fun loadState(saveState: SaveState): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val file = File(saveState.localPath)
            if (!file.exists()) {
                return@withContext Result.failure(FileNotFoundException("Save state file not found"))
            }

            val data = FileInputStream(file).use { fis ->
                fis.readBytes()
            }

            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Prepara dados para sincronização cloud
     */
    suspend fun prepareForCloudSync(saveState: SaveState): Result<File> = withContext(Dispatchers.IO) {
        try {
            val sourceFile = File(saveState.localPath)
            if (!sourceFile.exists()) {
                return@withContext Result.failure(FileNotFoundException("Source file not found"))
            }

            val syncFile = File(cloudSyncDir, "${saveState.id}.state")
            
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(syncFile).use { output ->
                    input.copyTo(output)
                }
            }

            Result.success(syncFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Aplica save state vindo da cloud
     */
    suspend fun applyFromCloud(saveState: SaveState, cloudData: ByteArray): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val destFile = File(saveState.localPath)
            destFile.parentFile?.mkdirs()

            FileOutputStream(destFile).use { fos ->
                fos.write(cloudData)
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deleta um save state
     */
    suspend fun deleteState(saveState: SaveState): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            // Deletar arquivo local
            val localFile = File(saveState.localPath)
            if (localFile.exists()) {
                localFile.delete()
            }

            // Deletar do database
            RetroEmulatorApp.instance.database.saveStateDao().delete(saveState)

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lista todos os save states de um jogo
     */
    fun getSaveStatesForGame(gameId: String): List<File> {
        val gameDir = File(savesDir, gameId)
        return gameDir.listFiles { file -> file.extension == "state" }?.toList() ?: emptyList()
    }

    /**
     * Limpa saves de um jogo específico
     */
    suspend fun clearGameSaves(gameId: String) {
        withContext(Dispatchers.IO) {
            val gameDir = File(savesDir, gameId)
            gameDir.deleteRecursively()
            
            // Remover do database
            RetroEmulatorApp.instance.database.saveStateDao().deleteByGameId(gameId)
        }
    }

    /**
     * Retorna o caminho do diretório de saves para um console
     */
    fun getSaveDirectory(console: ConsoleType): File {
        val dir = File(savesDir, console.folderName)
        dir.mkdirs()
        return dir
    }
}
