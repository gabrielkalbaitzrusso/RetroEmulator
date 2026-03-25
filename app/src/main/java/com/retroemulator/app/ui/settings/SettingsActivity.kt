package com.retroemulator.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.retroemulator.app.R
import com.retroemulator.app.databinding.ActivitySettingsBinding
import com.retroemulator.app.data.remote.RetroAchievementsAuthManager

/**
 * Activity de configurações do app
 * - Login RetroAchievements
 * - Google Drive Sync
 * - Preferências de emulação
 */
class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private lateinit var authManager: RetroAchievementsAuthManager

    private val driveLoginLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            // Sync foi ativado
            binding.switchCloudSync.isChecked = true
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = RetroAchievementsAuthManager()

        setupToolbar()
        setupClickListeners()
        loadSettings()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.settings)
    }

    private fun setupClickListeners() {
        // RetroAchievements Login
        binding.cardRetroAchievements.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }

        // Google Drive Sync
        binding.cardGoogleDriveSync.setOnClickListener {
            val intent = Intent(this, GoogleDriveLoginActivity::class.java)
            driveLoginLauncher.launch(intent)
        }

        // Fast Forward Speed
        binding.seekbarFastForward.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                val speed = ((value / 100.0) * 6).toInt()
                binding.textFastForwardValue.text = "${speed}x"
            }
        }

        // Clear Cache
        binding.buttonClearCache.setOnClickListener {
            // TODO: Implementar limpeza de cache
            Toast.makeText(this, "Cache limpo", Toast.LENGTH_SHORT).show()
        }

        // About
        binding.cardAbout.setOnClickListener {
            showAboutDialog()
        }
    }

    private fun loadSettings() {
        // Carregar status do login RA
        authManager.username.collect { username ->
            if (username != null) {
                binding.textRaStatus.text = getString(R.string.account_logged_in, username)
                binding.buttonRaLogin.text = getString(R.string.logout)
            } else {
                binding.textRaStatus.text = getString(R.string.account_not_logged_in)
                binding.buttonRaLogin.text = getString(R.string.sign_in)
            }
        }
    }

    private fun showAboutDialog() {
        // TODO: Implementar dialog de sobre
        Toast.makeText(
            this,
            "Retro Emulator v1.0.0\nOpen Source Project",
            Toast.LENGTH_LONG
        ).show()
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
