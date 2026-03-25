package com.retroemulator.app.ui.library

import android.net.Uri
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.retroemulator.app.R
import com.retroemulator.app.data.local.ConsoleType
import com.retroemulator.app.databinding.ActivityRomPickerBinding
import com.retroemulator.app.core.rom.RomManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

/**
 * Activity para selecionar e adicionar uma ROM do dispositivo
 */
class RomPickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRomPickerBinding
    private lateinit var romManager: RomManager

    companion object {
        const val EXTRA_SELECTED_ROM_URI = "selected_rom_uri"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRomPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        romManager = RomManager(this)

        setupToolbar()
        handleIntent()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.select_rom)
    }

    private fun handleIntent() {
        val uri = intent?.data ?: return
        processRom(uri)
    }

    private fun processRom(uri: Uri) {
        lifecycleScope.launch {
            try {
                // Mostrar loading
                binding.progressBar.visibility = android.view.View.VISIBLE
                binding.layoutContent.visibility = android.view.View.GONE

                // Copiar arquivo para diretório temporário
                val tempFile = File(cacheDir, "temp_rom_${System.currentTimeMillis()}")
                contentResolver.openInputStream(uri)?.use { input ->
                    tempFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }

                // Detectar console baseado na extensão
                val console = detectConsole(tempFile)
                
                if (console == null) {
                    showError(getString(R.string.invalid_rom_format))
                    return@launch
                }

                // Calcular hash
                val hash = romManager.calculateMD5(tempFile)

                // Verificar se já existe
                // TODO: Verificar no banco de dados

                // Mostrar informações da ROM
                showRomInfo(tempFile, console, hash)

            } catch (e: Exception) {
                showError(e.message ?: getString(R.string.error_load_rom))
            } finally {
                binding.progressBar.visibility = android.view.View.GONE
            }
        }
    }

    private suspend fun detectConsole(file: File): ConsoleType? {
        return withContext(Dispatchers.Default) {
            val extension = file.extension.lowercase()
            when {
                extension in listOf("smc", "sfc", "swc", "fig") -> ConsoleType.SNES
                extension in listOf("gba", "agb", "mgba") -> ConsoleType.GBA
                else -> null
            }
        }
    }

    private fun showRomInfo(file: File, console: ConsoleType, hash: String) {
        binding.layoutContent.visibility = android.view.View.VISIBLE
        
        binding.apply {
            textRomName.text = file.name
            textConsole.text = console.displayName
            textFileSize.text = romManager.formatFileSize(file.length())
            textHash.text = hash
            
            // Ícone do console
            val iconRes = when (console) {
                ConsoleType.SNES -> R.drawable.ic_snes
                ConsoleType.GBA -> R.drawable.ic_gba
            }
            imageConsole.setImageResource(iconRes)

            buttonConfirm.setOnClickListener {
                confirmRom(file, console, hash)
            }

            buttonCancel.setOnClickListener {
                finish()
            }
        }
    }

    private fun confirmRom(file: File, console: ConsoleType, hash: String) {
        lifecycleScope.launch {
            try {
                // Salvar ROM no diretório apropriado
                val gameId = UUID.randomUUID().toString()
                val result = romManager.saveRom(file, console, gameId)

                result.onSuccess { savedFile ->
                    // TODO: Adicionar ao banco de dados
                    
                    Toast.makeText(
                        this@RomPickerActivity,
                        getString(R.string.rom_added),
                        Toast.LENGTH_SHORT
                    ).show()

                    // Retornar URI para a MainActivity
                    val intent = android.content.Intent().apply {
                        putExtra(EXTRA_SELECTED_ROM_URI, savedFile.toString())
                    }
                    setResult(RESULT_OK, intent)
                    finish()
                }

                result.onFailure { error ->
                    showError(error.message ?: getString(R.string.error_load_rom))
                }

            } catch (e: Exception) {
                showError(e.message ?: getString(R.string.error_load_rom))
            }
        }
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
        finish()
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            android.R.id.home -> {
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
