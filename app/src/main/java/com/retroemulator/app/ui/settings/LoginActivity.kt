package com.retroemulator.app.ui.settings

import android.os.Bundle
import android.view.MenuItem
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.retroemulator.app.R
import com.retroemulator.app.data.remote.RetroAchievementsApi
import com.retroemulator.app.data.remote.RetroAchievementsAuthManager
import com.retroemulator.app.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

/**
 * Activity de login do RetroAchievements
 */
class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var authManager: RetroAchievementsAuthManager
    private lateinit var api: RetroAchievementsService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = RetroAchievementsAuthManager()
        api = RetroAchievementsApi.create()

        setupToolbar()
        setupLoginButton()
        checkExistingLogin()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        supportActionBar?.title = getString(R.string.login)
    }

    private fun setupLoginButton() {
        binding.buttonLogin.setOnClickListener {
            val username = binding.editUsername.text.toString().trim()
            val password = binding.editPassword.text.toString().trim()

            if (username.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Preencha usuário e senha",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            performLogin(username, password)
        }

        binding.buttonLogout.setOnClickListener {
            performLogout()
        }
    }

    private fun checkExistingLogin() {
        val username = authManager.getUsernameSync()
        
        if (username != null) {
            showLoggedInState(username)
        } else {
            showLoggedOutState()
        }
    }

    private fun performLogin(username: String, password: String) {
        lifecycleScope.launch {
            try {
                setLoading(true)

                val response = api.getToken(username, password)
                
                if (response.isSuccessful && response.body()?.Success == true) {
                    val token = response.body()?.Token
                    
                    if (token != null) {
                        authManager.saveCredentialsSync(username, token)
                        
                        Toast.makeText(
                            this@LoginActivity,
                            "Login realizado com sucesso!",
                            Toast.LENGTH_SHORT
                        ).show()
                        
                        showLoggedInState(username)
                    } else {
                        showError("Token não recebido")
                    }
                } else {
                    val errorMessage = response.body()?.Error ?: "Erro no login"
                    showError(errorMessage)
                }

            } catch (e: HttpException) {
                showError("Erro de conexão: ${e.code()}")
            } catch (e: IOException) {
                showError("Erro de rede. Verifique sua conexão.")
            } catch (e: Exception) {
                showError("Erro desconhecido: ${e.message}")
            } finally {
                setLoading(false)
            }
        }
    }

    private fun performLogout() {
        authManager.clearCredentialsSync()
        Toast.makeText(this, "Logout realizado", Toast.LENGTH_SHORT).show()
        showLoggedOutState()
    }

    private fun showLoggedInState(username: String) {
        binding.layoutLogin.visibility = android.view.View.GONE
        binding.layoutLoggedIn.visibility = android.view.View.VISIBLE
        
        binding.textLoggedInUser.text = username
    }

    private fun showLoggedOutState() {
        binding.layoutLogin.visibility = android.view.View.VISIBLE
        binding.layoutLoggedIn.visibility = android.view.View.GONE
    }

    private fun setLoading(loading: Boolean) {
        binding.progressBar.visibility = if (loading) {
            android.view.View.VISIBLE
        } else {
            android.view.View.GONE
        }
        
        binding.buttonLogin.isEnabled = !loading
        binding.editUsername.isEnabled = !loading
        binding.editPassword.isEnabled = !loading
    }

    private fun showError(message: String) {
        Toast.makeText(this, message, Toast.LENGTH_LONG).show()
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
