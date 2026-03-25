package com.retroemulator.app.core.sync

import android.content.Context
import android.net.Uri
import com.google.api.client.googleapis.extensions.android.gms.auth.GoogleAccountCredential
import com.google.api.client.http.javanet.NetHttpTransport
import com.google.api.client.json.gson.GsonFactory
import com.google.api.services.drive.Drive
import com.google.api.services.drive.DriveScopes
import com.google.api.services.drive.model.File
import com.google.api.services.drive.model.FileList
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.FileOutputStream

/**
 * Gerenciador de sincronização com Google Drive
 * Responsável por upload/download de save states
 */
class GoogleDriveSyncManager(private val context: Context) {

    private var driveService: Drive? = null

    companion object {
        private const val APP_FOLDER_NAME = "RetroEmulator"
        private const val SAVES_FOLDER_NAME = "saves"
    }

    /**
     * Inicializa o serviço do Google Drive com a conta do usuário
     */
    fun initialize(accountName: String) {
        val credential = GoogleAccountCredential.usingOAuth2(
            context,
            listOf(DriveScopes.DRIVE_APPDATA)
        ).setSelectedAccountName(accountName)

        driveService = Drive.Builder(
            NetHttpTransport(),
            GsonFactory.getDefaultInstance(),
            credential
        )
            .setApplicationName("RetroEmulator")
            .build()
    }

    /**
     * Verifica se o serviço está inicializado
     */
    fun isInitialized(): Boolean {
        return driveService != null
    }

    /**
     * Cria ou obtém a pasta do aplicativo no Drive
     */
    private suspend fun getOrCreateAppFolder(): String = withContext(Dispatchers.IO) {
        val drive = driveService ?: throw IllegalStateException("Drive not initialized")

        // Buscar pasta existente
        val query = "mimeType='application/vnd.google-apps.folder' and name='$APP_FOLDER_NAME' and trashed=false"
        val result = drive.files().list().setQ(query).setSpaces("drive").execute()

        if (result.files.isNotEmpty()) {
            return@withContext result.files[0].id
        }

        // Criar nova pasta
        val folderMetadata = File().apply {
            name = APP_FOLDER_NAME
            mimeType = "application/vnd.google-apps.folder"
        }

        val folder = drive.files().create(folderMetadata).execute()
        return@withContext folder.id
    }

    /**
     * Cria ou obtém a pasta de saves
     */
    private suspend fun getOrCreateSavesFolder(parentFolderId: String): String = withContext(Dispatchers.IO) {
        val drive = driveService ?: throw IllegalStateException("Drive not initialized")

        val query = "mimeType='application/vnd.google-apps.folder' and name='$SAVES_FOLDER_NAME' and '$parentFolderId' in parents and trashed=false"
        val result = drive.files().list().setQ(query).setSpaces("drive").execute()

        if (result.files.isNotEmpty()) {
            return@withContext result.files[0].id
        }

        val folderMetadata = File().apply {
            name = SAVES_FOLDER_NAME
            mimeType = "application/vnd.google-apps.folder"
            parents = listOf(parentFolderId)
        }

        val folder = drive.files().create(folderMetadata).execute()
        return@withContext folder.id
    }

    /**
     * Faz upload de um save state para o Google Drive
     */
    suspend fun uploadSaveState(gameId: String, slot: Int, data: ByteArray): Result<String> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(IllegalStateException("Drive not initialized"))

            val parentFolderId = getOrCreateAppFolder()
            val savesFolderId = getOrCreateSavesFolder(parentFolderId)

            // Nome do arquivo: {gameId}_slot_{slot}.state
            val fileName = "${gameId}_slot_$slot.state"

            // Verificar se arquivo já existe
            val query = "name='$fileName' and '$savesFolderId' in parents and trashed=false"
            val existingFiles = drive.files().list().setQ(query).setSpaces("drive").execute()

            val fileId = if (existingFiles.files.isNotEmpty()) {
                // Atualizar arquivo existente
                existingFiles.files[0].id
            } else {
                // Criar novo arquivo
                val fileMetadata = File().apply {
                    name = fileName
                    parents = listOf(savesFolderId)
                }

                val mediaContent = com.google.api.client.http.FileContent(
                    "application/octet-stream",
                    createTempFile(data)
                )

                val file = drive.files().create(fileMetadata, mediaContent).execute()
                file.id
            }

            Result.success(fileId)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Download de um save state do Google Drive
     */
    suspend fun downloadSaveState(gameId: String, slot: Int): Result<ByteArray> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(IllegalStateException("Drive not initialized"))

            val fileName = "${gameId}_slot_$slot.state"
            val parentFolderId = getOrCreateAppFolder()
            val savesFolderId = getOrCreateSavesFolder(parentFolderId)

            // Buscar arquivo
            val query = "name='$fileName' and '$savesFolderId' in parents and trashed=false"
            val result = drive.files().list().setQ(query).setSpaces("drive").execute()

            if (result.files.isEmpty()) {
                return@withContext Result.failure(Exception("File not found"))
            }

            val fileId = result.files[0].id

            // Download do arquivo
            val outputStream = ByteArrayOutputStream()
            drive.files().get(fileId).executeMediaAndDownloadTo(outputStream)

            Result.success(outputStream.toByteArray())
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Lista todos os save states de um jogo no Drive
     */
    suspend fun listSaveStates(gameId: String): Result<List<String>> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(IllegalStateException("Drive not initialized"))

            val parentFolderId = getOrCreateAppFolder()
            val savesFolderId = getOrCreateSavesFolder(parentFolderId)

            val query = "name starts with '${gameId}_slot_' and '$savesFolderId' in parents and trashed=false"
            val result = drive.files().list().setQ(query).setSpaces("drive").execute()

            val fileNames = result.files.map { it.name }
            Result.success(fileNames)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Deleta um save state do Drive
     */
    suspend fun deleteSaveState(gameId: String, slot: Int): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val drive = driveService ?: return@withContext Result.failure(IllegalStateException("Drive not initialized"))

            val fileName = "${gameId}_slot_$slot.state"
            val parentFolderId = getOrCreateAppFolder()
            val savesFolderId = getOrCreateSavesFolder(parentFolderId)

            val query = "name='$fileName' and '$savesFolderId' in parents and trashed=false"
            val result = drive.files().list().setQ(query).setSpaces("drive").execute()

            if (result.files.isNotEmpty()) {
                drive.files().delete(result.files[0].id).execute()
            }

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Sincroniza saves locais com a nuvem
     * Upload de saves locais que ainda não estão na nuvem
     */
    suspend fun syncLocalToCloud(localSaves: List<Pair<String, ByteArray>>): Result<Int> = withContext(Dispatchers.IO) {
        var uploadedCount = 0

        for ((fileName, data) in localSaves) {
            val result = uploadSaveState(fileName.extractGameId(), fileName.extractSlot(), data)
            if (result.isSuccess) {
                uploadedCount++
            }
        }

        Result.success(uploadedCount)
    }

    /**
     * Extrai o game ID do nome do arquivo
     */
    private fun String.extractGameId(): String {
        return this.substringBefore("_slot_")
    }

    /**
     * Extrai o slot do nome do arquivo
     */
    private fun String.extractSlot(): Int {
        return this.substringAfter("_slot_").substringBefore(".").toIntOrNull() ?: 0
    }

    /**
     * Cria arquivo temporário a partir de byte array
     */
    private fun createTempFile(data: ByteArray): java.io.File {
        val tempFile = java.io.File.createTempFile("save_", ".state", context.cacheDir)
        FileOutputStream(tempFile).use { fos ->
            fos.write(data)
        }
        return tempFile
    }
}
