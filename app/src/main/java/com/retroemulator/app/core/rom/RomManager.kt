package com.retroemulator.app.core.rom

import android.content.Context
import com.retroemulator.app.RetroEmulatorApp
import com.retroemulator.app.data.local.ConsoleType
import com.retroemulator.app.data.local.Game
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.MessageDigest

/**
 * Gerenciador de ROMs - cuida do armazenamento e hash de ROMs
 */
class RomManager(private val context: Context) {

    private val romsDir = File(context.filesDir, "roms")
    private val tempDir = File(context.cacheDir, "temp")

    init {
        romsDir.mkdirs()
        tempDir.mkdirs()
    }

    /**
     * Calcula o hash MD5 de um arquivo
     */
    suspend fun calculateMD5(file: File): String = withContext(Dispatchers.IO) {
        val md = MessageDigest.getInstance("MD5")
        FileInputStream(file).use { fis ->
            val buffer = ByteArray(8192)
            var bytesRead: Int
            while (fis.read(buffer).also { bytesRead = it } != -1) {
                md.update(buffer, 0, bytesRead)
            }
        }
        md.digest().joinToString("") { "%02x".format(it) }
    }

    /**
     * Salva uma ROM no diretório apropriado
     */
    suspend fun saveRom(sourceFile: File, console: ConsoleType, gameId: String): Result<File> = withContext(Dispatchers.IO) {
        try {
            val consoleDir = File(romsDir, console.folderName)
            consoleDir.mkdirs()

            val extension = sourceFile.extension.lowercase()
            val destFile = File(consoleDir, "$gameId.$extension")

            // Copiar arquivo
            FileInputStream(sourceFile).use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }

            Result.success(destFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Remove uma ROM do dispositivo
     */
    suspend fun deleteRom(game: Game): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val romFile = File(game.romPath)
            if (romFile.exists()) {
                romFile.delete()
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Verifica se uma ROM existe
     */
    fun romExists(path: String): Boolean {
        return File(path).exists()
    }

    /**
     * Retorna o diretório de ROMs de um console
     */
    fun getRomDirectory(console: ConsoleType): File {
        val dir = File(romsDir, console.folderName)
        dir.mkdirs()
        return dir
    }

    /**
     * Lista todas as ROMs de um console
     */
    fun listRoms(console: ConsoleType): List<File> {
        val dir = getRomDirectory(console)
        return dir.listFiles()?.toList() ?: emptyList()
    }

    /**
     * Retorna o tamanho total das ROMs em bytes
     */
    suspend fun getTotalRomSize(): Long = withContext(Dispatchers.IO) {
        romsDir.walkTopDown()
            .filter { it.isFile }
            .map { it.length() }
            .sum()
    }

    /**
     * Formata tamanho em bytes para string legível
     */
    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024 -> "$bytes B"
            bytes < 1024 * 1024 -> "${bytes / 1024} KB"
            bytes < 1024 * 1024 * 1024 -> "${bytes / (1024 * 1024)} MB"
            else -> "${bytes / (1024 * 1024 * 1024)} GB"
        }
    }

    /**
     * Valida se o arquivo é uma ROM válida baseada na extensão
     */
    fun isValidRomFile(file: File, console: ConsoleType): Boolean {
        val extension = file.extension.lowercase()
        
        return when (console) {
            ConsoleType.SNES -> extension in listOf("smc", "sfc", "swc", "fig")
            ConsoleType.GBA -> extension in listOf("gba", "agb", "mgba")
        }
    }

    /**
     * Limpa arquivos temporários
     */
    fun clearTempFiles() {
        tempDir.listFiles()?.forEach { it.delete() }
    }
}
