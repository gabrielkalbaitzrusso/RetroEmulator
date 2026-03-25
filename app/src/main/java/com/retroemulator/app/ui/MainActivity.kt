package com.retroemulator.app.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.retroemulator.app.R
import com.retroemulator.app.data.local.ConsoleType
import com.retroemulator.app.data.local.Game
import com.retroemulator.app.databinding.ActivityMainBinding
import com.retroemulator.app.ui.library.GameAdapter
import com.retroemulator.app.ui.library.RomPickerActivity
import com.retroemulator.app.ui.player.EmulatorActivity
import com.retroemulator.app.ui.settings.SettingsActivity
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.util.UUID

/**
 * MainActivity - Tela principal com biblioteca de jogos
 */
class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var gameAdapter: GameAdapter

    // Launcher para selecionar ROMs
    private val romPickerLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { handleRomSelection(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupFab()
        observeGames()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.app_name)
    }

    private fun setupRecyclerView() {
        gameAdapter = GameAdapter(
            onGameClick = { game -> launchGame(game) },
            onGameLongClick = { game -> showGameOptions(game) }
        )

        binding.recyclerViewGames.apply {
            layoutManager = GridLayoutManager(this@MainActivity, 2)
            adapter = gameAdapter
            setHasFixedSize(true)
        }
    }

    private fun setupFab() {
        binding.fabAddRom.setOnClickListener {
            romPickerLauncher.launch("*/*")
        }
    }

    private fun observeGames() {
        lifecycleScope.launch {
            // TODO: Obter games do ViewModel/Database
            // Por enquanto, mostra lista vazia
        }
    }

    private fun handleRomSelection(uri: Uri) {
        // Persistir permissão de leitura
        contentResolver.takePersistableUriPermission(
            uri,
            Intent.FLAG_GRANT_READ_URI_PERMISSION
        )

        // TODO: Processar ROM e adicionar ao banco de dados
        Toast.makeText(
            this,
            getString(R.string.rom_added),
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun launchGame(game: Game) {
        val intent = Intent(this, EmulatorActivity::class.java).apply {
            putExtra(EmulatorActivity.EXTRA_GAME_ID, game.id)
            putExtra(EmulatorActivity.EXTRA_CONSOLE, game.console.name)
            putExtra(EmulatorActivity.EXTRA_ROM_PATH, game.romPath)
        }
        startActivity(intent)
    }

    private fun showGameOptions(game: Game) {
        // TODO: Mostrar dialog com opções do jogo
        // - Jogar
        // - Excluir
        // - Favoritar
        // - Informações
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_settings -> {
                startActivity(Intent(this, SettingsActivity::class.java))
                true
            }
            R.id.action_filter -> {
                // TODO: Implementar filtro
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
