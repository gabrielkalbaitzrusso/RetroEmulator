package com.retroemulator.app.ui.player

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.retroemulator.app.R
import com.retroemulator.app.core.achievement.AchievementTracker
import com.retroemulator.app.core.emulator.EmulatorButton
import com.retroemulator.app.core.emulator.EmulatorCore
import com.retroemulator.app.data.local.ConsoleType
import com.retroemulator.app.databinding.ActivityEmulatorBinding
import com.retroemulator.app.emulators.gba.GbaEmulator
import com.retroemulator.app.emulators.snes.SnesEmulator
import kotlinx.coroutines.launch

/**
 * Activity principal de emulação
 * Contém o surface para renderização e controles na tela
 */
class EmulatorActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEmulatorBinding
    private lateinit var emulator: EmulatorCore
    private lateinit var achievementTracker: AchievementTracker

    private var gameId: String? = null
    private var raGameId: Int? = null

    companion object {
        const val EXTRA_GAME_ID = "game_id"
        const val EXTRA_CONSOLE = "console"
        const val EXTRA_ROM_PATH = "rom_path"
        const val EXTRA_RA_GAME_ID = "ra_game_id"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEmulatorBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Esconder system bars para fullscreen
        hideSystemUI()

        // Obter parâmetros
        val consoleName = intent.getStringExtra(EXTRA_CONSOLE) ?: run {
            finish()
            return
        }

        val romPath = intent.getStringExtra(EXTRA_ROM_PATH) ?: run {
            finish()
            return
        }

        gameId = intent.getStringExtra(EXTRA_GAME_ID)
        raGameId = intent.getIntExtra(EXTRA_RA_GAME_ID, 0).takeIf { it > 0 }

        // Inicializar emulador baseado no console
        emulator = when (consoleName) {
            "SNES" -> SnesEmulator()
            "GBA" -> GbaEmulator()
            else -> {
                Toast.makeText(this, "Console não suportado", Toast.LENGTH_SHORT).show()
                finish()
                return
            }
        }

        // Inicializar RetroAchievements tracker
        achievementTracker = AchievementTracker()

        setupViews()
        loadRom(romPath)
        setupAchievementTracking()
    }

    private fun setupAchievementTracking() {
        val gid = gameId ?: return
        val raid = raGameId ?: return

        // Iniciar tracking em background
        lifecycleScope.launch {
            achievementTracker.trackAchievements(gid, raid).collect { achievements ->
                val unlocked = achievements.count { it.isUnlocked }
                val total = achievements.size
                // Atualizar UI com progresso
                // TODO: Mostrar UI de conquistas
            }
        }

        // Check inicial de conquistas
        lifecycleScope.launch {
            val newUnlocks = achievementTracker.checkNewUnlocks(gid, raid)
            for (achievement in newUnlocks) {
                showAchievementUnlocked(achievement)
            }
        }
    }

    private fun showAchievementUnlocked(achievement: com.retroemulator.app.data.local.Achievement) {
        Toast.makeText(
            this,
            "🏆 ${achievement.title} (+${achievement.points} pts)",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun setupViews() {
        // Toolbar
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            onBackPressedDispatcher.onBackPressed()
        }

        // Controles de menu
        binding.buttonSaveState.setOnClickListener {
            saveState()
        }

        binding.buttonLoadState.setOnClickListener {
            loadState()
        }

        binding.buttonReset.setOnClickListener {
            emulator.reset()
        }

        binding.buttonFastForward.setOnCheckedChangeListener { _, isChecked ->
            emulator.setFastForward(isChecked)
        }

        // Controles na tela (overlay)
        setupOnScreenControls()
    }

    private fun setupOnScreenControls() {
        // D-Pad
        binding.buttonUp.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.UP, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonDown.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.DOWN, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonLeft.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.LEFT, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonRight.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.RIGHT, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        // Botões de ação
        binding.buttonA.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.A, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonB.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.B, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonX.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.X, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonY.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.Y, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        // Shoulder buttons
        binding.buttonL.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.L, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonR.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.R, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        // Start/Select
        binding.buttonStart.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.START, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }

        binding.buttonSelect.setOnTouchListener { _, event ->
            emulator.setInput(EmulatorButton.SELECT, event.action == android.view.MotionEvent.ACTION_DOWN)
            false
        }
    }

    private fun loadRom(romPath: String) {
        // Inicializar emulador
        if (!emulator.init()) {
            Toast.makeText(this, "Erro ao inicializar emulador", Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Carregar ROM
        if (!emulator.loadRom(romPath)) {
            Toast.makeText(this, getString(R.string.error_load_rom), Toast.LENGTH_SHORT).show()
            finish()
            return
        }

        // Iniciar loop de emulação
        startEmulationLoop()
    }

    private fun startEmulationLoop() {
        // TODO: Implementar thread de emulação
        // Isso deve rodar a 60fps e atualizar o SurfaceView
    }

    private fun saveState() {
        val slot = 0 // TODO: Implementar seleção de slots
        val data = emulator.saveState(slot)
        
        if (data != null) {
            // TODO: Salvar no banco de dados
            Toast.makeText(this, "Estado salvo", Toast.LENGTH_SHORT).show()
        } else {
            Toast.makeText(this, getString(R.string.error_save_state), Toast.LENGTH_SHORT).show()
        }
    }

    private fun loadState() {
        // TODO: Carregar estado salvo
        Toast.makeText(this, "Carregar estado (não implementado)", Toast.LENGTH_SHORT).show()
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
    }

    override fun onPause() {
        super.onPause()
        // Salvar estado automaticamente ao pausar
        saveState()
    }

    override fun onDestroy() {
        super.onDestroy()
        emulator.stop()
    }

    /**
     * Esconde system bars para experiência fullscreen
     */
    private fun hideSystemUI() {
        window.decorView.systemUiVisibility = (
            View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
            or View.SYSTEM_UI_FLAG_LAYOUT_STABLE
            or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
            or View.SYSTEM_UI_FLAG_FULLSCREEN
        )
    }
}
