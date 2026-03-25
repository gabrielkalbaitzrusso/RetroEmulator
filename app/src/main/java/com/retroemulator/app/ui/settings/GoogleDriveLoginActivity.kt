package com.retroemulator.app.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.retroemulator.app.R
import com.retroemulator.app.core.sync.GoogleDriveSyncManager
import com.retroemulator.app.databinding.ActivityGoogleDriveLoginBinding

/**
 * Activity de login do Google Drive
 */
class GoogleDriveLoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGoogleDriveLoginBinding
    private lateinit var syncManager: GoogleDriveSyncManager

    companion object {
        private const val RC_SIGN_IN = 9001
    }

    private val signInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
            try {
                val account = task.getResult(ApiException::class.java)
                handleSignInSuccess(account.email)
            } catch (e: ApiException) {
                handleSignInError(e.message ?: "Erro desconhecido")
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGoogleDriveLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        syncManager = GoogleDriveSyncManager(this)

        setupToolbar()
        setupButtons()
        checkExistingLogin()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.google_drive_sync)
    }

    private fun setupButtons() {
        binding.buttonGoogleSignIn.setOnClickListener {
            signIn()
        }

        binding.buttonSignOut.setOnClickListener {
            signOut()
        }

        binding.buttonEnableSync.setOnClickListener {
            enableSync()
        }
    }

    private fun checkExistingLogin() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(
                com.google.api.services.drive.DriveScopes.DRIVE_APPDATA
            )
            .build()

        val client = GoogleSignIn.getClient(this, gso)
        val account = client.lastSignedInAccount

        if (account != null) {
            showLoggedInState(account.email)
            syncManager.initialize(account.email)
        } else {
            showLoggedOutState()
        }
    }

    private fun signIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestScopes(
                com.google.api.services.drive.DriveScopes.DRIVE_APPDATA
            )
            .build()

        val client = GoogleSignIn.getClient(this, gso)
        signInLauncher.launch(client.signInIntent)
    }

    private fun handleSignInSuccess(email: String) {
        syncManager.initialize(email)
        
        // Salvar email nas preferências
        getSharedPreferences("drive_prefs", MODE_PRIVATE)
            .edit()
            .putString("account_email", email)
            .apply()

        showLoggedInState(email)
        
        Toast.makeText(
            this,
            "Conectado ao Google Drive",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun handleSignInError(error: String) {
        Toast.makeText(
            this,
            "Erro no login: $error",
            Toast.LENGTH_LONG
        ).show()
    }

    private fun signOut() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .build()

        val client = GoogleSignIn.getClient(this, gso)
        client.signOut()

        // Limpar preferências
        getSharedPreferences("drive_prefs", MODE_PRIVATE)
            .edit()
            .clear()
            .apply()

        showLoggedOutState()
        
        Toast.makeText(
            this,
            "Desconectado do Google Drive",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun enableSync() {
        // TODO: Implementar lógica de enable sync
        Toast.makeText(
            this,
            "Sincronização ativada",
            Toast.LENGTH_SHORT
        ).show()
        
        setResult(RESULT_OK)
        finish()
    }

    private fun showLoggedInState(email: String) {
        binding.layoutSignIn.visibility = android.view.View.GONE
        binding.layoutSignedIn.visibility = android.view.View.VISIBLE
        
        binding.textSignedInEmail.text = email
    }

    private fun showLoggedOutState() {
        binding.layoutSignIn.visibility = android.view.View.VISIBLE
        binding.layoutSignedIn.visibility = android.view.View.GONE
    }
}
